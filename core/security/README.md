# Security boundary

`UrlRedactor.hostOnly` reparses an input before persistence and returns only its canonical
ASCII host. Paths, credentials, ports, query strings and fragments never reach the history DAO.
Hosts can still identify services or contain identifiers; history is opt-in and is not anonymous.

Never log inputs, camera payloads, hostnames, evidence or verdicts. Exceptions become typed UI
states without printing messages or stack traces. Release stripping in app/proguard-rules.pro
remains defense in depth; it does not replace this rule. Clipboard content is read only after
an explicit user action. Camera frames and complete URLs are held only in memory.
