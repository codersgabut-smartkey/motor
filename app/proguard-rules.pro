# Preserve line numbers for readable crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room database, DAO, and entity constructors/fields required by generated SQLite code
-keep class * extends androidx.room.RoomDatabase
-keep class com.sarama.motor.data.WifiMotorDatabase { *; }
-keep class com.sarama.motor.data.WifiMotorDao { *; }
-keep class com.sarama.motor.data.MotorEntity { *; }

# Keep Android entrypoints (Application, Activity, Services, Tile, Widget)
-keep class com.sarama.motor.WifiMotorApp { *; }
-keep class com.sarama.motor.MainActivity { *; }
-keep class com.sarama.motor.service.FloatingControlService { *; }
-keep class com.sarama.motor.service.MotorDiscoveryService { *; }
-keep class com.sarama.motor.service.MotorQuickTileService { *; }
-keep class com.sarama.motor.widget.MotorWidgetProvider { *; }
-keep class com.sarama.motor.widget.MotorWidgetActionReceiver { *; }

-keep @androidx.annotation.Keep class * {
    <init>(...);
    *;
}

# Strip debug/verbose logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Suppress optional desktop/JVM warnings referenced by OkHttp or Coroutines
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
