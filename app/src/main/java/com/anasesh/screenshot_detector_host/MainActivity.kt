package com.anasesh.screenshot_detector_host

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.anasesh.screenshot_detector.ScreenshotsListener
import com.anasesh.screenshot_detector.ScreenshotsObserver
import com.anasesh.screenshot_detector_host.ui.theme.screenshot_detectorTemplateTheme


class MainActivity : ComponentActivity(), ScreenshotsListener {
    val observer by lazy {
        ScreenshotsObserver(this, this, this)
    }

    override fun onStart() {
        super.onStart()
        observer.start(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            screenshot_detectorTemplateTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onScreenshotAdded(uri: Uri) {
        Log.i(this::class.java.name, "Sc detected $uri")
        val viewImageIntent = Intent(ACTION_VIEW, uri)
        startActivity(viewImageIntent)
    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    screenshot_detectorTemplateTheme {
        Greeting("Android")
    }
}