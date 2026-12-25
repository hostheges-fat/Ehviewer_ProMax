package com.hippo.ehviewer.updater

import android.app.Activity
import android.content.Context
import android.widget.Toast

/**
 * EhviewerProMax has its own version line (1.0.x-umbra) and release
 * channel (Forge). The SXJ upstream updater is permanently disabled:
 * it compared upstream 2.0.2.11 against 1.0.0-umbra and prompted users
 * to "update" ProMax into stock SXJ on first launch. The whole upstream
 * check/download/dialog implementation was removed, not just bypassed,
 * so no entry point can resurrect it. Constants remain only because
 * the (now unreachable) UpdateDialog still references them.
 */
class AppUpdater private constructor() {
    companion object {
        const val VERSION: String = "version"
        const val VERSION_CODE: String = "versionCode"
        const val FILE_DOWNLOAD_URL: String = "fileDownloadUrl"
        const val MUST_UPDATE: String = "mustUpdate"
        const val UPDATE_CONTENT: String = "updateContent"
        const val TITLE: String = "title"
        const val CONTENT: String = "content"

        fun getInstance(context: Context): AppUpdater? = null

        fun isPossible(context: Context): Boolean = false

        @JvmStatic
        fun update(activity: Activity, manualChecking: Boolean) {
            if (manualChecking) {
                Toast.makeText(
                    activity,
                    "EhviewerProMax 不走 SXJ 上游更新，新版本见 Forge 构建页",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
