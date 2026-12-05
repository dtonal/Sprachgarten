package de.dtonal.sprachgarten.core.data.licenses

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// The parser of AboutLibraries needs Android classes and returns nothing without them.
@RunWith(RobolectricTestRunner::class)
internal class LibraryLicensesTest {
    @Test
    fun `libraries of the plugin output come sorted by name with their licenses`() {
        val libraries = parseLibraries(PLUGIN_OUTPUT)

        assertEquals(
            listOf(
                ThirdPartyLibrary(
                    id = "androidx.activity:activity",
                    name = "Activity",
                    version = "1.13.0",
                    website = "https://developer.android.com/jetpack/androidx/releases/activity",
                    licenses =
                        listOf(
                            LibraryLicense(
                                name = "Apache License 2.0",
                                url = "https://spdx.org/licenses/Apache-2.0.html",
                                text = "Apache License\nVersion 2.0",
                            ),
                        ),
                ),
                ThirdPartyLibrary(
                    id = "example:no-license",
                    name = "no license",
                ),
                ThirdPartyLibrary(
                    id = "open-spaced-repetition:py-fsrs",
                    name = "py-fsrs",
                    version = "6.3.4",
                    website = "https://github.com/open-spaced-repetition/py-fsrs",
                    licenses = listOf(LibraryLicense(name = "MIT License", text = "MIT License\n\nCopyright (c) 2022")),
                ),
            ),
            libraries,
        )
    }

    private companion object {
        // Shape of res/raw/aboutlibraries.json as the AboutLibraries plugin writes it.
        val PLUGIN_OUTPUT =
            """
            {
              "libraries": [
                {
                  "uniqueId": "open-spaced-repetition:py-fsrs",
                  "artifactVersion": "6.3.4",
                  "name": "py-fsrs",
                  "website": "https://github.com/open-spaced-repetition/py-fsrs",
                  "developers": [],
                  "licenses": ["py-fsrs-mit"],
                  "funding": []
                },
                {
                  "uniqueId": "androidx.activity:activity",
                  "artifactVersion": "1.13.0",
                  "name": "Activity",
                  "website": "https://developer.android.com/jetpack/androidx/releases/activity",
                  "developers": [],
                  "licenses": ["Apache-2.0"],
                  "funding": []
                },
                {
                  "uniqueId": "example:no-license",
                  "artifactVersion": "",
                  "name": "no license",
                  "developers": [],
                  "licenses": [],
                  "funding": []
                }
              ],
              "licenses": {
                "Apache-2.0": {
                  "name": "Apache License 2.0",
                  "url": "https://spdx.org/licenses/Apache-2.0.html",
                  "spdxId": "Apache-2.0",
                  "content": "Apache License\nVersion 2.0",
                  "hash": "Apache-2.0"
                },
                "py-fsrs-mit": {
                  "name": "MIT License",
                  "url": "",
                  "content": "MIT License\n\nCopyright (c) 2022",
                  "hash": "py-fsrs-mit"
                }
              }
            }
            """.trimIndent()
    }
}
