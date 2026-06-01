# Add project specific ProGuard rules here.
# By default, the rules in this file are appended to the default ProGuard rules.

# Retain GSON model serialization
-keepattributes Signature, *Annotation*, InnerClasses
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Retain Room database classes
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Retain iText classes
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**
