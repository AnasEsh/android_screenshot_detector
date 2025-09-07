package com.anasesh.screenshot_detector

import android.net.Uri

interface ScreenshotsListener {
    fun onScreenshotAdded(uri: Uri);
}