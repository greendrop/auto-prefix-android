plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.aboutlibraries)
}

android {
    namespace = "link.greendrop.autoprefix"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "link.greendrop.autoprefix"
        minSdk = 29
        targetSdk = 37
        // versionCode = major * 10000 + minor * 100 + patch（0.1.0 → 100）。docs/release.md を参照。
        versionCode = 102
        versionName = "0.1.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // 署名鍵は Git に置かない。環境変数が揃っているときだけ、リリースに署名する（docs/release.md）。
    val releaseKeystore = System.getenv("AUTOPREFIX_KEYSTORE")
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("AUTOPREFIX_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("AUTOPREFIX_KEY_ALIAS")
                keyPassword = System.getenv("AUTOPREFIX_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    bundle {
        // アプリ内で言語を切り替えるので、.aab を言語ごとに分割しない（分割すると、端末の言語の文字列しか入らない）。
        language {
            enableSplit = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        // 翻訳の漏れ（日本語だけ・English だけの文言）は、警告にせずエラーにする。
        error += setOf("MissingTranslation", "ExtraTranslation")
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
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.profileinstaller)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}