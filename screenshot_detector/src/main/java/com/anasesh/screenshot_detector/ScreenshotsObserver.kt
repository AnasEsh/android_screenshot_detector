package com.anasesh.screenshot_detector;

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*


class ScreenshotsObserver(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val screenshotsListener: ScreenshotsListener
) : ContentObserver(
    Handler(Looper.getMainLooper())
) {
    private val urisToCheck = mutableListOf<Uri>()
    private val imagesUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
    private val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE;
    private var permissionGranted = false;
    private var registered = false;
    private var notificationJob: Job? = null;
    private var permissionRequestLauncher: ActivityResultLauncher<String>? = null;
    private fun checkPermissions(permissionRequestLauncher: ActivityResultLauncher<String>) {
        if (ActivityCompat.checkSelfPermission(
                context.applicationContext,
                requiredPermission
            ) != PackageManager.PERMISSION_GRANTED
        )
            return requestNecessaryPermissions(permissionRequestLauncher);
        permissionGranted = true;
        registerSelf()
    }

    private fun registerSelf() {
        if (registered)
            return;
        registered = true;
        context.contentResolver.registerContentObserver(imagesUri, true, this);
    }

    private fun requestNecessaryPermissions(permissionRequestLauncher: ActivityResultLauncher<String>) {
        permissionRequestLauncher.launch(requiredPermission)
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        if (!permissionGranted)
            uri?.let {
                urisToCheck.add(uri)
                permissionRequestLauncher?.launch(requiredPermission)
            }
        else
            uri?.let { checkLatestChange(it); }
    }

    private fun checkLatestChange(changedUri: Uri) {

        if (!changedUri.toString().contains(imagesUri.toString())) return;
        val query = "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?";

        context.contentResolver.query(
            imagesUri,
            arrayOf(MediaStore.Images.ImageColumns.DATE_TAKEN, MediaStore.Images.ImageColumns._ID),
            query,
            arrayOf("%Screenshots%"),
            "${MediaStore.Images.Media.DATE_TAKEN} DESC"
        ).use {
            if (it != null && it.moveToFirst()) {
                val idColumnIndex = it.getColumnIndexOrThrow(MediaStore.Images.ImageColumns._ID);
                val imgUri = ContentUris.withAppendedId(imagesUri, it.getLong(idColumnIndex));
                notify(imgUri);
            }
        }
    }

    fun onPermissionResultReceived(granted: Boolean): Unit {
        permissionGranted = granted;
        if (granted)
            urisToCheck.forEach { checkLatestChange(it) }
    }

    fun start(permissionRequestLauncher: ActivityResultLauncher<String>) {
        this.permissionRequestLauncher = permissionRequestLauncher;
        registerSelf()
    }

    fun stop() {
        if (!registered) return;
        notificationJob?.cancel();
        context.contentResolver.unregisterContentObserver(this);
        registered = false;
    }

    private fun notify(uri: Uri) {
        notificationJob?.cancel();
        notificationJob = lifecycleOwner.lifecycleScope.launch {
            delay(450)
            if (isActive) {
                withContext(Dispatchers.Main) {
                    screenshotsListener.onScreenshotAdded(uri);
                }
                notificationJob = null;
            }
        };
    }
}