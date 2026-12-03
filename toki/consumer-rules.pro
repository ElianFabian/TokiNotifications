# Notification actions look up their handlers by name after the app process is recreated.
-keep,allowoptimization class * implements com.elianfabian.toki.TokiCommandHandler {
    public <init>();
}
-keep,allowoptimization class * implements com.elianfabian.toki.TokiTextReplyHandler {
    public <init>();
}
