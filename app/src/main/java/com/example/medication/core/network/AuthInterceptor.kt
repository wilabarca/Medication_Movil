package com.example.medication.core.network

import com.example.medication.features.auth.data.datasources.local.SessionLocalDataSource
import com.example.medication.features.patients.data.datasources.PatientLinkLocalDataSource
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Agrega el token correcto a cada petición:
 *  - rutas /api/device (todas) -> device_token (teléfono del paciente)
 *  - el resto       -> JWT del cuidador
 * Las rutas públicas (login, register, link) van sin token.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val session: SessionLocalDataSource,
    private val patientLink: PatientLinkLocalDataSource
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        val isPublic = path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register") ||
                path.endsWith("/api/patients/link")

        val token = when {
            isPublic -> null
            path.startsWith("/api/device") -> patientLink.getDeviceToken()
            else -> session.getCaregiverToken()
        }

        val newRequest = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}