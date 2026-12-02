package com.riostudio.app.knowledge.imports

import androidx.room.TypeConverter
import com.google.gson.Gson

/** Converts between Classification and its String storage form. */
object RegistryConverters {
    private val gson = Gson()

    @TypeConverter
    fun classificationToString(c: com.riostudio.app.knowledge.imports.Classification): String =
        gson.toJson(c)

    @TypeConverter
    fun stringToClassification(json: String?): com.riostudio.app.knowledge.imports.Classification =
        if (json.isNullOrBlank()) Classification.UnknownMixed else
            gson.fromJson(json, com.riostudio.app.knowledge.imports.Classification::class.java)
}
