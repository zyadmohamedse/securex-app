# Release builds remove verbose/debug/info logging entirely, so sensitive data
# (URLs, message text, app inventories) can never leak through logs.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
