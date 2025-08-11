package com.sowit.plotmapper

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.sowit.plotmapper.databinding.ActivityDashboardBinding
import com.sowit.plotmapper.db.PlotViewModel

class Dashboard : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var adapter: ItemAdapter
    private val userViewModel: PlotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        userViewModel.allPlots.observe(this) { list ->
            if (list.isEmpty()) {
                binding.recyclerView.visibility = View.GONE
                binding.empty.visibility = View.VISIBLE
            } else {
                binding.recyclerView.visibility = View.VISIBLE
                binding.empty.visibility = View.GONE
                adapter = ItemAdapter(list,
                    onItemDelete = { item -> userViewModel.delete(item) },
                    onSelect = { item ->
                        val gson = Gson()
                        val pointsJson = gson.toJson(item.points)
                        val intent = Intent(this, ShowPlot::class.java)
                        intent.putExtra("points", pointsJson)
                        startActivity(intent)
                    }
                )
                binding.recyclerView.adapter = adapter
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu2, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.add -> {
                startActivity(Intent(this@Dashboard, AddPlot::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}