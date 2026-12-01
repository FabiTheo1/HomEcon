plugins {
    alias(libs.plugins.homecon.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.homecon.core.database"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)
}
