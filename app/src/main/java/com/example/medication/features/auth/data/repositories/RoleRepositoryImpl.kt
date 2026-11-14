package com.example.medication.features.auth.data.repositories

import com.example.medication.features.auth.data.datasources.local.RoleLocalDataSource
import com.example.medication.features.auth.domain.entities.UserRole
import com.example.medication.features.auth.domain.repositories.RoleRepository
import javax.inject.Inject

class RoleRepositoryImpl @Inject constructor(
    private val local: RoleLocalDataSource
) : RoleRepository {
    override fun saveSelectedRole(role: UserRole) = local.saveRole(role)
    override fun getSelectedRole(): UserRole? = local.getRole()
}
