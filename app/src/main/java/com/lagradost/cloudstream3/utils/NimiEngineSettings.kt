package com.lagradost.cloudstream3.utils

import android.app.ActivityManager
import android.content.Context
import android.os.PowerManager
import com.lagradost.cloudstream3.CloudStreamApp

/** App-wide preferences, separate from library, account, extension and download storage. */
internal object NimiEngineSettings {
    private const val FILE = "nimiflow_engine"
    private const val KEY = "performance_mode"

    fun mode(context: Context?): NimiPerformanceMode {
        val value = context?.getSharedPreferences(FILE, Context.MODE_PRIVATE)?.getString(KEY, null)
        return NimiPerformanceMode.fromStored(value)
    }

    fun save(context: Context, mode: NimiPerformanceMode) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, mode.name).apply()
    }

    fun policy(context: Context? = CloudStreamApp.context): NimiPerformancePolicy =
        policyFor(context, mode(context))

    fun policyFor(context: Context?, mode: NimiPerformanceMode): NimiPerformancePolicy {
        val activityManager = context?.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val powerManager = context?.getSystemService(Context.POWER_SERVICE) as? PowerManager
        return NimiEnginePolicy.resolve(
            requested = mode,
            lowRam = activityManager?.isLowRamDevice != false,
            batterySaver = powerManager?.isPowerSaveMode == true,
        )
    }
}
