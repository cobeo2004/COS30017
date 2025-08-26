package com.example.assignmentone.utils

import android.util.Log

/**
* A simple wrapper that wraps around the [Log].
*
* For the sake of simplicity, instead of using the android.util.log directly, for example:
* ```kt
*   val a = Log.d("a", "some log");
*   val b = Log.d("a", "another log");
* ```
* We can simplify the log by unify all the logs into a single tag:
* ```kt
*   val log = SimpleLog("a");
*   log.d("some log");
*   log.d("another log");
* ```
*
* @param String tag - Tag to be used for logging
* */
class SimpleLog(private val tag: String) {

    // Debug logs
    fun d(msg: String) = Log.d(tag, msg)
    fun d(msg: String, tr: Throwable) = Log.d(tag, msg, tr)

    // Error logs
    fun e(msg: String) = Log.e(tag, msg)
    fun e(msg: String, tr: Throwable) = Log.e(tag, msg, tr)

    // Info logs
    fun i(msg: String) = Log.i(tag, msg)
    fun i(msg: String, tr: Throwable) = Log.i(tag, msg, tr)

    // Verbose logs
    fun v(msg: String) = Log.v(tag, msg)
    fun v(msg: String, tr: Throwable) = Log.v(tag, msg, tr)

    // Warning logs
    fun w(msg: String) = Log.w(tag, msg)
    fun w(msg: String, tr: Throwable) = Log.w(tag, msg, tr)
    fun w(tr: Throwable) = Log.w(tag, tr)

    // What a Terrible Failure logs
    fun wtf(msg: String) = Log.wtf(tag, msg)
    fun wtf(msg: String, tr: Throwable) = Log.wtf(tag, msg, tr)
    fun wtf(tr: Throwable) = Log.wtf(tag, tr)

    // Utility methods
    fun println(priority: Int, msg: String) = Log.println(priority, tag, msg)
    fun isLoggable(level: Int) = Log.isLoggable(tag, level)
    fun getStackTraceString(tr: Throwable) = Log.getStackTraceString(tr)
}