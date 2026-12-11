# ClearLens ProGuard / R8 rules
-keep class com.clearlens.app.model.** { *; }
-keep class com.clearlens.app.engine.** { *; }
-keep class com.clearlens.app.service.** { *; }
-keepclassmembers enum com.clearlens.app.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
