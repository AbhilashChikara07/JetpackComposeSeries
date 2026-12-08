package com.chikara.jetpackcomposeseries.core.common

import android.util.Log

object Logger {

    private const val DEFAULT_TAG = "AppLogger"

    fun d(tag: String = DEFAULT_TAG, message: String) {
        runLog(tag, message) { Log.d(tag, message) }
    }

    fun i(tag: String = DEFAULT_TAG, message: String) {
        runLog(tag, message) { Log.i(tag, message) }
    }

    fun w(tag: String = DEFAULT_TAG, message: String) {
        runLog(tag, message) { Log.w(tag, message) }
    }

    fun e(tag: String = DEFAULT_TAG, message: String, throwable: Throwable? = null) {
        runLog(tag, message) {
            if (throwable != null) {
                Log.e(tag, message, throwable)
            } else {
                Log.e(tag, message)
            }
        }
    }

    fun v(tag: String = DEFAULT_TAG, message: String) {
        runLog(tag, message) { Log.v(tag, message) }
    }

    private inline fun runLog(tag: String, message: String, block: () -> Int) {
        try {
            block()
        } catch (_: RuntimeException) {
            println("[$tag] $message")
        }
    }
}
