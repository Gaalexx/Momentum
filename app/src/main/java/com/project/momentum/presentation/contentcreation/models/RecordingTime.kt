package com.project.momentum.presentation.contentcreation.models

data class RecordingTime(
    private val startedAtMs: Long?,
    private val recordedMs: Long = 0L
) {
    companion object {
        const val LIMIT_MS = 60_000L
    }

    val paused get() = startedAtMs == null

    fun elapsed(nowMs: Long): Long {
        val activeMs = startedAtMs?.let { (nowMs - it).coerceAtLeast(0L) } ?: 0L
        return (recordedMs + activeMs).coerceAtMost(LIMIT_MS)
    }

    fun pause(nowMs: Long) = RecordingTime(null, elapsed(nowMs))

    fun resume(nowMs: Long) = if (paused) RecordingTime(nowMs, recordedMs) else this
}
