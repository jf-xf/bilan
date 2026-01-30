# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# 基本保留规则
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends androidx.appcompat.app.AppCompatActivity
-keep public class * extends androidx.fragment.app.Fragment

# 保留数据库相关类
-keep class com.navy.calculator.tool.DatabaseHelper { *; }
-keep class com.navy.calculator.tool.** { *; }

# 保留数据模型类
-keepclassmembers class com.navy.calculator.tool.ShipData {
    public <methods>;
    public <fields>;
}

-keepclassmembers class com.navy.calculator.tool.EquipmentData {
    public <methods>;
    public <fields>;
}

-keepclassmembers class com.navy.calculator.tool.CalculationResult {
    public <methods>;
    public <fields>;
}

# 保留公式管理器
-keep class com.navy.calculator.tool.FormulaManager {
    public *;
}

# 保留Gson序列化
-keepattributes Signature
-keepattributes *Annotation*
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.** { *; }

# 保留资源
-keepclassmembers class **.R$* {
    public static <fields>;
}

# 保留BuildConfig
-keep class com.navy.calculator.tool.BuildConfig { *; }

# 移除日志
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}