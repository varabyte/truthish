package com.varabyte.truthish.util.stacktrace

/**
 * How one platform writes the lines of a stack trace.
 *
 * @param frame Matches the whole line of a frame, capturing the text that identifies it (e.g. its function, file and
 *   line).
 * @param glueFrame Matches the captured text of frames the compiler or runtime adds between a call and the function
 *   it invokes, e.g. bridges, if any.
 */
internal class StackTraceFormat(val frame: Regex, val glueFrame: Regex? = null)

/** The current platform's stack trace format, or `null` if its frames don't name a file and line worth showing. */
internal expect val stackTraceFormat: StackTraceFormat?

/**
 * The frames of a stack trace, innermost first, kept as the text that identifies each one, so they can be searched.
 */
internal class StackTrace private constructor(private val frames: List<String>) {
    companion object {
        /** Parses the lines of a stack trace, or returns `null` if this platform's stack traces can't be read. */
        fun parse(lines: List<String>): StackTrace? {
            val format = stackTraceFormat ?: return null
            return StackTrace(lines.mapNotNull { line ->
                format.frame.matchEntire(line)?.groupValues?.get(1)
                    ?.takeUnless { frame -> format.glueFrame?.containsMatchIn(frame) == true }
            })
        }
    }

    /**
     * Returns the frame invoked by the frame starting with [call], e.g. the lambda passed to that call, or `null` if no
     * frame starts with [call].
     *
     * [call] is matched against the start of each frame's text, so it should name the function and end where its
     * arguments or location begin, e.g. `"com.example.MainKt.run("` on the JVM. If several frames match, the
     * innermost one is used.
     */
    fun findFrameCalledBy(call: String): String? {
        val callIndex = frames.indexOfFirst { it.startsWith(call) }
        if (callIndex <= 0) return null
        return frames[callIndex - 1]
    }
}
