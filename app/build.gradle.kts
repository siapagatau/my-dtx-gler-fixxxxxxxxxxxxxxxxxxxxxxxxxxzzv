plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.kendang.realpads"
    compileSdk = 34
    ndkVersion = "26.1.10909125"

    defaultConfig {
        // Base applicationId TANPA suffix ".free"/".premium" di sini - suffix-nya
        // dikasih lewat productFlavors di bawah (applicationIdSuffix), jadi APK FREE
        // jadi com.kendang.realpads.gler.free dan APK PREMIUM jadi
        // com.kendang.realpads.gler.premium. Dua applicationId yang beda ini yang
        // bikin kedua versi bisa diinstall BERBARENGAN di HP yang sama tanpa saling
        // timpa (Android nganggep keduanya app yang beda sepenuhnya).
        applicationId = "com.kendang.realpads.gler"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++17"
                arguments += listOf("-DANDROID_STL=c++_shared")
            }
        }
    }

    // 1 dimensi flavor "tier": free (preset P3-P8 & TEMA dikunci, ikon "FREE") vs
    // premium (semua fitur kebuka, ikon "DTX") - dibangun dari SATU source tree yang
    // sama (app/src/main), cuma beda applicationId/nama/ikon (lewat source set
    // app/src/free/res & app/src/premium/res) dan 1 flag BuildConfig.IS_PREMIUM yang
    // dibaca MainActivity buat nentuin fitur mana yang dikunci.
    flavorDimensions += "tier"
    productFlavors {
        create("free") {
            dimension = "tier"
            applicationIdSuffix = ".free"
            versionNameSuffix = "-free"
            resValue("string", "app_name", "APK DTX FREE")
            buildConfigField("boolean", "IS_PREMIUM", "false")
        }
        create("premium") {
            dimension = "tier"
            applicationIdSuffix = ".premium"
            versionNameSuffix = "-premium"
            resValue("string", "app_name", "APK DTX PREMIUM")
            buildConfigField("boolean", "IS_PREMIUM", "true")
        }
    }

    buildFeatures {
        compose = true
        prefab = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    packaging {
        resources.excludes.add("META-INF/*")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    // Ikon vektor (record/play/switch) buat gantiin emoji & label teks di tombol
    // strip kontrol, biar tampilannya konsisten di semua device/font (emoji bisa
    // beda-beda gambarnya tergantung vendor, ikon vektor selalu sama persis).
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("com.google.oboe:oboe:1.9.3")
    // encoder PCM -> MP3 buat fitur record. Exclude com.android.support: TAndroidLame
    // masih narik support-compat lama yang isi class-nya bentrok (duplicate class)
    // sama androidx.core yang udah kita pakai di atas.
    implementation("com.github.naman14:TAndroidLame:1.1") {
        exclude(group = "com.android.support")
    }
}
