-keepclassmembers class com.darkmodestudio.kitbox.bridge.KitBoxBridge {
    @android.webkit.JavascriptInterface <methods>;
}

# PdfBox-Android reflection and optional desktop/crypto references
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**
-dontwarn com.tom_roush.fontbox.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.xml.**
-dontwarn org.apache.commons.logging.**
-dontwarn org.bouncycastle.**

# ZXing QR engine
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
