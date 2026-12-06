# Strict E8 and Web Risk link scan

The URL scanner uses one Check link action. It combines the strict E8 warning and a live reputation match when the pilot backend is reachable. The app informs users how the URL is shared before this action. The server enforces 50 online requests per UTC day for the authenticated pilot user. A scan can continue on the phone after the allowance is used or the backend is unreachable.

The [implementation guide](../../SecureX-ML/docs/learning/webrisk-daily-limit.md) contains the decisions, source files, reproduction commands, frozen benchmark graph, device evidence, and remaining validation.