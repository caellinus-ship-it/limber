package dev.limber.core.copy

/**
 * Anatomy terms that must never reach the screen (spec §2: no jargon anywhere
 * a person can see it). Latin names may exist only as internal IDs; every
 * label is everyday English. Tests run this over every catalog name and any
 * authored copy.
 */
object Jargon {
    val terms: List<String> = listOf(
        "soleus", "gastrocnemius", "deltoid", "trapezius", "latissimus", "pectoralis", "rectus", "oblique",
        "gluteus", "sartori", "gracilis", "adductor", "vastus", "femoris", "tibialis", "fibularis", "brachii",
        "brachialis", "brachioradialis", "sternocleidomastoid", "platysma", "infraspinatus", "semitendinosus",
        "semimembranosus", "tensor", "fasciae", "pronator", "flexor", "extensor", "palmaris", "anconeus",
        "pectineus", "iliotibial", "erector", "psoas", "iliacus", "sternohyoid",
    )

    /**
     * Everyday phrases that contain a term but are plain English to the people
     * using the app ("hip flexor" is gym vocabulary, "flexor" alone is not).
     */
    val allowedPhrases: List<String> = listOf("hip flexor")

    /** The terms found in [text], case-insensitive substring match, in list order. */
    fun find(text: String): List<String> {
        val lower = allowedPhrases.fold(text.lowercase()) { acc, phrase -> acc.replace(phrase, " ") }
        return terms.filter { it in lower }
    }
}
