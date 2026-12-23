package com.muhitcine.engine.provider

import com.muhitcine.engine.model.MediaItem
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

data class ProviderFailure(val providerId: String, val message: String)

data class ProviderSearchResult(
    val items: List<MediaItem>,
    val failures: List<ProviderFailure>
)

class ProviderRegistry {
    private val providers = ConcurrentHashMap<String, MuhitProvider>()

    fun register(provider: MuhitProvider) {
        require(provider.id.isNotBlank()) { "Provider id must not be blank" }
        providers[provider.id] = provider
    }

    fun unregister(providerId: String): MuhitProvider? = providers.remove(providerId)

    fun all(): List<MuhitProvider> = providers.values.sortedBy { it.name.lowercase() }

    fun get(providerId: String): MuhitProvider? = providers[providerId]

    suspend fun search(query: String): ProviderSearchResult = coroutineScope {
        val term = query.trim()
        if (term.isEmpty()) return@coroutineScope ProviderSearchResult(emptyList(), emptyList())

        val responses = all().map { provider ->
            async {
                try {
                    provider.search(term).map { item ->
                        if (item.providerId == provider.id) item else item.copy(providerId = provider.id)
                    } to null
                } catch (error: Throwable) {
                    emptyList<MediaItem>() to ProviderFailure(
                        provider.id,
                        error.message ?: error::class.java.simpleName
                    )
                }
            }
        }.awaitAll()

        ProviderSearchResult(
            items = responses.flatMap { it.first }.distinctBy { "${it.providerId}:${it.id}" },
            failures = responses.mapNotNull { it.second }
        )
    }
}
