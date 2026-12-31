package de.ultimatepdfscanner.core

/**
 * Lets the automatic shot wait until the preview is about as sharp as it has recently been.
 * The measure depends on the page, so only the share of the recent peak counts.
 */
class SharpGate(
    private val windowMs: Long = 3000,
    private val share: Double = 0.85,
    private val patienceMs: Long = 2000,
    private val motionReset: Double = 9.0,
) {
    private val recent = ArrayDeque<Pair<Long, Double>>()
    private var waitingSince = -1L

    fun add(sharpness: Double, motion: Double, now: Long) {
        if (motion >= motionReset) recent.clear() // page turn: the old page says nothing about the new one
        recent.addLast(now to sharpness)
        while (now - recent.first().first > windowMs) recent.removeFirst()
    }

    /** Is the last frame about as sharp as the best recent one? */
    fun isSharp(): Boolean = recent.isEmpty() || recent.last().second >= share * recent.maxOf { it.second }

    /** May the shot go now? After [patienceMs] of waiting it goes anyway. */
    fun allow(now: Long): Boolean {
        if (isSharp()) { waitingSince = -1L; return true }
        if (waitingSince < 0) waitingSince = now
        return now - waitingSince >= patienceMs
    }

    /** Call when no shot is wanted: the patience starts anew next time. */
    fun release() { waitingSince = -1L }
}
