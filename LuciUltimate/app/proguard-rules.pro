# Add any project specific keep options here
-keep class com.luci.ultimate.** { *; }

# Keep theme classes
-keep class com.luci.ultimate.models.Theme { *; }
-keep class com.luci.ultimate.managers.ThemeManager { *; }

# Keep service classes
-keep class com.luci.ultimate.services.** { *; }

# Keep UI components
-keep class com.luci.ultimate.ui.** { *; }

# Kotlin
-dontwarn kotlin.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}

# AndroidX
-keep class androidx.** { *; }
-keep interface androidx.** { *; }
-dontwarn androidx.**

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Palette
-keep class androidx.palette.graphics.** { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Audio effects
-keep class android.media.audiofx.** { *; }

# Prevent obfuscation of custom views
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
