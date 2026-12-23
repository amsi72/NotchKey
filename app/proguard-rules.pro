# NotchKey ProGuard / R8 Rules
-keep class com.notchkey.app.data.model.** { *; }
-keep class com.notchkey.app.service.NotchAccessibilityService { *; }
-keep class com.notchkey.app.engine.UpdateInstallReceiver { *; }
-keep class com.notchkey.app.action.QrScannerActivity { *; }

# ZXing
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
