-keep class com.aib.allindianbullion.data.model.** { *; }
-keep class com.aib.allindianbullion.data.network.MetalsApiResponse { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn retrofit2.**

# Suppress Google Play Services warnings
-dontwarn com.google.android.gms.**
-dontnote com.google.android.gms.**
