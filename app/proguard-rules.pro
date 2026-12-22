# MADAD Release R8 / ProGuard hardening rules

# Strip verbose debug/info/warning/error log calls from release bytecode
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# Preserve Firestore DTOs annotated with @Keep
-keep @androidx.annotation.Keep class * {
    *;
}
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}

# Preserve Credential Manager & Google Identity classes
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Hide original source filenames in release traces
-renamesourcefileattribute SourceFile
