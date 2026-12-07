plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.assistantclinique.mobile"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.assistantclinique.mobile"
        minSdk = 26 // nécessaire pour SQLCipher perf + Jetpack Compose confortable
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
        )
    }

    // Conflits META-INF fréquents avec la combinaison Room+SQLCipher+kotlinx-serialization+Compose
    // (plusieurs AAR embarquent les mêmes fichiers de licence) — sans ça, le build release
    // (minifyEnabled) échoue typiquement avec "More than one file was found with OS independent path".
    packaging {
        resources {
            excludes += setOf(
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/DEPENDENCIES",
                "META-INF/*.kotlin_module",
            )
        }
    }
}

// exportSchema reste à false tant qu'il n'y a qu'une seule version de schéma
// (AppDatabase.kt v1) : rien à tracer encore, et les tâches KSP debug/release
// écrivant en parallèle dans le même dossier provoquent une race condition
// ("Empty schema file"). Dès la v2 (vraie migration), repasser à true et fixer
// room.schemaLocation à un dossier PAR VARIANTE (ex: "$projectDir/schemas/$name")
// pour éviter cette race, puis écrire le test de migration prévu dans Migrations.kt.

dependencies {
    // UI — BOM Compose : fixe des versions mutuellement compatibles pour tous les
    // artefacts Compose (évite les mismatches de version source de crashs runtime).
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    // Base de données chiffrée : Room + SQLCipher
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("net.zetetic:android-database-sqlcipher:4.5.4")
    implementation("androidx.sqlite:sqlite:2.4.0")

    // Purge en tâche de fond (TTL fiches)
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Reconnaissance vocale locale (Android SpeechRecognizer on-device)
    // pas de dépendance externe : android.speech.SpeechRecognizer (API framework)

    // Sérialisation JSON des protocoles et de la table de posologie
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    testImplementation("junit:junit:4.13.2")

    // Tests de migration Room (squelette prêt dès la première vraie migration — voir Migrations.kt)
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
}
