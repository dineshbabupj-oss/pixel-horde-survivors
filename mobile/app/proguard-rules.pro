# WebView JS bridge must not be stripped.
-keepclassmembers class com.pixelhorde.survivors.MainActivity$AdsBridge {
    public *;
}
