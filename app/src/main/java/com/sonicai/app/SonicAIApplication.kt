package com.sonicai.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * SonicAI Application class.
 * Entry point for Hilt dependency injection.
 * Annotated with @HiltAndroidApp to trigger Hilt code generation.
 */
@HiltAndroidApp
class SonicAIApplication : Application()
