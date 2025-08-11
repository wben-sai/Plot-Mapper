package com.sowit.plotmapper.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlotDao {

    // --- CREATE ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlot(plotEntity: PlotEntity)

    // --- READ ---
    @Query("SELECT * FROM plot")
    fun getAllPlot(): Flow<List<PlotEntity>>

    // --- DELETE ---
    @Delete
    suspend fun deletePlot(plotEntity: PlotEntity)
}