# CompPrism ProGuard / R8 Full-Mode Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.compprism.domain.model.**$$serializer { *; }
-keepclassmembers class com.northfield.compprism.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.compprism.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.compprism.data.remote.**$$serializer { *; }
-keepclassmembers class com.northfield.compprism.data.remote.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.compprism.data.remote.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Entities & Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepclassmembers class com.google.firebase.ai.** { *; }
-keepclassmembers class com.google.firebase.auth.** { *; }
-keepclassmembers class com.google.firebase.firestore.** { *; }
-dontwarn org.slf4j.**

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Jetpack Glance
-keep class androidx.glance.** { *; }
