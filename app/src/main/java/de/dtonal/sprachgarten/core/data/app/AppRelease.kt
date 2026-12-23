package de.dtonal.sprachgarten.core.data.app

data class AppRelease(
    val version: AppVersion,
    val date: String,
    val changes: List<String>,
)

private val releaseHeading = Regex("""## (\d+\.\d+) \(Build (\d+)\) – (\d{2}\.\d{2}\.\d{4})""")
private val taskId = Regex("""SG-\d+(?:\.\d+)*""")

/** Only dated release sections from doc-10 A3 are visible. */
internal fun parseReleases(lines: Sequence<String>): List<AppRelease> {
    val releases = mutableListOf<AppRelease>()
    var changes: MutableList<String>? = null
    for (line in lines) {
        if (line.startsWith("## ")) {
            changes = null
            val (name, code, date) = releaseHeading.matchEntire(line)?.destructured ?: continue
            changes = mutableListOf()
            releases.add(AppRelease(AppVersion(name, code.toLongOrNull() ?: continue), date, changes))
        } else if (line.startsWith("- ") && changes != null) {
            val text =
                line
                    .drop(2)
                    .replace(taskId, "")
                    .replace(Regex("""(?:, )+\)"""), ")")
                    .replace(" ()", "")
                    .trim()
            if (text.isNotBlank()) changes.add(text)
        }
    }
    return releases.filter { it.changes.isNotEmpty() }.sortedByDescending { it.version.code }
}
