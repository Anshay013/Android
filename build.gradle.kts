// Top-level build file
plugins {
    // Do NOT apply Compose plugin here
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
}

true // This ensures the file parses correctly
