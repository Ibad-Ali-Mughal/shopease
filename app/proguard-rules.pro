# Keep model classes used for JSON (de)serialization
-keep class com.shopease.app.model.** { *; }
-keep class com.shopease.app.data.network.** { *; }
# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
