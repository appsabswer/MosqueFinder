# Preserve Kotlinx Serialization & Firestore/Room models under R8 release minification
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-keep,includedescriptorclasses class com.abswer.mosquefinder.domain.model.** { *; }
-keep,includedescriptorclasses class com.abswer.mosquefinder.data.local.entity.** { *; }
-keep,includedescriptorclasses class com.abswer.mosquefinder.data.remote.CatalogDistrictEntry { *; }
-keep,includedescriptorclasses class com.abswer.mosquefinder.data.remote.UploadedPhotoUrls { *; }

-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-keepclassmembers class **$$serializer {
    *;
}
