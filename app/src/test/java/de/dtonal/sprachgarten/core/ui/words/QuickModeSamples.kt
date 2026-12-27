package de.dtonal.sprachgarten.core.ui.words

/**
 * A fixed set of typical Spanish words for the quick mode (SG-105): clear ones, ones with
 * really different readings and incomplete answers. [v1] is an answer as prompt version 1 asks for
 * it (up to four meanings, the most common first), [v2] the same answer as version 2 asks for it
 * (readings with translations that mean the same).
 */
internal object QuickModeSamples {
    class Sample(
        val lemma: String,
        val v1: String,
        val v2: String,
    ) {
        /** Whether the word is a noun, so gender and article belong to its required fields. */
        val noun: Boolean get() = "\"noun\"" in v1
    }

    private fun v1(
        pos: String,
        gender: String?,
        article: String?,
        vararg meanings: String,
    ): String {
        val g = gender?.let { "\"$it\"" } ?: "null"
        val a = article?.let { "\"$it\"" } ?: "null"
        val m = meanings.joinToString(",") { "\"$it\"" }
        return """{"formatVersion":1,"partOfSpeech":"$pos","gender":$g,"article":$a,""" +
            """"meanings":[$m],"forms":[],"examples":[]}"""
    }

    /** Readings as `meaning|synonym|synonym`. */
    private fun v2(
        pos: String,
        gender: String?,
        article: String?,
        vararg senses: String,
    ): String {
        val g = gender?.let { "\"$it\"" } ?: "null"
        val a = article?.let { "\"$it\"" } ?: "null"
        val json =
            senses.joinToString(",") { sense ->
                val words = sense.split('|')
                val synonyms = words.drop(1).joinToString(",") { "\"$it\"" }
                """{"meaning":"${words.first()}","synonyms":[$synonyms],"examples":[]}"""
            }
        return """{"formatVersion":2,"partOfSpeech":"$pos","gender":$g,"article":$a,""" +
            """"senses":[$json],"forms":[]}"""
    }

    val all =
        listOf(
            // Clear, one German word.
            Sample(
                "tetera",
                v1("noun", "feminine", "la", "die Teekanne"),
                v2("noun", "feminine", "la", "die Teekanne"),
            ),
            Sample(
                "perro",
                v1("noun", "masculine", "el", "der Hund"),
                v2("noun", "masculine", "el", "der Hund"),
            ),
            // Clear, with translations that mean the same.
            Sample(
                "mesa",
                v1("noun", "feminine", "la", "der Tisch", "die Tafel"),
                v2("noun", "feminine", "la", "der Tisch|die Tafel"),
            ),
            Sample(
                "casa",
                v1("noun", "feminine", "la", "das Haus", "das Zuhause", "das Heim"),
                v2("noun", "feminine", "la", "das Haus|das Zuhause|das Heim"),
            ),
            Sample(
                "hablar",
                v1("verb", null, null, "sprechen", "reden"),
                v2("verb", null, null, "sprechen|reden"),
            ),
            Sample(
                "rápido",
                v1("adjective", null, null, "schnell", "rasch", "zügig"),
                v2("adjective", null, null, "schnell|rasch|zügig"),
            ),
            Sample(
                "gracias",
                v1("phrase", null, null, "danke", "vielen Dank"),
                v2("phrase", null, null, "danke|vielen Dank"),
            ),
            // Really different readings.
            Sample(
                "banco",
                v1("noun", "masculine", "el", "die Bank", "die Sitzbank", "das Geldinstitut"),
                v2("noun", "masculine", "el", "die Bank|das Geldinstitut", "die Sitzbank"),
            ),
            Sample(
                "tiempo",
                v1("noun", "masculine", "el", "die Zeit", "das Wetter"),
                v2("noun", "masculine", "el", "die Zeit", "das Wetter"),
            ),
            Sample(
                "llevar",
                v1("verb", null, null, "tragen", "mitnehmen", "bringen"),
                v2("verb", null, null, "tragen", "mitnehmen|bringen"),
            ),
            // Incomplete: noun meaning without German article, noun without gender.
            Sample(
                "agua",
                v1("noun", "feminine", "el", "Wasser"),
                v2("noun", "feminine", "el", "Wasser"),
            ),
            Sample(
                "mano",
                v1("noun", null, "la", "die Hand"),
                v2("noun", null, "la", "die Hand"),
            ),
        )
}
