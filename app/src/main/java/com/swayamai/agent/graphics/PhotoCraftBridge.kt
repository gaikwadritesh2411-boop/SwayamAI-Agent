package com.swayamai.agent.graphics

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Optional hand-off to the separately installed PhotoCraft Android editor.
 * We do not bundle or impersonate the third-party app; files are shared via
 * Android's content URI permission grant.
 */
object PhotoCraftBridge {
    const val PACKAGE_NAME = "ai.storyteller.photocraft"
    const val RELEASES_URL = "https://github.com/morte2437/photocraft-android/releases/latest"

    fun openImage(context: Context, imageUri: Uri): Boolean {
        val mime = context.contentResolver.getType(imageUri) ?: "image/*"
        val share = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = android.content.ClipData.newUri(context.contentResolver, "SwayamAI image", imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setPackage(PACKAGE_NAME)
        }
        return try {
            context.startActivity(share)
            true
        } catch (_: ActivityNotFoundException) {
            val install = Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(install)
            false
        }
    }

    fun launchEditor(context: Context): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME)
        if (launch != null) {
            context.startActivity(launch)
            return true
        }
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return false
    }
}
