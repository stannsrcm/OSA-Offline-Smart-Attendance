# ProGuard rules for OSA
-keepclassmembers class * extends androidx.work.Worker {
    public <init>(android.content.Context,androidx.work.WorkerParameters);
}
-keep class com.osa.data.entity.** { *; }
-keep class com.osa.face.** { *; }
