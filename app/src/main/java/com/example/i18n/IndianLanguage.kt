package com.example.i18n

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bharatyatra_prefs"
)

enum class IndianLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val scriptHint: String
) {
    ENGLISH("en", "English", "English", "Latin"),
    HINDI("hi", "हिन्दी", "Hindi", "Devanagari"),
    BENGALI("bn", "বাংলা", "Bengali", "Bengali"),
    ODIA("or", "ଓଡ଼ିଆ", "Odia", "Odia"),
    TAMIL("ta", "தமிழ்", "Tamil", "Tamil"),
    TELUGU("te", "తెలుగు", "Telugu", "Telugu"),
    MARATHI("mr", "मराठी", "Marathi", "Devanagari"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "Gujarati"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "Kannada"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "Malayalam"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "Gurmukhi");

    companion object {
        fun fromCode(code: String?): IndianLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

class LanguagePreferences(private val context: Context) {
    private val keyLanguageCode = stringPreferencesKey("selected_language_code")

    val selectedLanguage: Flow<IndianLanguage> = context.languageDataStore.data.map { prefs ->
        IndianLanguage.fromCode(prefs[keyLanguageCode])
    }

    suspend fun setLanguage(language: IndianLanguage) {
        context.languageDataStore.edit { prefs ->
            prefs[keyLanguageCode] = language.code
        }
    }
}
