package com.sowit.plotmapper

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.PolygonOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sowit.plotmapper.databinding.ActivityAddPlotBinding
import com.sowit.plotmapper.db.PlotEntity
import com.sowit.plotmapper.db.PlotViewModel

class AddPlot : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var gMap: GoogleMap
    private lateinit var binding : ActivityAddPlotBinding

    private val userViewModel: PlotViewModel by viewModels()
    private val polygonPoints = mutableListOf<LatLng>()
    private val polygonMarkers = mutableListOf<Marker>()
    private var currentPolygon: Polygon? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddPlotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setSupportActionBar(binding.toolbar)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnClear.visibility = View.GONE
        binding.btnClear.setOnClickListener {
            clearMap()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        gMap = googleMap
        val initialLocation = LatLng(31.6295, -7.9811)
        gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialLocation, 12f))
        gMap.setOnMapClickListener { latLng ->
            addPointToPolygon(latLng)
        }
    }

    private fun addPointToPolygon(latLng: LatLng) {
        val marker = gMap.addMarker(MarkerOptions().position(latLng))
        if (marker != null) {
            polygonMarkers.add(marker)
        }
        polygonPoints.add(latLng)
        drawPolygon()
        binding.btnClear.visibility = View.VISIBLE
    }

    private fun drawPolygon() {
        if (polygonPoints.size < 3) {
            currentPolygon?.remove()
            currentPolygon = null
            return
        }
        currentPolygon?.remove()
        val polygonOptions = PolygonOptions()
            .addAll(polygonPoints)
            .strokeColor(Color.RED)
            .strokeWidth(5f)
            .fillColor(Color.argb(100, 255, 0, 0))
        currentPolygon = gMap.addPolygon(polygonOptions)
    }

    private fun clearMap() {
        for (marker in polygonMarkers) {
            marker.remove()
        }
        polygonMarkers.clear()
        currentPolygon?.remove()
        currentPolygon = null
        polygonPoints.clear()
        binding.btnClear.visibility = View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.save -> {
                if (polygonPoints.size < 3) {
                    Toast.makeText(this, "You must add more than two points.", Toast.LENGTH_SHORT).show()
                } else {
                    val editText = EditText(this).apply {
                        hint = "Title"
                        setPadding(32, 24, 32, 24)

                        background = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            cornerRadius = 12f
                            setColor(Color.parseColor("#ffffff"))
                            setStroke(2, Color.parseColor("#000000"))
                        }
                    }

                    val container = FrameLayout(this).apply {
                        val params = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(32, 16, 32, 16) }
                        addView(editText, params)
                    }


                    val dialog = MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                        .setTitle("Insert your title")
                        .setView(container)
                        .setPositiveButton("Save", null)
                        .setNegativeButton("Cancel") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .show()

                    dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                        val title = editText.text.toString()
                        if (title.isNotBlank()) {
                            userViewModel.insert(PlotEntity(title = title, points = polygonPoints))
                            dialog.dismiss()
                            onBackPressedDispatcher.onBackPressed()
                        } else {
                            Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}