package com.funyidol.markdownapp.utils

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.encoder.PatternLayoutEncoder
import ch.qos.logback.classic.filter.ThresholdFilter
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.rolling.RollingFileAppender
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy
import io.github.oshai.kotlinlogging.KotlinLogging
import org.slf4j.LoggerFactory
import java.io.File

actual fun initPersistentErrorLogging(logDirectory: String) {
    File(logDirectory).mkdirs()

    val lc = LoggerFactory.getILoggerFactory() as LoggerContext
    lc.reset()

    val appender = RollingFileAppender<ILoggingEvent>()
    appender.name = "CRASH_FILE"
    appender.file = "$logDirectory/markdownapp.log"
    appender.isAppend = true

    val rollingPolicy = TimeBasedRollingPolicy<ILoggingEvent>()
    rollingPolicy.fileNamePattern = "$logDirectory/markdownapp-%d{yyyy-MM-dd}.log"
    rollingPolicy.maxHistory = 14
    rollingPolicy.setParent(appender)
    rollingPolicy.start()
    appender.rollingPolicy = rollingPolicy

    val encoder = PatternLayoutEncoder()
    encoder.pattern = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n%ex{full}"
    encoder.context = lc
    encoder.start()
    appender.encoder = encoder

    val filter = ThresholdFilter()
    filter.setLevel("ERROR")
    filter.start()
    appender.addFilter(filter)

    appender.context = lc
    appender.start()

    val root = lc.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
    root.level = Level.ERROR
    root.addAppender(appender)

    val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, ex ->
        KotlinLogging.logger("ANDROID_UNCAUGHT").error(ex) {
            "Uncaught exception in thread '${thread.name}'"
        }
        defaultHandler?.uncaughtException(thread, ex)
    }
}
