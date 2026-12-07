# Strict E8 and Web Risk link scan

The URL scanner uses one Check link action. It combines the strict E8 warning and a live reputation match when the pilot backend is reachable. The app informs users how the URL is shared before this action. The server enforces 50 online requests per UTC day for the authenticated pilot user. A scan can continue on the phone after the allowance is used or the backend is unreachable.

The [implementation guide](../../SecureX-ML/docs/learning/webrisk-daily-limit.md) contains the decisions, source files, reproduction commands, frozen benchmark graph, device evidence, and remaining validation.

## Pilot diagnostic logging

The shared lookup calls a diagnostic function supplied by the Android build variant. The debug
source set writes the operation and status to `SecureXUrlPilot` so an enrolled pilot can be
troubleshot. The release source set supplies an empty implementation. The diagnostic function
receives an operation label and a status summary, such as an HTTP status, a validation failure,
or an exception type.

On 7 December the static privacy check passed using the existing release manifest and R8 mapping.
All 10 privacy-check regression tests and 105 data-module unit tests passed. The debug APK built,
the data module compiled for release, and its lint reported zero errors. Inspection of the
compiled diagnostic functions found the Android logging call in debug and an empty release
implementation.
