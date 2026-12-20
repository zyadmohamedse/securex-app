# SecureX · Stage 4 phone design assessment

15 December 2026 · Android Compose · [Current work order](../graduation/README.md) · [Decision rules](../graduation/decision-rules.md)

**Read this first.** SecureX gives a person a lot to interpret just when it should be doing the interpretation for them. It is easier to start a scan than to tell what happened, what matters and where to find everything it checked. The strongest existing pattern is the open Wi-Fi result. A recognizable symbol, “No network encryption”, one consequence and “Choose another connection” do most of the work. Home should be at least that clear.

**Scope.** Design assessment only. No new screens, policy, model evaluation or Stage 5 work. This is an expert walkthrough of the current routes, resources and selected Compose renders using synthetic examples. It covers the screen families and decision states below. Some screens have source evidence only. No user study, physical phone, live service, accessibility traversal or measured comprehension results. A visible risk is a reason to test, not a claim that people failed.

## 1 · The highest-cost problems

| Priority | Evidence | Why this matters |
|---|---|---|
| Critical | A failed save can appear in the previous green success panel. During a fresh scan, earlier green rows sit above the progress indicators. | The user could leave believing a new result was saved. The current attempt must own the first message and symbol. Date and visually separate the earlier result. |
| Critical | A green summary can contain missing checks. A Network row can say “All good” while the overall scan has gaps. | People scanning by color can generalize a narrow result to the whole phone. Give unanswered work a visible, neutral place outside the green area. Scope any positive claim to the checks completed. |
| High | The urgent Home example presents a category, time, severity banner, three counts and a list of missing checks before the button names the problem. The Device row repeats it. | The real headline is “Screen lock is off”. Make the finding the largest text and place its action beside it. |
| High | The last Home link is Assessment details, below Quick checks, Security guide and App access. It opens Coverage breakdown. Device offers Findings and changes. Settings offers Device changes. | People must learn three internal distinctions to see one scan. Give the main result a direct “All results” route, then distinguish what needs attention, what remains unknown and what changed. |
| High | The saved Device button says “Return to SecureX and scan again to confirm the change.” while already in SecureX. | Two modules define the same resource. Both merged languages pick the tutorial sentence. Separate their keys and test the full app label. |
| High | On narrow screens the gap list can push the main action beyond the first view. A large-text QR disclosure sits partly outside the visible area above a fixed button. | A larger font should cost space in supporting detail first. Ensure the action and essential warning can be read together, with the rest reachable by scrolling. |

### Home, from tap to outcome

A person who taps Check wants to know **Did it finish? What did you find? What do I do?** The current saved card answers in database order. In the urgent sample there is one assessed item, zero informational items and thirteen unanswered items. Five missing check names appear together. That is useful evidence when investigating coverage. It is a poor introduction to a disabled screen lock.

| State | First thing to communicate | What can wait |
|---|---|---|
| First visit | “Check your phone” with a single scope line naming device settings, visible app access and current connection. | Remove the repeated “not checked” messages and Quick checks subtitle when the labels already explain them. Keep tools usable. |
| First read failed | “Couldn’t load your last check” and Retry. | Never substitute first use, a passing result or an invitation to overwrite. |
| Running | One changing stage label, one progress treatment, cancel only where supported. | Collapse the old result under “Previous check” with its time. The current banner, three stages, additional activity line, provisional notice and busy button compete. Never invent a completion percentage. |
| One urgent finding | Lock symbol, “Screen lock is off”, “Anyone holding your phone could open it”, “Review screen lock”. | Repeat neither severity nor the issue in another button. Put remaining actions and missing checks on compact, distinct rows. |
| Multiple issues | Lead with the existing highest priority, then a count of other actions and All results. | Keep optional reviews, earlier concerns and sign-in help out of that count. Preserve existing priority. |
| Limited evidence | “Couldn’t check Wi-Fi encryption” if that is the meaningful gap. Show an available recovery or “See missing checks”. | A missing check is neither a danger nor a pass. Avoid an alarming red cross and an overall green tick. |
| No actionable findings | “No issues found in completed checks” and date. If incomplete, give the missing count its own visible line. | Avoid “All good”, score rings, grades, and screenshots of percentages that imply safety. |
| Earlier issue unconfirmed | “Screen lock status still unknown” with the last actual observation time. | A new attempt time cannot replace the earlier evidence. Make the distinction clear without repeating two timestamps everywhere. |
| Save failed | “Couldn’t save this check” and Retry. Then “Showing previous result” with date if one exists. | No green headline for this attempt. Preserve access to existing results. |
| Verified change | “Screen lock is now on” with Off → On, saved time, remaining gap and Next or Done. | Avoid a second explanation of the process. Returning from Android alone never produces this state. |

**The first screen should work without reading paragraphs.** Read only its largest words, icons and button. Today that can yield “Security summary / High-priority finding / Review Secure screen lock”. The user still has to read a secondary row to learn it is disabled. The useful version reads “Screen lock is off / Review screen lock”. Keep the date and the scope limitation legible alongside it. This is illustrative copy, not a new verdict rule.

## 2 · Can someone find the right place?

| Entry | Likely first impression | Main obstacle | Direction to test |
|---|---|---|---|
| Home | Starting is obvious. Understanding a saved result takes work. | A Device or Network row opens a finding when present and a tab otherwise. The same visual target changes meaning. | Give the lead the direct finding action. Give each category a predictable destination. Keep All results in the result group. |
| Device | Looks like another place to scan. | App permissions, App Lock, settings checks, manual tips and past findings look equally important. | Separate “Phone settings” and “App access”. Keep optional protection controls distinct from things the scan found. |
| Network | The scan is findable. Overview mixes a saved check, live connection, VPN, rate and tools. | “Scan network” can be read as a network-only operation. The health refresh covers the phone too. Some tools are reachable from more than one place. | Preserve the top scan and compact protection row. Use one short scope line, “Last check” and “Connected now”. Keep usage under Activity and optional tests under Tools. |
| Content | Looks like a link checker with two modes. | “Content” gives little clue about messages and APKs. Link and QR get tabs, Message and APK look secondary below the form. | Test “Check an item” as an in-page cue. Let users pick Link, QR, Message or App file before a large input consumes the screen. Retain direct shortcuts. |
| Settings | Language and theme are easy. Privacy, access, help and history overlap. | The same choice can appear inline and on a separate page. Permissions and capabilities sounds like a policy document. | Group appearance, access setup, saved data and help. Make each shortcut describe where it leads. |

**Reorganization principle.** Keep the five familiar destinations during assessment. Put current results together, make past changes a clearly named secondary view and let Settings own storage choices. Shortcuts are useful when the destination and Back behavior are predictable. Evaluate the names and grouping before changing navigation. A new navigation model would require an explicit decision under ADR-0011.

## 3 · Page-by-page review

The tables below cover distinct tasks, including screens that share a template. **Visual** means the issue is grounded in a current capture. **Source** means the recommendation follows from implementation or resource inspection and still needs a device or matching render. **Mixed** combines both.

### Start, navigation and health details

| Page or state | Finding and direction | Basis |
|---|---|---|
| Welcome | The phone illustration is memorable and the promise is short. “Next” hides that access setup follows. Signal that setup is optional. | Visual |
| Set up access | Camera dominates even for someone who just wants a phone check. Traffic totals, blocking and App Lock require three different decisions. Keep Continue to Home obvious and request each access at its point of use. | Visual |
| Root header and bottom navigation | The left wordmark, gold X and labels orient the user. Nested pages alternate between a small Back arrow above a title, a centered title and a title beside Back. Reuse a predictable header per depth. Preserve the parent and scroll position. | Mixed |
| Quick checks and guide | Three pictograms and short labels are effective. The subtitle lists them again. Help and App access currently outrank the last scan’s details. Reverse that emphasis. | Mixed |
| Assessment details / Coverage breakdown | The coverage strip, prior policy notice, storage note, scope and refresh can precede the first individual result. This is the clearest example of the PDF feeling. Show the actionable and unanswered groups first. Put retention and policy history behind Details. | Mixed |
| Device assessment / protection detail | A limited outcome and a settings category can look like two names for the same thing. Use the subject and observed state as each row, with a single reason on expansion. Keep permission counts descriptive. | Mixed |
| Findings / filters | “0 open findings” can sit above an optional USB review and incomplete coverage. Keep that distinction, but title each group plainly and count within the chosen filter. Include the empty reason for that filter. | Visual |
| Finding details / Android handoff | USB guidance leads with several instructions while the main settings shortcut is at the bottom. Put the supported shortcut by the consequence, give manual steps on demand, and distinguish Open settings from Check again. | Visual |
| Recheck / Next / Back | The before-and-after evidence is valuable. A paragraph for each time, observation and outcome makes the change hard to spot. Pair the old and new values, then show anything still unknown. Preserve a manual path when the shortcut fails. | Mixed |
| Device changes / timeline | “Latest observed changes”, date headings, status chips and repeated old-policy text crowd the events. Put subject and change first. Group the policy explanation once per affected assessment. Keep observation time distinct from actual change time. | Visual |

### Device, app access and App Lock

| Page or state | Finding and direction | Basis |
|---|---|---|
| Device landing | Keep the first-use drawing and pre-scan tools. The saved card’s most prominent element is a long rescan instruction. Lead with the actual device finding or specific missing check. Keep recheck secondary when review is needed. | Mixed |
| App permissions entry | Two small rows at the top and “Inspect visible apps” at the bottom leave an empty middle. Make “By app”, “By permission” and “Special access” easy to compare in one place. | Visual |
| Visible apps / search / filters | Search and app icons help recognition. The count of enabled special access can look like a danger score. Label it as observed access. Distinguish no matches, no apps visible, failure and no reported access. Keep reload explicit. | Mixed |
| Permission groups / app detail | Camera appears first as a granted tile and again in a review list. Give each permission one row with its state and a clear detail affordance. Keep app and group search and the enabled-only filter. | Mixed |
| Camera or microphone detail | Preserve the app identity, current grant and consequence of revoking. Make the Android shortcut primary and leave navigation instructions expandable. A requested permission alone must never imply granted access. | Visual |
| Special access / installation source | External-link symbols are useful. “Help control your phone” needs the Android term beside it so users can find the matching setting. Missing evidence cannot prove disabled access. Installer information cannot establish trust. | Mixed |
| Additional protection / Safety guide | Update steps and practical examples suit optional reading. Put task names before accordions, keep one example visible, and use the same name for Security guide and Safety guide. | Visual |
| App Lock disclosure / activation | The large illustration works, but users must understand the service access, visible notification previews and bypass limits before agreeing. Keep those adjacent to consent. Move routine storage explanation to privacy details unless needed for the decision. | Visual |
| PIN / confirmation / pattern / error | One large focused task and familiar controls are strengths. Reinforce create versus confirm, keep retry near input, and provide a discoverable accessible alternative to tracing a pattern. Verify feedback without relying on red. | Visual |
| Recovery code / reset / biometrics | Make one-time display and loss consequences hard to miss. The reset screen presents several paths with similar visual weight. Separate normal unlock, recovery and destructive reset. Never include a live code in demonstration captures. | Visual |
| Manage apps / challenge / disable | The service dot, selected count and Locked filter can imply enforcement. Say “Selected” for configuration and display service status separately. Keep the challenged app prominent, fallback visible and deletion consequence explicit. | Visual |

### Network

| Page or state | Finding and direction | Basis |
|---|---|---|
| Overview / connection details | Three identical “Unavailable” values waste the most valuable space. Show one neutral missing-details line when all are absent. Keep available facts, saved time and current facts visibly separate. | Mixed |
| Scan options / consent | Basic checks and optional router or HTTPS tests have different consequences. Name what is contacted and when directly beside the opt-in. Make saving options distinct from starting a test. | Visual |
| Scan progress / cancel | The illustrated connection progress is engaging. “Stage 1 of 1” repeats the single task. Use one live verb. Keep stage lists for real multi-step tests. Retain cancel where supported. | Visual |
| Result / open Wi-Fi / sign-in | The best existing result pattern. The symbol, specific outcome and next action work together. Preserve the timestamp and show sign-in as connection help. Keep the overall scope reminder from overpowering the network result. | Visual |
| Limited / offline / save error / earlier concern | “Check incomplete” covers different causes. Say whether the phone is offline, the encryption type is uncertain or a result failed to save. Identify older evidence before showing a prior action. | Visual |
| Router / certificate / proxy / expanded facts | “Router HTTP response” describes a mechanism. Lead with practical advice where justified. Keep test evidence expanded on request. A proxy or HTTP response alone does not establish compromise. | Visual |
| App blocking / VPN consent / stopped / denied | Distinguish a saved rule, a starting service and active enforcement. Preserve VPN conflict disclosure before activation and Stop while active. Give denial a short recovery action. | Mixed |
| Manage apps / modes / draft | “Allow selected only” reverses what a switch means. Pair each mode with its consequence and show proposed changes separately from active rules. Keep Save and Undo together. Undo only discards unsaved changes. | Mixed |
| Activity / permission request | Live speed and usage totals can look interchangeable. Label rate, period and missing permission by the number they affect. Preserve device rate if app totals are unavailable. | Mixed |
| App activity / chart / blocked view | The chart needs units, period and a plain-language equivalent. A prominent block button below large usage may suggest high traffic is malicious. Treat it as a user choice and explain draft conflicts. | Mixed |
| Tools / network devices | The same devices tool appears on Overview and under Tools. Keep a useful shortcut only if both paths feel identical. Always qualify the count as visible devices. A missing entry is inconclusive. | Visual |
| Speed / public IP | The large numbers are legible at standard sizes. In the large-text render an address and label break awkwardly. Give values a full row. If unavailable, identify the unavailable task first. Link rate and device addresses need clearly different labels. | Visual |
| DNS / sign-in / test results | DNS answer count and milliseconds are secondary. Lead with whether the lookup worked and what action is available. Avoid implying every app uses the same DNS. | Visual |
| Private DNS setup / extra security | Numbered steps help. Full-width, copyable hostnames are essential because the sample splits “dns.google” across lines. Separate optional provider configuration from findings. | Visual |

### Content and external entry

| Page or state | Finding and direction | Basis |
|---|---|---|
| Link / paste / shared input | The host preview is valuable. Avoid repeating “Link” in tab, prompt, field and button when a shorter label works. Keep exact input reviewable, host isolated LTR, and full-link sharing disclosure above submission. | Mixed |
| Shared entry / repeated shares / Back | Make the active item unmistakable, replace stale drafts and return to the correct caller. Do not imply a pasted or shared link has been submitted. Check this with real senders. | Source |
| Link progress / risk / no match / offline | “High-risk signal” makes the user translate evidence into behavior. Use the supported advice as the headline, then host and strongest reason. Keep unknown reputation visible. A completed lookup cannot guarantee safety. | Visual |
| QR permission / camera | The illustration, viewfinder and manual alternative are clear. Show a settings shortcut only when it can help. Explain denial without repeating general privacy policy. | Visual |
| Decoded / unsupported QR | Keeping the destination closed is a strength. Separate the host from the path, preserve the exact full input and disclose submission. Unsupported content needs a short explanation and Scan again. | Visual |
| Message entry / loading | The large text area fits the job. Repeated on-device explanations and extraction stages draw focus away from the input. Keep a brief boundary that this checks the text provided when relevant. | Visual |
| Message result / embedded link | “Verify before acting” gives direction. Move the specific reason beside it. Explain that sender identity is unverified when relevant. The extracted host should clearly open a separate review. Keep online submission a second explicit action. The dedicated handoff control needs a current integrated capture. | Mixed |
| APK choice / publisher / progress | “APK” may be unfamiliar. Add “Android app file” once. Publisher comparison competes with choosing a file. Make it visibly optional, and explain its scope only when selected. | Visual |
| APK match / no match / unreadable | “Don’t install this file” deserves priority on an exact known match. On no match, keep the remaining uncertainty near the outcome. Fingerprint counts and reference details can expand. Keep “Choose another file” on a read failure. | Visual |

### Settings and privacy

| Page or state | Finding and direction | Basis |
|---|---|---|
| Language / appearance | Inline selectors are efficient. Tappable headings also open more screens for the same choices. Reserve a second page for meaningful extra controls or previews. Show pending, failure and retry by the changed setting. | Mixed |
| Permissions and capabilities | Camera, app access, VPN and accessibility lead to different places. Name the task, show where it opens and avoid implying permission has already been granted. | Source |
| History / detail / empty state | Separate “History is off” from “No saved links”. Put host, outcome and time first. Say once what is retained and keep deletion discoverable. | Source |
| Data controls / confirmation | Keep the opt-in off by default. “Clear history” should name link history alongside “Delete phone check data”. Confirm the exact deletion and what remains. Verify long Arabic confirmation text can scroll above the actions. | Mixed |
| Help / Privacy / full policy / About / replay | These are the right homes for local processing, technical terms, storage limits and deeper methodology. Keep “What is shared?” easy to reach. Do not bury disclosures that affect the next tap. | Mixed |

## 4 · Visual craft and interaction

| Element | Diagnosis | Standard for the next design review |
|---|---|---|
| Typography | The shared scale uses 20sp page titles, 17sp sections, 15sp rows and buttons, 13sp supporting text, 12sp labels and 24sp hosts. Home gives the generic title more prominence than the condition. | Establish a dedicated result role. Test 22–24sp for short outcomes, 15–16sp for essential explanation, 13sp for metadata. These are starting points. Check Arabic line height and weight optically. Never shrink a warning to fit. |
| Spacing | The Home container uses 12dp for both inset and separation, with another bordered group, 11dp row padding, icon tile and trailing chevron. Equal intervals connect unrelated elements. | Test 4–6dp between title and reason, 10–12dp within a group, 20–24dp between tasks. Reuse existing tokens. Use reflow and remove redundant copy before reducing margins. |
| Icons and illustration | The yellow phone, QR and lock drawings are identifiable. Small Home rows can combine an illustration, a colored status icon, a Review label and a chevron. | Give each mark a job. One subject or status symbol per simple row, a consistent outline family, and a directional affordance only for navigation. Keep artwork for first use, progress or a meaningful outcome. |
| Surfaces and color | Nested cream, white and tinted boxes compete. Gold appears in selected tabs, modes and actions. A green panel can contain failure text. | Use spacing and dividers for lists. Keep the warm header, physical-left wordmark and gold X. Reserve the strongest filled action for the next decision. Pair status color with words and shape. Recheck real foreground/background contrasts in both themes. |
| Buttons and hierarchy | Gold can mean Start, Review, Retry or a selected mode. Dark buttons sometimes open Android and sometimes begin another check. Text lengths vary dramatically. | Use a short verb and object. Establish filled primary, quiet secondary, external navigation cue and explicit destructive treatment. Preserve 48dp touch targets, shared 17/11dp radii and 64 × 32dp navigation indicator. |
| Motion and focus | A spinner, stage list, badge and changing button can signal the same event. Static captures do not establish timing. | One meaningful transition per state change. Announce the new outcome once. Restore focus to the initiating control after Back. Provide reduced-motion behavior and never animate a false completion. |
| Arabic and small phones | In narrow Home the missing-items paragraph dominates. Settings choices stack appropriately, but push data controls far down. A QR disclosure competes with a pinned action. | Compose concise Arabic first. Preserve logical RTL order, unmirrored identity and isolated LTR hosts, addresses and digits. Check wrapping, bottom insets, keyboard access and scroll reachability under large text and landscape. |
| Premium quality | The strongest screens use generous space and one clear action. The weakest use several boxes to say the same thing. | Prioritize a reusable outcome view, progress treatment, finding row, verified change, permission explanation, mode selector and confirmation. Evaluate premium component references later against these jobs and native Compose accessibility. |

## 5 · What deserves space?

- **Always visible when relevant** — actual result, subject, consequence, safe next action, saved time, uncertainty that changes the decision, and any failure affecting the current attempt.
- **Before the consequential tap** — what URL data goes to whom, a VPN conflict, sensitive access, an external test, recovery consequences or exactly what will be deleted. A link to privacy settings alone is insufficient.
- **One tap away** — complete check list, missing check names and reasons, technical observations, previous assessments, reference counts and manual instructions.
- **Settings or Help** — routine explanations of local processing, policy versions, retention mechanics and general education. Remove duplicate captions that only repeat visible labels.

| Current example | Shorter example to test | Arabic example |
|---|---|---|
| High-priority finding + Review Secure screen lock | Screen lock is off · Review lock | قفل الشاشة غير مفعّل · مراجعة القفل |
| Earlier findings could not be confirmed | Screen lock status unknown | تعذّر التحقق من قفل الشاشة |
| The latest attempt was not saved… | Check wasn’t saved · Retry | لم يُحفظ الفحص · إعادة المحاولة |
| Assessment details / Coverage breakdown | All results | كل النتائج |
| Return to SecureX and scan again to confirm the change. | Check again | إعادة الفحص |
| Review link separately | Review link | مراجعة الرابط |
| Online checks share the URL, including query parameters, with SecureX and Google. | Checking sends the full link, including its parameters, to SecureX and Google. | عند الفحص، يُرسَل الرابط كاملًا، بما فيه معلمات الرابط، إلى SecureX وGoogle. |

Use the named examples only for matching evidence and recipients. Keep “Review link” paired with a brief explanation that a separate check follows. These examples require bilingual review before adoption.

## 6 · Expert judgment and evidence limits

Method: design review only (detector not applicable, native platform)

These are judgment calls about visible design on a 0–4 heuristic scale. They are neither participant scores nor a security rating. A 2 indicates recurring friction and a 3 indicates generally sound behavior with specific gaps.

| Heuristic | Rating | Basis |
|---|---|---|
| Visibility of status | 2 | Saved and live states compete, especially on failure. |
| Everyday language | 2 | Assessment, informational and coverage require interpretation. |
| User control | 3 | Explicit checks, cancellation where supported, undo and manual alternatives. |
| Consistency | 2 | Changing row behavior, inconsistent names and mismatched button text. |
| Error prevention | 3 | Explicit submission and scoped deletion, with disclosure placement risks. |
| Recognition | 2 | Complete results and tool ownership require recall. |
| Efficiency | 3 | Shortcuts, search, filters and inline preferences are strong. |
| Visual simplicity | 1 | The most important screen gives repeated text and secondary facts priority. |
| Error recovery | 2 | Retry exists but can be visually contradicted by success styling. |
| Help | 3 | Useful guides and manual paths, sometimes duplicated. |

**23/40, acceptable on the heuristic scale.** The average hides the severity of the failed-save case. Resolve that ambiguity even if every other rating improves.

### Evidence a future design must earn

1. Show a fresh result briefly. Ask what happened, what remains unknown and what to tap. A secure-lock issue should be identifiable from the headline alone.
2. Show a failed save after a reassuring result. Ask which result was saved and when. No one should have to open technical details to tell.
3. Ask someone to find all results, distinguish an earlier concern from an optional review and return to where they started.
4. Ask whether a selected app is currently blocked with the VPN off. Then ask what Undo will do.
5. Show a message link and ask when it leaves the phone. Verify that understanding before anyone submits it.
6. Run the same tasks with Arabic and English, both themes, large text, narrow and landscape layouts, screen reader, reduced motion, keyboard and system Back. Use synthetic examples and the [existing study protocol](../testing/navigation-action-center-study.md). No winner has been established.

### Evidence trail

- [Home composition](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeScreen.kt), [saved and running states](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeLead.kt), [row action](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeSummaryRow.kt), [coverage and gap list](../../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthCoverageStrip.kt).
- [App navigation](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt), [coverage page](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityScoreScreen.kt), [tutorial resource](../../feature/analyze/src/main/res/values-en/device_tab.xml), [action resource](../../feature/securityscore/src/main/res/values-en/workspace.xml). Check the merged debug resources for device_recheck in values and values-en. The 15 December build uses the tutorial in both.
- [Type roles](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Type.kt), [design constraints](../../new%20designs/DESIGN-RULES.md), [native screen fixtures](../../app/src/test/kotlin/com/securex/NativeConsumerGalleryRenderTest.kt), [content fixtures](../../app/src/test/kotlin/com/securex/ContentGalleryRenderTest.kt), [Stage 4 test record](../engineering/phase-9-graduation-stage-4.md).
- Relevant local capture sets under output include scan-usability-audit/native (home-progress, home-save-failed, home-retained), home-gallery/reference-match (urgent, network-narrow), graduation-stage-3, device-phase-3/native, consumer-fidelity/native, network-action/native, network-fidelity/native, content-phase-4/native and settings-gallery/native. These are generated artifacts. Samples vary in date, scale, wrappers and data. A missing navigation bar in a component fixture is not evidence of a missing app tab.

**Decision for the next conversation.** Start with the full scan journey, especially the failed and incomplete outcomes. Use the same design principles to evaluate the other tabs once the owner has added their remaining notes. This assessment does not approve a replacement design or change the roadmap.
