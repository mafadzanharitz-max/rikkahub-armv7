package me.rerere.rikkahub.ui.components.ai

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import me.rerere.rikkahub.R
import java.util.Locale

// Translation targets supported by the app.
val TranslationLanguages: List<Locale> = listOf(
    Locale.ENGLISH,
    Locale.forLanguageTag("id"),
)

// Keep language labels explicit so the flags remain visible on every Android version.
@Composable
fun translationLanguageName(locale: Locale): String = when (locale.language) {
    "en" -> stringResource(R.string.language_english)
    "id", "in" -> stringResource(R.string.language_indonesian)
    else -> locale.getDisplayLanguage(Locale.ENGLISH)
}
