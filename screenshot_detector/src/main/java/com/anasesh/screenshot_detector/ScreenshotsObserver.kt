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
import android.util.Log
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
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


    companion object {

        private val imagesUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        private val TAG = ScreenshotsObserver::class.simpleName
        val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private val urisToCheck = mutableListOf<Uri>()

    private var permissionGranted = false;
    private var registered = false;
    private var notificationJob: Job? = null;
    private var permissionRequestLauncher: ActivityResultLauncher<String>? = null;
    private fun updatePermissionFlag() {
        permissionGranted = permissionGranted ||
                context.checkSelfPermission(requiredPermission) == PackageManager.PERMISSION_GRANTED
        Log.d(TAG, "is granted ${permissionGranted}")
    }

    private fun registerSelf() {
        if (registered)
            return;
        registered = true;
        context.contentResolver.registerContentObserver(imagesUri, true, this);
        Log.d(TAG, "Started listening to content changes")
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        uri?.let {
            if (!permissionGranted) {
                urisToCheck.add(it)
                permissionRequestLauncher?.launch(requiredPermission)
            } else
                checkIfUriIsValidThenFire(it);
        }
    }

    private fun checkIfUriIsValidThenFire(changedUri: Uri) {

        if (!changedUri.toString().contains(imagesUri.toString())) return;
        // return notify(changedUri)
        val queryStr = "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?";
        context.contentResolver.query(
            imagesUri,
            arrayOf(MediaStore.Images.ImageColumns.DATE_ADDED, MediaStore.Images.ImageColumns._ID),
            queryStr,
            arrayOf("%Screenshot%"),
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        ).use {
            if (it != null && it.moveToFirst()) {
                val idColumnIndex = it.getColumnIndexOrThrow(MediaStore.Images.ImageColumns._ID);
                val imgUri = ContentUris.withAppendedId(imagesUri, it.getLong(idColumnIndex));
                notify(imgUri);
            }
        }
    }

    private fun onPermissionResultReceived(granted: Boolean): Unit {
        permissionGranted = granted;
        updatePermissionFlag()
        if (granted)
            registerSelf()
    }

    fun start() {
        updatePermissionFlag()
        if (permissionGranted)
            registerSelf()
    }

    fun start(permissionCaller: ActivityResultCaller) {
        updatePermissionFlag()
        if (!permissionGranted) {
            _requestPermissions(permissionCaller)
            return;
        }
        registerSelf()
    }

    private fun _requestPermissions(permissionCaller: ActivityResultCaller?) {
        if (permissionCaller != null && permissionRequestLauncher == null) {
            permissionRequestLauncher = permissionCaller.registerForActivityResult(
                ActivityResultContracts.RequestPermission(),
                ::onPermissionResultReceived
            )
        }
        permissionRequestLauncher?.launch(requiredPermission)
    }


    fun stop() {
        if (!registered) return;
        notificationJob?.cancel();
        context.contentResolver.unregisterContentObserver(this);
        registered = false;
    }

    @Synchronized
    private fun notify(uri: Uri) {
        // cancel the last notification job
        notificationJob?.cancel();
        // create new job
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