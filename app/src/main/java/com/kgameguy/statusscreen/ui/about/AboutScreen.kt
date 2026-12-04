package com.kgameguy.statusscreen.ui.about

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.BuildConfig
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.ui.common.SectionCard

private const val SOURCE_URL = "https://github.com/kmagameguy/status-screen-android"
private const val GPL_URL = "https://www.gnu.org/licenses/gpl-3.0.html"
private const val APACHE_URL = "https://www.apache.org/licenses/LICENSE-2.0"

private class Library(val name: String, val url: String, @StringRes val licenseRes: Int)

private val libraries = listOf(
    Library("Jetpack Compose and Material 3", "https://developer.android.com/jetpack/compose", R.string.about_license_apache),
    Library("AndroidX (Activity, Lifecycle, Navigation 3, Room, WorkManager)", "https://developer.android.com/jetpack/androidx", R.string.about_license_apache),
    Library("OkHttp", "https://github.com/lysine-dev/okhttp/", R.string.about_license_apache),
    Library("Kotlin and kotlinx.coroutines", "https://kotlinlang.org/", R.string.about_license_apache),
    Library("kotlinx.serialization", "https://github.com/Kotlin/kotlinx.serialization", R.string.about_license_apache),
    Library("SQLite", "https://sqlite.org/copyright.html", R.string.about_license_public_domain),
    Library("Jersey 25", "https://fonts.google.com/specimen/Jersey+25/license", R.string.about_license_sil_open_font),
    Library("Nunito", "https://fonts.google.com/specimen/Nunito/license", R.string.about_license_sil_open_font)
)

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            }

            SectionCard(stringResource(R.string.about_title)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(stringResource(R.string.about_tagline))
                Text(
                    stringResource(R.string.about_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard(stringResource(R.string.about_license_title)) {
                Text(stringResource(R.string.about_copyright))
                Text(stringResource(R.string.about_license_notice))
                Text(
                    stringResource(R.string.about_no_warranty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { uriHandler.openSafely(SOURCE_URL) }) {
                        Text(stringResource(R.string.about_source_code))
                    }
                    TextButton(onClick = { uriHandler.openSafely(GPL_URL) }) {
                        Text(stringResource(R.string.about_view_license))
                    }
                }
            }

            SectionCard(stringResource(R.string.about_third_party_title)) {
                Text(
                    stringResource(R.string.about_third_party_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                for (library in libraries) {
                    TextButton(onClick = { uriHandler.openSafely(library.url) }) {
                        Column {
                            Text(library.name)
                            Text(
                                stringResource(library.licenseRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                TextButton(onClick = { uriHandler.openSafely(APACHE_URL) }) {
                    Text(stringResource(R.string.about_view_apache))
                }
            }
        }
    }
}

private fun UriHandler.openSafely(url: String) {
    try {
        openUri(url)
    } catch (error: IllegalArgumentException) {
        // no-op
    }
}
