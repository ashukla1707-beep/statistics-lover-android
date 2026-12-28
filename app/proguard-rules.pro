-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep Razorpay's WebView UPI bridge SDK entry points.
-keep class com.razorpay.** { *; }
