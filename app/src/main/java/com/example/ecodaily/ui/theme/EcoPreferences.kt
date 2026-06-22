package com.example.ecodaily.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(name = "ecodaily_prefs")

object PrefKeys {
    val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    val USERNAME = stringPreferencesKey("username")
    val TOTAL_POINTS = intPreferencesKey("total_points")
    val COMPLETED_RETOS = stringSetPreferencesKey("completed_retos")
    val TOTAL_WATER = intPreferencesKey("total_water")
    val TOTAL_CO2 = intPreferencesKey("total_co2")
    val TOTAL_WASTE = intPreferencesKey("total_waste")
}