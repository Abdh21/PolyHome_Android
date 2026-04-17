package com.example.polyhome

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.vacationStore by preferencesDataStore(name = "vacation")

class VacationStorage(private val context: Context) {

    private val departureDateKey = stringPreferencesKey("departure_date")
    private val returnDateKey = stringPreferencesKey("return_date")

    suspend fun saveDates(departureDate: String, returnDate: String) {
        context.vacationStore.edit { preferences ->
            preferences[departureDateKey] = departureDate
            preferences[returnDateKey] = returnDate
        }
    }

    suspend fun getDates(): Pair<String, String> {
        val preferences = context.vacationStore.data.first()
        val departure = preferences[departureDateKey] ?: ""
        val returnDate = preferences[returnDateKey] ?: ""
        return Pair(departure, returnDate)
    }
}