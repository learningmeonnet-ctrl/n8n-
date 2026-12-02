# RIO Studio ProGuard rules
# Add project-specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /opt/android-sdk/build-tools/33.0.2/proguard/default.proguard.txt
# (or the corresponding location of the Android SDK).

# Keep RIO's data contract classes for serialization
-keep class com.riostudio.app.model.DataContracts.** { *; }

# Keep AndroidX classes
-keep class androidx.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Preserve entry points
-keep class com.riostudio.app.presentation.MainActivity { *; }
