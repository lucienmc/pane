package dev.pane

/** "Click again to confirm": something asked for once is done only if asked for again within a few seconds. */
class Confirm {
    private var asked: Any? = null
    private var askedAt = 0L

    /** True on the second ask for the same thing in time; the first only remembers it. */
    fun ask(what: Any): Boolean {
        if (asking(what)) {
            asked = null
            return true
        }
        asked = what
        askedAt = System.currentTimeMillis()
        return false
    }

    /** Whether that was asked for once and is waiting for the second. */
    fun asking(what: Any?): Boolean = waiting() && asked == what

    /** Whether anything was asked for once and is waiting for the second. */
    fun waiting(): Boolean = asked != null && System.currentTimeMillis() - askedAt < WINDOW_MS

    /** Forgets an ask that ran out: true when one just did, to redraw what showed it. */
    fun expired(): Boolean {
        if (asked == null || System.currentTimeMillis() - askedAt < WINDOW_MS) return false
        asked = null
        return true
    }

    private companion object {
        const val WINDOW_MS = 3_000L
    }
}
