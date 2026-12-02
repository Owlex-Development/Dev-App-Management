package com.owlex.devmanager.data.log

import android.content.Context
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The app's own log: everything is also sent to logcat and kept in a file, so it survives a
 * restart or a crash and can be read and copied from the Logs page. The file is capped: past
 * [MAX_BYTES] only the newest part is kept. Never throws.
 */
@Singleton
class AppLogger @Inject constructor(@ApplicationContext private val context: Context) {
    private val file = File(context.filesDir, FILE_NAME)
    private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "AppLog").apply { isDaemon = true } }
    private val lock = Any()

    private val timestamp = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    }

    fun info(tag: String, message: String) { Log.i(tag, message); record("I", tag, message, null) }
    fun warn(tag: String, message: String) { Log.w(tag, message); record("W", tag, message, null) }
    fun error(tag: String, message: String, error: Throwable? = null) { Log.e(tag, message, error); record("E", tag, message, error) }

    /** Used by the crash handler: the process may be gone before the writer thread runs, so write directly. */
    fun crash(thread: String, error: Throwable) = append(format("E", "CRASH", "Uncaught exception on $thread", error))

    private fun record(level: String, tag: String, msg: String, tr: Throwable?) {
        val line = format(level, tag, msg, tr)
        writer.execute { append(line) }
    }

    private fun format(level: String, tag: String, msg: String, tr: Throwable?): String = buildString {
        append(timestamp.get()!!.format(Date())).append(' ').append(level).append('/').append(tag).append(": ").append(msg).append('\n')
        if (tr != null) append(Log.getStackTraceString(tr)).append('\n')
    }

    private fun append(text: String) {
        synchronized(lock) {
            runCatching {
                file.appendText(text)
                if (file.length() > MAX_BYTES) {
                    val bytes = file.readBytes()
                    val tail = bytes.copyOfRange((bytes.size - KEEP_BYTES).toInt().coerceAtLeast(0), bytes.size)
                    // Start at a line boundary so the first line is not cut in half.
                    val start = tail.indexOf('\n'.code.toByte()).let { if (it < 0) 0 else it + 1 }
                    file.writeBytes(tail.copyOfRange(start, tail.size))
                }
            }
        }
    }

    private fun readOwn(): String {
        // Wait for the lines queued so far, so what was just logged is in what is read.
        runCatching { writer.submit { }.get() }
        return synchronized(lock) { runCatching { file.readText() }.getOrDefault("") }
    }

    fun clear() {
        runCatching { writer.submit { }.get() }
        synchronized(lock) { runCatching { file.writeText("") } }
        info("App", "Log cleared")
    }

    /** One text: a device and app summary, the app's own log, and this app's system log lines. */
    fun buildReport(): String = buildString {
        append("=== Owlex Manager log ===\n")
        append(summary())
        append("\n=== App log ===\n")
        append(readOwn().ifBlank { "(empty)\n" })
        append("\n=== System log (this app only, last $LOGCAT_LINES lines) ===\n")
        append(readLogcat())
    }

    private fun summary(): String = buildString {
        fun line(name: String, value: Any?) = append(name).append(": ").append(value).append('\n')
        val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
        line("Time", timestamp.get()!!.format(Date()))
        line("App", "${context.packageName} $version")
        line("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
        line("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        line("ABIs", Build.SUPPORTED_ABIS.joinToString())
        line("Locale", Locale.getDefault())
    }

    private fun readLogcat(): String = runCatching {
        val process = ProcessBuilder("logcat", "-d", "-v", "threadtime", "-t", LOGCAT_LINES.toString())
            .redirectErrorStream(true)
            .start()
        val text = process.inputStream.bufferedReader().use { it.readText() }
        process.destroy()
        text.ifBlank { "(empty)\n" }
    }.getOrElse { "(could not read the system log: ${it.message})\n" }

    private companion object {
        const val FILE_NAME = "app.log"
        const val MAX_BYTES = 300 * 1024L
        const val KEEP_BYTES = 150 * 1024L
        const val LOGCAT_LINES = 1500
    }
}
