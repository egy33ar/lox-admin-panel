# ProGuard Rules for LOX Admin Panel

# Hilt
-keep class dagger.hilt.** { *; }
-keep class dagger.internal.** { *; }
-dontwarn dagger.hilt.**
-dontwarn dagger.internal.**

# Room
-keep class androidx.room.** { *; }
-keep class com.lox.admin.data.local.** { *; }
-dontwarn androidx.room.**

# Retrofit & OkHttp
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Kotlinx Serialization / Moshi
-keep class kotlinx.serialization.** { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn kotlinx.serialization.**
-dontwarn com.squareup.moshi.**

# Coroutines
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Flow
-keep class kotlinx.coroutines.flow.** { *; }

# Material3 & Compose
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.ui.** { *; }
-dontwarn androidx.compose.material3.**
-dontwarn androidx.compose.ui.**

# WorkManager
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**

# Navigation
-keep class androidx.navigation.** { *; }
-dontwarn androidx.navigation.**

# Lifecycle
-keep class androidx.lifecycle.** { *; }
-dontwarn androidx.lifecycle.**

# DataStore
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

# Biometric
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# Our Models
-keep class com.lox.admin.data.api.** { *; }
-keep class com.lox.admin.domain.** { *; }
-keep class com.lox.admin.presentation.** { *; }
-keep class com.lox.admin.util.** { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep @SerializedName / @Json annotations
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
    @kotlinx.serialization.Serializable *;
}

# Prevent obfuscation of resource IDs
-keep class com.lox.admin.R
-keep class com.lox.admin.R$* {
    <fields>;
}

# WebRTC / CameraX (if used)
-dontwarn com.google.webrtc.**

# Keep public API
-keep class com.lox.admin.presentation.MainActivity { public *; }
-keep class com.lox.admin.LoxAdminApplication { public *; }