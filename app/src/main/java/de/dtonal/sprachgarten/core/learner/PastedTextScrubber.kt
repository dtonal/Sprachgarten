package de.dtonal.sprachgarten.core.learner

/**
 * Pasted or shared text after the replacement before sending (doc-15 T6.2).
 *
 * @property emails e-mail addresses replaced by [ReadingPlaceholders.EMAIL]
 * @property phones phone numbers replaced by [ReadingPlaceholders.PHONE]
 */
data class ScrubbedText(
    val text: String,
    val emails: Int,
    val phones: Int,
) {
    /** All replacements, for the text field and the request log (T9.1). */
    val replacements: Int get() = emails + phones
}

/**
 * Replaces e-mail addresses and phone numbers in pasted or shared text by placeholders, before
 * Person A sends it (doc-15 T6.2). A pattern only: names are not recognized, and a number that looks
 * like a phone number is replaced too. Runs on every change of the field, so a placeholder already
 * there stays as it is.
 */
object PastedTextScrubber {
    /**
     * Fewest digits of a phone number, with area code. Longer digit runs are replaced too: two
     * numbers in a row run together, and long runs like card or account numbers are private as well.
     */
    const val MIN_PHONE_DIGITS = 9

    private val email = Regex("""[\p{L}\p{N}._%+\-]+@[\p{L}\p{N}\-]+(?:\.[\p{L}\p{N}\-]+)*\.\p{L}{2,}""")

    /**
     * Digit groups with at most one space, hyphen or slash between them, optionally a leading `+`
     * and area codes in parentheses. Dots and commas end a number, so dates, prices and times stay.
     */
    private val phone =
        Regex("""(?<![\p{L}\p{N}])(?:\+\s?)?(?:\(\d{1,5}\)\s?)?\d(?:[ \-/]?(?:\(\d{1,5}\)|\d))+(?![\p{L}\p{N}])""")

    fun scrub(text: String): ScrubbedText {
        var emails = 0
        val withoutEmails =
            email.replace(text) {
                emails++
                ReadingPlaceholders.EMAIL
            }
        var phones = 0
        val withoutPhones =
            phone.replace(withoutEmails) { match ->
                val digits = match.value.count(Char::isDigit)
                if (digits >= MIN_PHONE_DIGITS) {
                    phones++
                    ReadingPlaceholders.PHONE
                } else {
                    match.value
                }
            }
        return ScrubbedText(withoutPhones, emails, phones)
    }
}
