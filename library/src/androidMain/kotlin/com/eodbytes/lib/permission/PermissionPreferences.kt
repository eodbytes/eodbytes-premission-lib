package com.eodbytes.lib.permission

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("permissions")

internal class PermissionPreferences(private val context: Context) {

    private fun key(type: PermissionType) = booleanPreferencesKey("denied_${type.name}")

    suspend fun setDeniedAlways(type: PermissionType, denied: Boolean) {
        context.dataStore.edit { it[key(type)] = denied }
    }

    suspend fun isDeniedAlways(type: PermissionType): Boolean {
        return context.dataStore.data.map { it[key(type)] ?: false }.first()
    }
}
