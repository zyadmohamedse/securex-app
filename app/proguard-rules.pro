# Release builds remove verbose/debug/info logging entirely, so sensitive data
# is not intentionally logged. This is defense in depth, not proof that every log is safe:
# warning/error calls would survive. The release privacy gate rejects production logging calls.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
