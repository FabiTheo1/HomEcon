plugins {
    alias(libs.plugins.homecon.android.library)
}

android {
    namespace = "com.homecon.core.cloud"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(libs.kotlinx.coroutines.android)
}
