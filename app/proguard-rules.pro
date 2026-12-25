# Keep kotlinx.serialization serializers for navigation routes & DataStore payloads
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.jchuang1977.runeward.**$$serializer { *; }
-keepclassmembers class com.jchuang1977.runeward.** {
    *** Companion;
}
-keepclasseswithmembers class com.jchuang1977.runeward.** {
    kotlinx.serialization.KSerializer serializer(...);
}
