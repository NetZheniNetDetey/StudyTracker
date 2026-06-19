package com.studytracker.shared.platform

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build

internal class AndroidPlatformInfo(
    private val context: Context,
) : PlatformInfo {

    override val isDebug: Boolean
        get() = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    override val osVersion: String
        get() = Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT.toString()

    override val appVersion: String
        get() = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "unknown"

    override val deviceModel: String?
        get() = Build.MODEL
}
