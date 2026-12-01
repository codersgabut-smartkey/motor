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
-keep class com.example.widget.MotorWidgetActionReceiver { *; }

# Keep Firebase/ML Kit ComponentRegistrar constructors & methods for R8 Full Mode (AGP 8+/9+)
# (firebase-components 16.1.0 ships a legacy -keep rule without <init>() which R8 Full Mode strips)
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    public <init>();
    public java.util.List getComponents();
}
-keep class com.google.mlkit.common.internal.MlKitInitProvider { *; }
-keep class com.google.mlkit.common.internal.MlKitComponentDiscoveryService { *; }
-keep class com.google.mlkit.common.internal.CommonComponentRegistrar { *; }
-keep class com.google.mlkit.vision.common.internal.VisionCommonRegistrar { *; }
-keep class com.google.mlkit.vision.face.internal.FaceRegistrar { *; }
-keep @androidx.annotation.Keep class * {
    <init>(...);
    *;
}
-keep @com.google.android.gms.common.util.DynamiteApi public class * {
    <init>(...);
    public <fields>;
    public <methods>;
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
