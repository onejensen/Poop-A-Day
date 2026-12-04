# Keep line numbers for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Gson - keep serialized model classes
-keep class com.sozolabs.poop_a_day.data.** { *; }

# Google AdMob
-keep class com.google.android.gms.ads.** { *; }

# Keep Compose
-dontwarn androidx.compose.**
