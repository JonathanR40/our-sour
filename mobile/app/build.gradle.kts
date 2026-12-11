import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP: transforma las anotaciones de Room (@Entity, @Dao, @Query...) en código Kotlin
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.sour_jonathan"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.sour_jonathan"
        // Antes era 36 (solo Android 16). Con 26 se puede instalar desde Android 8.0
        minSdk = 26
        // 36 y no 37: con targetSdk 37 (Android 17) la conexión a la red local (10.0.2.2 o la IP del PC)
        // se bloquea si no se pide el permiso ACCESS_LOCAL_NETWORK. Con 36 basta el permiso INTERNET.
        targetSdk = 36
        versionCode = 3
        versionName = "3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ---------- Firma del APK (release) ----------
    // Los datos del keystore NO se escriben aquí (no deben subirse a GitHub).
    // Se leen del archivo keystore.properties de la carpeta mobile (está en .gitignore).
    // Ver FIRMAR_APK.md. Si el archivo no existe, se puede firmar igual desde
    // Build > Generate Signed App Bundle or APK.
    val archivoFirma = rootProject.file("keystore.properties")
    val datosFirma = Properties()
    if (archivoFirma.exists()) {
        archivoFirma.inputStream().use { datosFirma.load(it) }
    }

    signingConfigs {
        create("release") {
            if (archivoFirma.exists()) {
                storeFile = rootProject.file(datosFirma.getProperty("storeFile"))
                storePassword = datosFirma.getProperty("storePassword")
                keyAlias = datosFirma.getProperty("keyAlias")
                keyPassword = datosFirma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            if (archivoFirma.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // Base de datos local Room
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)

    // Lector de códigos QR (abre la cámara y devuelve el texto del código)
    implementation(libs.zxing.android.embedded)

    // Retrofit: llamadas HTTP al backend + Gson para convertir JSON <-> data class
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    // OkHttp: agrega el token JWT a cada petición (interceptor)
    implementation(libs.okhttp)
    // collectAsStateWithLifecycle (igual que el ejemplo del profesor)
    implementation(libs.androidx.lifecycle.runtime.compose)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
