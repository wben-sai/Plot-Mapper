package com.sowit.plotmapper.db

import androidx.room.TypeConverter
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromLatLngList(points: List<LatLng>?): String? {
        return if (points == null) null else gson.toJson(points)
    }

    @TypeConverter
    fun toLatLngList(pointsString: String?): List<LatLng>? {
        if (pointsString == null) return null
        val listType = object : TypeToken<List<LatLng>>() {}.type
        return gson.fromJson(pointsString, listType)
    }
}