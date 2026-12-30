# RECOVERY AI X INFINITY — TITAN X ∞ ProGuard Configuration
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Room Database entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class com.example.data.local.** { *; }
-dontwarn androidx.room.paging.**

# Moshi / Retrofit API DTOs
-keep class com.example.data.remote.** { *; }
-keepclassmembers class com.example.data.remote.** { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**

# ML Kit on-device Vision
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**

# WorkManager
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
