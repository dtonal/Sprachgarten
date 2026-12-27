package de.dtonal.sprachgarten.core.model

/** Appearance of the app chosen by the learner (SG-104): follow the device, or always light or dark. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    /** Whether the app shows the dark variant, given whether the device is set to dark. */
    fun isDark(systemDark: Boolean): Boolean =
        when (this) {
            SYSTEM -> systemDark
            LIGHT -> false
            DARK -> true
        }

    companion object {
        /** Without a choice the app follows the device, as before SG-104. */
        val DEFAULT = SYSTEM

        /** The stored name, or [DEFAULT] if nothing or an unknown value is stored. */
        fun fromStored(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
