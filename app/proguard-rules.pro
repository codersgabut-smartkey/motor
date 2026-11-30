# Preserve line numbers for readable crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room database, DAO, and entity constructors/fields required by generated SQLite code
-keep class * extends androidx.room.RoomDatabase
-keep class com.example.data.WifiMotorDatabase { *; }
-keep class com.example.data.WifiMotorDao { *; }
-keep class com.example.data.MotorEntity { *; }

# Keep Android entrypoints (Application, Activity, Services, Tile, Widget)
-keep class com.example.WifiMotorApp { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.service.FloatingControlService { *; }
-keep class com.example.service.MotorDiscoveryService { *; }
-keep class com.example.service.MotorQuickTileService { *; }
-keep class com.example.widget.MotorWidgetProvider { *; }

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
