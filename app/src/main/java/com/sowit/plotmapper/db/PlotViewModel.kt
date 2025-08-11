package com.sowit.plotmapper.db

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class PlotViewModel(application: Application) : AndroidViewModel(application) {

    private val plotDao: PlotDao = AppDatabase.getDatabase(application).plotDao()

    val allPlots: LiveData<List<PlotEntity>> = plotDao.getAllPlot().asLiveData()

    fun insert(plotEntity: PlotEntity) = viewModelScope.launch {
        plotDao.insertPlot(plotEntity)
    }

    fun delete(plotEntity: PlotEntity) = viewModelScope.launch {
        plotDao.deletePlot(plotEntity)
    }
}