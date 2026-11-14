package com.example.medication.core.network

/** El backend responde { message?, data } */
data class DataResponse<T>(val message: String?, val data: T)
