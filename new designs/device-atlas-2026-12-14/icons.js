// Android sx_ic_* vector paths from core/designsystem, frozen for this review.
const nativeIcons = {
    "device_phone":  "\u003cpath d=\"M6,2 H18 V22 H6 Z M10,18 H14\"/\u003e",
    "home":  "\u003cpath d=\"M3 10 12 3l9 7v11H3z\"/\u003e\u003cpath d=\"M9 21v-7h6v7\"/\u003e",
    "wifi":  "\u003cpath d=\"M2 8a16 16 0 0 1 20 0M6 12a10 10 0 0 1 12 0M10 16a4 4 0 0 1 4 0\"/\u003e\u003cpath d=\"M11.3,19.0a0.7,0.7 0 1,0 1.4,0a0.7,0.7 0 1,0 -1.4,0\"/\u003e",
    "apps":  "\u003cpath d=\"M4,3h5a1,1 0 0 1 1,1v5a1,1 0 0 1 -1,1h-5a1,1 0 0 1 -1,-1v-5a1,1 0 0 1 1,-1z\"/\u003e\u003cpath d=\"M15,3h5a1,1 0 0 1 1,1v5a1,1 0 0 1 -1,1h-5a1,1 0 0 1 -1,-1v-5a1,1 0 0 1 1,-1z\"/\u003e\u003cpath d=\"M4,14h5a1,1 0 0 1 1,1v5a1,1 0 0 1 -1,1h-5a1,1 0 0 1 -1,-1v-5a1,1 0 0 1 1,-1z\"/\u003e\u003cpath d=\"M15,14h5a1,1 0 0 1 1,1v5a1,1 0 0 1 -1,1h-5a1,1 0 0 1 -1,-1v-5a1,1 0 0 1 1,-1z\"/\u003e",
    "alert":  "\u003cpath d=\"M12 2 22 20H2zM12 8v6M12 17h.01\"/\u003e",
    "check":  "\u003cpath d=\"m4 12 5 5L20 5\"/\u003e",
    "camera":  "\u003cpath d=\"M3 7h4l2-3h6l2 3h4v12H3z\"/\u003e\u003cpath d=\"M9,13.0a3,3 0 1,0 6,0a3,3 0 1,0 -6,0\"/\u003e",
    "book":  "\u003cpath d=\"M3 5h7l2 2 2-2h7v15h-7l-2 2-2-2H3zM12 7v13\"/\u003e",
    "clock":  "\u003cpath d=\"M3,12.0a9,9 0 1,0 18,0a9,9 0 1,0 -18,0\"/\u003e\u003cpath d=\"M12 7v5l3 2\"/\u003e",
    "eye":  "\u003cpath d=\"M2 12c3-4 6-6 10-6s7 2 10 6c-3 4-6 6-10 6s-7-2-10-6z\"/\u003e\u003cpath d=\"M9,12.0a3,3 0 1,0 6,0a3,3 0 1,0 -6,0\"/\u003e",
    "fingerprint":  "\u003cpath d=\"M8 12a4 4 0 0 1 8 0v3 M5 13v-1a7 7 0 0 1 14 0v4 M11 21c2-3 2-6 2-9 M8 16c0 2-1 4-2 5 M16 19l-1 3 M3 9a10 10 0 0 1 18 0\"/\u003e",
    "info":  "\u003cpath d=\"M3,12.0a9,9 0 1,0 18,0a9,9 0 1,0 -18,0\"/\u003e\u003cpath d=\"M12 11v6M12 7h.01\"/\u003e",
    "list":  "\u003cpath d=\"M8 6h13M8 12h13M8 18h13M3 6h1M3 12h1M3 18h1\"/\u003e",
    "lock":  "\u003cpath d=\"M7,10h10a2,2 0 0 1 2,2v7a2,2 0 0 1 -2,2h-10a2,2 0 0 1 -2,-2v-7a2,2 0 0 1 2,-2z\"/\u003e\u003cpath d=\"M8 10V7a4 4 0 0 1 8 0v3\"/\u003e",
    "scan":  "\u003cpath d=\"M4 9V5h5m6 0h5v4m0 6v4h-5m-6 0H4v-4M8 12h8\"/\u003e",
    "shield":  "\u003cpath d=\"M12 2 20 5v6c0 5-3 8-8 11-5-3-8-6-8-11V5z\"/\u003e\u003cpath d=\"m8 12 3 3 5-6\"/\u003e",
    "settings_gear":  "\u003cpath d=\"M9.6,3.4 H14.4 L15,6.2 L17,7.35 L19.7,6.5 L22.1,10.65 L20,12 L20,14.25 L22.1,15.8 L19.7,19.9 L17,19.15 L15,20.3 L14.4,23 H9.6 L9,20.3 L7,19.15 L4.3,19.9 L1.9,15.8 L4,14.25 L4,12 L1.9,10.65 L4.3,6.5 L7,7.35 L9,6.2 Z M15.6,13.2 A3.6,3.6 0,1 1,8.4 13.2 A3.6,3.6 0,1 1,15.6 13.2 Z\"/\u003e",
    "trash":  "\u003cpath d=\"M5 6h14M9 4h6M7 6l1 15h8l1-15M10 10v7m4-7v7\"/\u003e",
    "help":  "\u003cpath d=\"M3,12.0a9,9 0 1,0 18,0a9,9 0 1,0 -18,0\"/\u003e\u003cpath d=\"M9 9a3 3 0 0 1 6 0c0 2-3 3-3 5m0 4h.01\"/\u003e",
    "link":  "\u003cpath d=\"m9 15 6-6M10 7l1-1a5 5 0 0 1 7 7l-2 2M8 9l-2 2a5 5 0 0 0 7 7l1-1\"/\u003e",
    "message":  "\u003cpath d=\"M4 5h16v12H9l-5 4zM8 10h8M8 14h6\"/\u003e"
};
