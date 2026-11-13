# Suppress missing classes warnings for optional PDFBox, Apache POI, PDFium, ETSI, and OpenXML features
-dontwarn com.gemalto.jp2.JP2Decoder
-dontwarn java.awt.**
-dontwarn javax.xml.bind.**
-dontwarn com.shockwave.pdfium.**
-dontwarn com.tom_roush.pdfbox.**
-dontwarn org.apache.poi.**
-dontwarn org.etsi.**
-dontwarn org.openxmlformats.**

# R8 Optimization & Code Shrinking Rules
-repackageclasses ''
-allowaccessmodification

# Keep essential entry points
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}