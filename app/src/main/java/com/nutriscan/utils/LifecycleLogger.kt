package com.nutriscan.utils

import android.util.Log

object LifecycleLogger {
    private const val TAG = "Lifecycle"

    fun logOnCreate(activityName: String) {
        Log.d(TAG, "$activityName: onCreate")
    }

    fun logOnStart(activityName: String) {
        Log.d(TAG, "$activityName: onStart")
    }

    fun logOnResume(activityName: String) {
        Log.d(TAG, "$activityName: onResume")
    }

    fun logOnPause(activityName: String) {
        Log.d(TAG, "$activityName: onPause")
    }

    fun logOnStop(activityName: String) {
        Log.d(TAG, "$activityName: onStop")
    }

    fun logOnDestroy(activityName: String) {
        Log.d(TAG, "$activityName: onDestroy")
    }
}
