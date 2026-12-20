# Phase 9 · Network release polish

The Private DNS guide lives under **Network → Additional security → Set up Private DNS**. When the scan options show a Private DNS setup shortcut, it opens that same guide with the DNS section expanded. Back returns to the previous Network panel. The guide uses the existing accordion, connected numbered steps, and theme colors in Arabic and English.

`NetworkProtectionPanels.kt` owns the guide presentation. The Google Public DNS hostname is an explicitly labeled example. The copy action puts only that fixed hostname on the system clipboard. The Settings action uses the existing app navigation callback and shows a manual fallback when the OS cannot open the screen. Android applies the change only after the user enters the chosen hostname and saves. The guide includes a recovery path via Automatic if websites stop loading. Opening the guide or Settings does not count as a scan or resolve a finding.

References: [Android Private DNS setup](https://support.google.com/android/answer/9654714) and [Google Public DNS hostname](https://developers.google.com/speed/public-dns/docs/using#android).

## Device and release acceptance

Debug APK assembly, app debug lint, all 34 focused Network tests, and unsigned release assembly with R8 and resource shrinking passed. The release optimizer needed the repository's standard release heap. The new screen test covers opening the accordion, copying the example, an explicit Settings action, and recovery after a failed launch. ADB listed no connected devices during this pass.

Verify the DNS guide in Arabic and English, light and dark, narrow and landscape, large text, and TalkBack. Verify copy and Settings navigation on real Android variants. Before publication, verify selected-app blocking on Wi-Fi and mobile data, live edits, stop, reboot restoration, and VPN takeover. Repeat the basic scan and optional-consent flow on a real device. Record the Play VPN declaration and signed release evidence in the existing release checklist.
