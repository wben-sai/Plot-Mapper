package com.sowit.plotmapper

import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.PolygonOptions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sowit.plotmapper.databinding.ActivityShowPlotBinding

class ShowPlot : AppCompatActivity() , OnMapReadyCallback {
    private lateinit var binding : ActivityShowPlotBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityShowPlotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

    }

    override fun onMapReady(googleMap: GoogleMap) {
        val gson = Gson()
        val pointsJson = intent.getStringExtra("points")
        val points: List<LatLng> = gson.fromJson(pointsJson, object : TypeToken<List<LatLng>>() {}.type)
        val polygonOptions = PolygonOptions()
            .strokeColor(Color.BLUE)
            .fillColor(Color.argb(50, 0, 0, 255))
            .strokeWidth(5f)
        val builder = LatLngBounds.Builder()
        for (point in points) {
            polygonOptions.add(point)
            builder.include(point)
        }
        googleMap.addPolygon(polygonOptions)
        val bounds = builder.build()
        val padding = 100
        googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }
}