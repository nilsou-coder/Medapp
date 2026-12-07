# Référencé par app/build.gradle.kts (buildTypes.release) — son absence ferait
# échouer tout build release avec isMinifyEnabled=true.

# Room : garde les entités et DAOs (générés/réfléchis par Room à l'exécution).
-keep class com.assistantclinique.mobile.data.db.entities.** { *; }
-keep interface com.assistantclinique.mobile.data.db.dao.** { *; }

# kotlinx.serialization : garde les classes @Serializable et leurs sérialiseurs générés.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.assistantclinique.mobile.**$$serializer { *; }
-keepclassmembers class com.assistantclinique.mobile.** {
    *** Companion;
}

# SQLCipher (JNI natif) : ne pas obfusquer/supprimer.
-keep class net.sqlcipher.** { *; }
-dontwarn net.sqlcipher.**
