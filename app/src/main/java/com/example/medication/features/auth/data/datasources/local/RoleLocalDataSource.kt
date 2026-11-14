package com.example.medication.features.auth.data.datasources.local

import android.content.Context
import com.example.medication.features.auth.domain.entities.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoleLocalDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("medication_role", Context.MODE_PRIVATE)

    fun saveRole(role: UserRole) {
        prefs.edit().putString(KEY_ROLE, role.name).apply()
    }

    fun getRole(): UserRole? =
        prefs.getString(KEY_ROLE, null)?.let { name ->
            UserRole.entries.firstOrNull { it.name == name }
        }

    private companion object {
        const val KEY_ROLE = "selected_role"
    }
}
