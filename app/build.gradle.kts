import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.google.services) // lee app/google-services.json (Firebase)
}

// URL del backend: se lee de local.properties (api.baseUrl) para no tocar este archivo
// cuando cambie la URL. Si no existe, usa la API desplegada en EC2.
//   API desplegada:   http://52.70.162.122/
//   Emulador + local: http://10.0.2.2:3000/
//   Teléfono + local: http://IP-DE-TU-PC:3000/   (misma red Wi-Fi)
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val apiBaseUrl: String = localProperties.getProperty("api.baseUrl", "http://52.70.162.122/")

// Firma de release: los datos del keystore viven en keystore.properties (NO se sube a GitHub).
// Plantilla: keystore.properties.example. También se aceptan variables de entorno (CI):
// MEDICATION_STORE_FILE, MEDICATION_STORE_PASSWORD, MEDICATION_KEY_ALIAS, MEDICATION_KEY_PASSWORD.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(key: String, env: String): String? =
    keystoreProperties.getProperty(key) ?: System.getenv(env)
val releaseStoreFile = signingValue("storeFile", "MEDICATION_STORE_FILE")

android {
    namespace = "com.example.medication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.medication"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Lo lee NetWorkModulo (BuildConfig.BASE_URL). Debe terminar en "/"
        buildConfigField("String", "BASE_URL", "\"$apiBaseUrl\"")

        // El tráfico HTTP sin cifrar solo se permite si la URL es http://.
        // Al pasar la API a https:// se desactiva solo, sin tocar el manifest.
        manifestPlaceholders["usesCleartext"] =
            if (apiBaseUrl.startsWith("http://")) "true" else "false"
    }

    // Si no hay keystore configurado, "release" se genera sin firmar (debug sigue funcionando)
    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile)
                storePassword = signingValue("storePassword", "MEDICATION_STORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "MEDICATION_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "MEDICATION_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (releaseStoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // WorkManager: sincronización de medicamentos en segundo plano (+ Hilt para los Workers)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // Firebase Cloud Messaging: el cuidador avisa al teléfono del paciente en cuanto cambia algo
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    // Corrutinas (ViewModels, escáner y generador de QR las usan directamente)
    implementation(libs.kotlinx.coroutines.android)

    // Red
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Base de  local (Room): copia de los medicamentos y sus fotos en el teléfono del paciente
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Cámara: corregir la orientación de la foto (EXIF)
    implementation(libs.androidx.exifinterface)

    // QR
    implementation(libs.play.services.code.scanner) // escanear (pantalla de cámara de Google, sin permiso CAMERA)
    implementation(libs.zxing.core)                 // generar el QR del cuidador

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}