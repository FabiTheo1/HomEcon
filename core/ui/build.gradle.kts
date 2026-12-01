plugins {
    alias(libs.plugins.homecon.android.library)
    alias(libs.plugins.homecon.android.compose)
}

android {
    namespace = "com.homecon.core.ui"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
}
