package com.rahatgul.shiftmate

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. @HiltAndroidApp triggers Hilt's code generation
 * and makes dependency injection available across the whole app.
 */
@HiltAndroidApp
class ShiftMateApp : Application()
