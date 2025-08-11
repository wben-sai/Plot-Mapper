package com.sowit.plotmapper.db

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.android.gms.maps.model.LatLng
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "plot")
data class PlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val points: List<LatLng>
): Parcelable