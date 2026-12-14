# Release R8 / ProGuard kuralları - Ses Koruyucu

# Çökme raporlarında satır numaralarını koru, dosya adlarını sadeleştir
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# AndroidManifest bileşenlerini (Activity, Service, JobService, BroadcastReceiver) koru
-keep public class com.example.MainActivity
-keep public class com.example.service.VolumeMonitorService
-keep public class com.example.service.VolumeWatchdogJobService
-keep public class com.example.receiver.VolumeAlarmReceiver
-keep public class com.example.receiver.BootCompletedReceiver

# ViewModel ve serileştirilebilir durum sınıfları
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Kotlin Coroutines ve DataStore uyumluluğu
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Üretim derlemesinde Debug Log çağrılarını temizle
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int d(...);
    public static int v(...);
}
