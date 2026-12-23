# MUHITCine Engine

This module defines MUHITCine-owned media models and the native provider SDK.
Android UI and Media3 playback adapters belong in the app layer; providers
return stream URLs and subtitle metadata through this contract.

CloudStream .cs3 loading remains a separate compatibility path in the app.
This SDK does not claim to execute arbitrary .cs3 packages.
