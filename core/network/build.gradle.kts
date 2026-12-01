plugins {
    alias(libs.plugins.homecon.android.library)
}

android {
    namespace = "com.homecon.core.network"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.core)
    implementation(libs.kotlinx.coroutines.android)
}
