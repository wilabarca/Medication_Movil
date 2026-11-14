package com.example.medication.core.network

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Error de la API con el mensaje en español que devuelve el backend. */
class ApiException(message: String, val code: Int? = null) : Exception(message)

/** Ejecuta una llamada Retrofit y la convierte en Result con mensajes legibles. */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(ApiException(e.backendMessage(), e.code()))
    } catch (e: IOException) {
        Result.failure(ApiException("No se pudo conectar con el servidor. Revisa tu conexión."))
    } catch (e: Exception) {
        Result.failure(ApiException("Ocurrió un error inesperado"))
    }

// El backend siempre responde { "message": "..." } en los errores
private fun HttpException.backendMessage(): String =
    try {
        val body = response()?.errorBody()?.string()
        JsonParser.parseString(body).asJsonObject.get("message").asString
    } catch (e: Exception) {
        "Error del servidor (${code()})"
    }
