pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {

    // 🔥 ĐỔI CÁI NÀY
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        google()
        mavenCentral()

        // 🔥 CHUẨN NHẤT
        maven { url = uri("https://storage.zego.im/maven") }

        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "DACN1"
include(":app")