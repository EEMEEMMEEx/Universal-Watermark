# Universal Watermark R8 / ProGuard rules

# Preserve line numbers for readable stack traces
-keepattributes SourceFile,LineNumberTable,*Annotation*

# Hilt / Dagger
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }

# Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play In-App Updates
-keep class com.google.android.play.core.appupdate.** { *; }
-keep class com.google.android.play.core.install.** { *; }
-dontwarn com.google.android.play.core.splitcompat.**

# EXIF & Updater models
-keepclassmembers class com.universalwatermark.updater.** { *; }
-keep class androidx.exifinterface.media.ExifInterface { *; }
