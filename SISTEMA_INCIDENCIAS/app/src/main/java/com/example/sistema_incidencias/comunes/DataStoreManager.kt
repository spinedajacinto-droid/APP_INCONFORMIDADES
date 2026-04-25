package com.example.sistema_incidencias.comunes

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class DataStoreManager(private val context: Context) {
    companion object {
        val EMPLEADO_ID_KEY = intPreferencesKey("empleado_id")
    }

    val empleadoId: Flow<Int?> = context.dataStore.data.map { preferences ->
        preferences[EMPLEADO_ID_KEY]
    }

    suspend fun saveEmpleadoId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[EMPLEADO_ID_KEY] = id
        }
    }

    suspend fun clearEmpleadoId() {
        context.dataStore.edit { preferences ->
            preferences.remove(EMPLEADO_ID_KEY)
        }
    }
}
