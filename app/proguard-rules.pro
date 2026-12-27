# Keep Jsoup and OkHttp classes
-keepattributes *Annotation*
-keepclassmembers class com.mlritm.anvaya.data.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.jsoup.**
