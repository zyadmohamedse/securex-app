# 4A.1 · Task map

[Review guide](README.md) · [Evidence index](baseline.csv) · [Copy by ID](copy.md) · [State variants](states.md)

Proposed behavior for the next design review. Tab names stay fixed. Each numbered row corresponds to the same number in the [Stage 4A plan](../../docs/graduation/stage-4a.md). Evidence references the matching numbered image in the index. A representative capture shows one state within the family. The route inventory also includes source-only branches. Nothing here changes the shipped navigation.

## One question per tab

```text
Launch → Welcome → Optional setup → Home
Home       ├─ Never checked → Start → Progress → Saved result or Retry
           ├─ Saved → Lead → Finding → Android → Return → Check again → Next or Done
           ├─ Saved → All results → scope → individual observation → evidence
           └─ Quick checks → Content tool   •   App access → Device   •   Guide
Device     ├─ First use → illustrated entry   •   Saved → phone settings → finding
           ├─ Permissions → apps / groups / special → details → Android
           ├─ App Lock → setup / authenticate → manage → recovery or disable
           └─ Additional protection   •   Guide   •   Findings → observed changes
Network    ├─ Overview → full check → result → details / help / review
           ├─ Blocking → edit rules → save → VPN consent → status / stop
           ├─ Activity → period → app → usage / blocked / manage
           └─ Tools → devices / speed / IP / DNS / options / extra security
Content    ├─ Link → inspect destination → explicit check → evidence
           ├─ QR → camera or manual → decoded host → Link
           ├─ Message → advice → embedded host → review → Link draft
           └─ App file → picker → optional publisher → result
Settings   ├─ Language / appearance   •   Access setup → owning controls
           ├─ Link history / Data controls / Device changes
           └─ Help → privacy / full policy / About / replay
Android share → Content → URL or message draft → Back to caller where applicable
```

**First visit** — all manual tools remain reachable without a saved assessment. **Saved visit** — one tap opens All results above shortcuts. Move the existing link, keep its route, and rename the destination in the same change. Lead opens a finding. Device and Network rows always open their owning tab. The old conditional row action is retired only after this direct lead works. Scope filters stay inside the shared results journey. Timeline describes observations across checks. Storage controls stay in Settings.

## Return, focus and state contract

Every row inherits its code. On entry focus the task title or the blocking error. Restore the originating element, list position and nonsensitive selection on Back. If the item vanished, focus its group heading. Preserve only safe navigation identifiers. Never restore raw payloads, permission inventories, personal identifiers, secrets, pending authorization or a transient success after process death.

| Code | Exit and Back | State and focus |
|---|---|---|
| W | Setup → Welcome on Back. Continue only after save. Replay follows the existing onboarding graph. | Retain safe step, never replay permission requests. Save failure keeps focus on Retry. |
| R | Root tab switch follows the existing shell. Compact menu dismiss returns to its trigger. Direct Home tools select their owning tab. | Retain root scroll and selected tab. When a root changes, announce its title. |
| F | Detail returns to its list or opener. Next replaces detail. All results returns to the original scope. | Keep stable ID, filter and scroll. Re-read committed snapshot. Invalidate lost proof after recreation or deletion. |
| H | External Android page → same task. Back then unwinds to opener. Missing handler → manual path. | Focus recheck or reload. Only a fresh explicit operation updates observations. Keep source scope. |
| I | Permission cluster → app → originating list or group → inspector. Special access → inspector. | Retain safe filter only. Drop inventory and app identity on process loss, recover to the list. |
| L | Separate App Lock activity returns to its actual launcher. Failed or cancelled challenge never grants access. | Restore no credentials. Return to a valid authenticated stage or require fresh authentication. |
| N | Scan, tools and app detail pop the local panel. Manage returns to Overview or the initiating app. Dismiss declines unconfirmed work. | Keep panel and safe period. Draft is distinct from saved rules. Re-read service and connection, never persist traffic samples for navigation. |
| C | Focused tool owns Back. QR manual returns via the tool. Embedded URL Back returns to the message review while it exists. | Clear transient input on loss, never auto-open or submit. Focus the host when decoded and the appropriate input on editing. |
| X | External delivery selects Content. Replace the current item on a second share. Use actual caller stack on exit, never create duplicate tools. | Latest event wins. No raw arguments. Verify cold start, warm start, replacement and recreation on Android. |
| S | Settings subpage returns to originating row. Confirmations cancel without writes. Access shortcuts obey their actual owner. | Keep safe help expansion and scroll. Restore focus after locale changes. Reread settings, keep prior choice on failed writes. |
| P | Expanded evidence collapses by its trigger. Back exits to the opener. | Preserve only safe topic selection. Never replay external effects. |

### Exceptional routes and dialogs

- Home Guide and Device Safety guide share Awareness. Settings camera and inspector callbacks push a focused route over the calling stack. Settings Network selects the Network root. App Lock launches its own activity. Quick tools from Home first select Content. Acknowledging these different stacks avoids promising Back always returns to Home.
- Navigation menu, router and HTTPS consent, VPN disclosure, local device discovery and speed or public IP consent are separate dialogs. Cancel restores the invoking control. A local-only choice leaves optional tests off. VPN system approval follows disclosure. The DNS test separately asks before one resolver lookup. Camera, usage, accessibility, special access, biometric prompts and file picker each have a decline or cancel path. No request on restoration.
- Recovery, disabling App Lock, deleting link history and deleting health are distinct confirmations. Read scope before Confirm. Block duplicate actions. On failure focus a retry message and retain the prior saved state. On success focus the initiating group, invalidating deleted detail or history.
- Main startup loading, preference read error, empty inspector, denied access, invalid input, quota exhaustion, unavailable checks, unsupported content and write errors use the [exception register](states.md). Review expanded as well as collapsed states.

## Decisions against the owner’s notes

| Concern | Decision and boundary |
|---|---|
| Report-like scan | Real subject first, then safe action, named gaps, remaining actions and All results. Preserve dated previous evidence during an attempt. |
| Too much technical text | Remove duplicate subtitles. Move policy versions, storage mechanics, raw totals and manual routes into details. Keep unknown decision names and material disclosures visible. |
| Getting lost | Five stable tabs, consistent category destinations and one result label. Retain independent quick entry. No new navigation model without ADR review. |
| Poor type and spacing | Specify one result hierarchy and shape system. Test AR and EN with identical geometry across themes. |
| Current guide conflicts | Use the December Welcome → Next → optional Setup order, preserve Network’s pinned scan and Device artwork only on first use. Keep neutral permissions separate from findings. Treat category and Content entry changes as proposed until preview review. |

## Screen ownership ledger

Current labels identify entry points or grouped branches. The last two columns specify the proposed return contract and design change. See the matching ID in copy.md for the intended user action.


| ID | Current label or entry | User question | Entry → main action → exit | Return | Design decision |
|---|---|---|---|---|---|
| 01 | Welcome | What can I check? | Launch or replay → Next → Setup | W | Optional setup follows. Keep first-use art. |
| 02 | Set up access | Must I grant anything? | Welcome → optional rows or Continue → Home | W | QR camera, usage access, VPN and App Lock are independent. Decline keeps Home usable. |
| 03 | Home / Navigation | Where am I? | Any root → five tabs or compact menu → chosen tab | R | Menu dismiss restores trigger. Highlight active tab. Fixed physical-left logo. |
| 04 | Quick checks / Security guide | What can I check now? | Home → Link, QR, Message, Guide or App access | R | Remove repeated subtitle. Content owns direct checks. App access opens Device inspector. |
| 05 | Assessment details / Coverage breakdown | What did you check? | Saved Home or Findings → All results → check row | F | Group actions, previous, gaps, help, optional, completed and context. Put storage and policy under Details. |
| 06 | Device protection | Which setting matters? | Device result or assessment → setting → finding | F | Pair each observed value with date. Expand reason. Keep app counts neutral. |
| 07 | Findings / All, Device, Network | What needs attention? | Device or verified detail → scoped list → finding | F | Filter before counting. Keep optional and missing groups separate. |
| 08 | Finding details | What can I change? | Lead or list → detail → Android or manual steps | H | Show dated consequence. On return offer a new check. No automatic credit. |
| 09 | Check again to confirm / Next | Did it change? | Returned detail → explicit check → Next or results | F | Only for matched committed run. Pair previous and new values with times. Replace detail on Next. |
| 10 | Device changes | What changed since last time? | Findings or Settings → dated events → expand | F | Observation times only. Explain old policy once per assessment. |
| 11 | Device / Device tools | What can I control? | Device tab → saved reading, phone check, access or tools | R | First-use art then dated subject. Separate tutorial resource from button. Check progress opens Device assessment. |
| 12 | App permissions | Where do I start? | Device or access setup → inspector → apps, groups, special | I | Group all three choices. Keep inspection explicit. |
| 13 | Inspect visible apps | Which apps can you see? | Inspector → reload, search, enabled filter → app | I | Limited visibility. Distinguish no matches from no access reported. |
| 14 | Browse by permission / app permissions | Who has access? | Groups or list → app → permission cluster | I | One state per permission. Preserve app and group search. Requested does not mean granted. |
| 15 | Camera / microphone | What happens if I revoke it? | App → permission → app settings | H | Name app and possible loss of camera features. No inference of recent use. |
| 16 | Special access / Installation source | Is this service enabled? | Inspector → special → Android. App → source disclosure | I | Use Android terms. Preserve unknown status, reported installer and declared capabilities separately. |
| 17 | Additional protection / Safety guide | How can I improve protection? | Device or Home → topic → manual instructions | P | Unify guide labels. Keep Android update, lock, development settings and practical examples optional. |
| 18 | App Lock / Before turning it on | What access is required? | Device or setup → disclosure → agree or leave | L | Explain foreground app recognition, notification preview and bypass limitations before consent. |
| 19 | Create a lock / Unlock apps | How do I authenticate? | Create PIN or pattern → confirm → recovery. Challenge → unlock | L | Differentiate confirmation and authentication. Offer PIN for non-gesture use and text errors. |
| 20 | Recovery code / Recover App Lock | Will I lose my choices? | Recovery display → acknowledge. Forgot → biometric or code → reset | L | Shown once. Code can remove the lock. Separate reset from normal unlock. |
| 21 | Manage App Lock / Disable | Are selected apps protected? | Manage → search, filter, select, method, recovery or disable | L | Report service separately. Challenge names target. Require authentication and scoped deletion confirmation. |
| 22 | Overview / Current connection | Is this current? | Network → Overview → live details or saved check | N | Pinned full scope. Last check has date. One missing line if all live fields unavailable. |
| 23 | Test options | What will run? | Overview or Tools → options → optional tests → save | N | Keep basic and optional separate. Router and HTTPS have distinct consent. Saving starts nothing. |
| 24 | Connection scan | How far along is it? | Scan → live stage → result or supported cancellation | N | One actual stage. Only expose Cancel for cancellable work. |
| 25 | Scan result | What should I do now? | Result → connection settings or finding | H | Date the observed exposure. Sign-in is connection help. |
| 26 | Check incomplete | What is unknown? | Result → missing check or retry | N | Separate offline, save failure and old evidence. PERSONAL or ENTERPRISE is insufficient. |
| 27 | Scan details / Connection facts | Does this prove a problem? | Result → expand router, certificate or proxy details | P | Describe observations only. Proxy and HTTP response alone do not establish compromise. |
| 28 | App blocking | Is the service working? | Overview → disclosure → Android VPN approval → status or Stop | N | Explain VPN conflict first. Distinguish rules from active service and observed effect. |
| 29 | Manage apps | What does this switch mean? | Overview or app activity → mode → draft → Save or Undo | N | Mode changes switch meaning. Undo restores unsaved selection only. |
| 30 | Activity / App traffic totals | Why are totals missing? | Activity → usage access or period → app | N | Rate stays available independently. Separate foreground observations from period totals. |
| 31 | App activity / Blocked | Is this volume suspicious? | Activity → app chart → usage, blocked or manage | N | Period, units and accessible text summary. Volume is neutral. Explain draft conflict. |
| 32 | Tools / Network devices | Who is visible? | Overview or Tools → devices → consent → search | N | Keep same tool and caller. Some devices may be hidden. |
| 33 | Speed test / Public IP address | What was measured? | Tools → speed or public address → consent → result | N | Local rate and local addresses are alternatives, never substitutes for internet measurements. |
| 34 | DNS and sign-in / Test DNS | Did the lookup work? | Tools → DNS → run → result or setup | N | Current connection only. Response time and answer count in details. |
| 35 | Private DNS setup / Additional security | How do I configure it? | DNS or Tools → provider → copy → Android → return | H | Full LTR value. Manual steps. No endorsement or inferred success. |
| 36 | Link / Check link | Where does this lead? | Content, Home or share → paste or edit → submit | C | Show isolated host, full input and actual disclosure before submission. |
| 37 | Shared link or message | Which item is active? | Android share → Content tool → edit or Back | X | Replace prior draft without auto-submit. No sensitive arguments or replay. |
| 38 | Link result | What should I do? | Submission → progress → outcome → details or another link | C | Use supported action and strongest evidence. Unknown online reputation remains visible. |
| 39 | Scan QR / Allow camera access | Can I use another method? | QR → permission → viewfinder or manual entry | C | Provide settings only when useful. No silent open. |
| 40 | Link from a QR code | What did it contain? | Decoded → inspect → submit or rescan | C | Separate host and exact path. Keep disclosure reachable above footer. |
| 41 | Check message | Is this text suspicious? | Content or share → text → review | C | Analyze provided text. No inbox claim or repeated storage note. |
| 42 | Message result / Link in the message | Should I act on this? | Result → selected host → review → URL draft | C | Name reason and uncertain sender. Separate URL submission required. |
| 43 | Check an APK | What is an APK? | Content → file picker → optional publisher → progress | C | Explain optional publisher scope. Do not install. |
| 44 | APK result | Should I install it? | Result → expand evidence or choose again | C | Exact match only. No-match and unreadable need separate limits. |
| 45 | Language / Appearance | How do I change display? | Settings → inline choice or focused preview → save | S | Keep preview only if useful. Busy, retry and old choice next to action. |
| 46 | Permissions and capabilities | Where do I enable a tool? | Settings → access → QR, inspector, Network or App Lock | S | Name destination. This page gives routes, not permission status. |
| 47 | Link history | What is saved? | Settings → history → entry or deletion | S | Distinguish off, empty, existing and unavailable. Keep date and host first. |
| 48 | Data controls | What will be removed? | Settings → link or phone confirmation → cancel or delete | S | Confirm target and preserved data. Consent unreadable stays off. |
| 49 | Help and privacy | What is shared? | Settings → expand Help → Privacy, policy, About or replay | S | Keep methodology here. Preserve disclosures before actual decisions. |
