package com.smile.beggary.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smile.beggary.model.FamilyMember

/**
 * 🏛️ Room Data Translators
 * Flawlessly flattens complex data structures into secure SQLite text fields.
 */
class SurveyConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromSet(set: Set<String>?): String? = gson.toJson(set)

    @TypeConverter
    fun toSet(data: String?): Set<String>? {
        val type = object : TypeToken<Set<String>>() {}.type
        return gson.fromJson(data, type) ?: emptySet()
    }

    @TypeConverter
    fun fromFamilyList(list: List<FamilyMember>?): String? = gson.toJson(list)

    @TypeConverter
    fun toFamilyList(data: String?): List<FamilyMember>? {
        val type = object : TypeToken<List<FamilyMember>>() {}.type
        return gson.fromJson(data, type) ?: emptyList()
    }
}
