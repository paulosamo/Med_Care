package com.paulosa.medcare.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.repository.DoctorRepository

class AssetDoctorRepository(
    private val context: Context,
    private val gson: Gson = Gson()
) : DoctorRepository {
    override suspend fun getDoctors(): List<Doctor> {
        val json = context.assets.open("doctors.json").bufferedReader().use { it.readText() }
        return parseDoctors(json, gson)
    }
}

fun parseDoctors(json: String, gson: Gson = Gson()): List<Doctor> {
    val type = object : TypeToken<List<Doctor>>() {}.type
    return gson.fromJson(json, type) ?: emptyList()
}
