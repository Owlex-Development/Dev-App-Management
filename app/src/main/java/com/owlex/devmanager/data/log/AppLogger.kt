package com.owlex.devmanager.data.log

import android.util.Log
import com.owlex.devmanager.data.local.AppLogEntity
import com.owlex.devmanager.data.local.LogDao
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/** Writes important events and errors to the in-app log (Settings > Logs). Never throws. */
@Singleton
class AppLogger @Inject constructor(private val dao: LogDao) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var writes = 0

    fun info(tag: String, message: String) = write("INFO", tag, message)
    fun warn(tag: String, message: String) = write("WARN", tag, message)
    fun error(tag: String, message: String, error: Throwable? = null) =
        write("ERROR", tag, if (error == null) message else message + "\n" + Log.getStackTraceString(error))

    private fun write(level: String, tag: String, message: String) {
        Log.println(if (level == "ERROR") Log.ERROR else Log.INFO, tag, message)
        scope.launch { save(level, tag, message) }
    }

    /** Used by the crash handler: the process is about to die, so the line is written before returning. */
    fun crash(thread: String, error: Throwable) {
        runCatching {
            runBlocking { save("ERROR", "Crash", "Uncaught exception on $thread\n" + Log.getStackTraceString(error)) }
        }
    }

    private suspend fun save(level: String, tag: String, message: String) {
        runCatching {
            dao.insert(AppLogEntity(level = level, tag = tag, message = message.take(MAX_MESSAGE)))
            if (++writes % TRIM_EVERY == 0) dao.trim(KEEP)
        }
    }

    private companion object {
        const val MAX_MESSAGE = 6000
        const val KEEP = 1000
        const val TRIM_EVERY = 50
    }
}
