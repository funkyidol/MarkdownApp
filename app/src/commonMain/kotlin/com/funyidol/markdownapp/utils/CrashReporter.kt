package com.funyidol.markdownapp.utils

import io.github.oshai.kotlinlogging.KotlinLogging

/**
 * Initializes platform-specific persistent error logging to [logDirectory].
 * Writes ERROR-level entries to rolling log files via the configured SLF4J backend.
 *
 * Call this once at application startup, before any other code that might throw.
 * Each platform (desktop / Android) provides the actual implementation.
 */
expect fun initPersistentErrorLogging(logDirectory: String)

/**
 * Entry point for persistent crash and error logging.
 *
 * Usage:
 *   CrashReporter.initialize("/path/to/logs")     // once at startup
 *   CrashReporter.error("MyTag", "message", e)     // anywhere at runtime
 *
 * Logs are written to rolling files (daily rotation, ERROR level only)
 * and can be inspected later to diagnose production crashes.
 */
object CrashReporter {
    private val logger = KotlinLogging.logger("CrashReporter")
    private var initialized = false

    /**
     * One-time initialization. Sets up the platform logging backend and
     * registers a global uncaught-exception handler so that every crash
     * is captured in the persistent log files.
     */
    fun initialize(logDir: String) {
        if (initialized) return
        initialized = true
        initPersistentErrorLogging(logDir)
        logger.info { "CrashReporter initialized. Error logs at: $logDir" }
    }

    /**
     * Record an ERROR-level entry tagged with [tag].
     * The [throwable] stack trace is included when present.
     */
    fun error(tag: String, message: String, throwable: Throwable? = null) {
        KotlinLogging.logger(tag).error(throwable) { message }
    }
}
