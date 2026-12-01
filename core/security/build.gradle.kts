plugins {
    alias(libs.plugins.homecon.android.library)
}

android {
    namespace = "com.homecon.core.security"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
