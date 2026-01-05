package com.company.barcodescanner.util
import android.provider.Settings
import android.content.Context

object DeviceUtil {
    fun getDeviceId(context: Context): String =
        Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
}