# Notification actions look up their handlers by name after the app process is recreated.
-keep,allowoptimization class * implements com.elianfabian.toki.TokiCommandHandler {
    public <init>();
}
-keep,allowoptimization class * implements com.elianfabian.toki.TokiTextReplyHandler {
    public <init>();
}

# WorkManager 2.10 opens its generated Room database through a no-argument constructor.
-keep,allowoptimization class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
}

# These platform types are guarded by API 37 checks in Toki and absent from the SDK 36 stubs.
-dontwarn android.app.Notification$Metric
-dontwarn android.app.Notification$Metric$*
-dontwarn android.app.Notification$MetricStyle
-dontwarn android.app.Notification$ProjectedExtender
-dontwarn android.app.Notification$BridgedNotificationMetadata
