package de.ultimatepdfscanner.core

/** fork: the same spread photographed twice reads almost the same words. */
object Duplicate {
    const val THRESHOLD = 0.7 // share of common words above which two shots are the same spread
    const val MIN_WORDS = 40 // with less text (pictures, chapter ends) nothing is dropped

    private fun vocabulary(words: List<String>): Set<String> =
        words.map { w -> w.lowercase().filter(Char::isLetter) }.filter { it.length >= 4 }.toSet()

    /** Common words as a share of all words of both (Jaccard); 0 if one has too little text to judge. */
    fun similarity(a: List<String>, b: List<String>): Double {
        val x = vocabulary(a)
        val y = vocabulary(b)
        if (x.size < MIN_WORDS || y.size < MIN_WORDS) return 0.0
        val common = x.count { it in y }
        return common.toDouble() / (x.size + y.size - common)
    }
}
