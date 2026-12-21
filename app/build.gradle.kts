plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.shengeng.wanxiangqi"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.shengeng.wanxiangqi"
        minSdk = 30 // Android 11+：无线调试配对启动 Shizuku
        targetSdk = 34
        versionCode = 2
        versionName = "0.1.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Shizuku：借 shell 权限执行 input tap / swipe
    // 版本说明：Maven Central 上 API 库最新就是 13.1.5（2023-09-21 发布），
    // 没有 13.7.0 的 API 构件；13.7.0 是 Shizuku 管理器（thedjchi fork）的
    // 版本号，其内嵌的正是 API 13.1.5。依赖钉 13.1.5 即与 13.7.0 管理器匹配。
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    // ML Kit 中文 OCR：读取金币/等级/商店棋子名
    implementation("com.google.mlkit:text-recognition-chinese:16.0.1")

    testImplementation("junit:junit:4.13.2")
}
