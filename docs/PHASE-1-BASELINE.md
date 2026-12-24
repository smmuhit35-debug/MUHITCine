# MUHITCine — Phase 1 baseline

## Repository baseline

- Repository: `smmuhit35-debug/MUHITCine`
- Working branch: `muhitcine-branding`
- The current branch is based on the CloudStream Android project. Preserve its existing player, extension, repository, and provider code until the architecture is audited and compatibility requirements are understood.
- Do not replace the existing project with a fresh WebView-only app.

## Phase 1 outcomes

- The Phone and TV HTML prototypes are retained as design references in the user's project Library; this repository includes a reference manifest under `design-reference/`.
- Demo arrays from the prototypes (`D`, `R`, `SEAS`) are separated into `catalog/demo-catalog.json`.
- Demo content is explicitly labelled fictional and must never be presented as a real catalog or playable content.
- No existing CloudStream source files have been overwritten or deleted in this phase.

## Next audit before Android restructuring

1. Inspect the current Gradle modules, package names, Android manifests, player integration, repository APIs, and extension runtime.
2. Decide whether Phone and TV should be separate application modules/flavors while sharing the existing engine.
3. Map the HTML prototype interactions to native screens and the existing engine APIs.
4. Add automated build validation before any large code migration.

## Safety and compatibility

Third-party repositories and extensions are untrusted input. Validate repository metadata, signatures/checksums where available, compatibility, permissions, and licensing before enabling an extension. Do not execute arbitrary downloaded code with unrestricted app privileges.
