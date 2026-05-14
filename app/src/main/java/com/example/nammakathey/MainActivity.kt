package com.example.nammakathey

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nammakathey.adapter.DistrictAdapter
import com.example.nammakathey.adapter.HeroAdapter
import com.example.nammakathey.databinding.ActivityMainBinding
import com.example.nammakathey.model.District
import com.example.nammakathey.utils.JsonHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        
        setupDistrictsList()
        setupHeroesList()
        setupActionButtons()
        
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupDistrictsList() {
        try {
            val heroes = JsonHelper.loadHeroes(this)
            
            // Extract unique districts with their URLs
            val districts = heroes.groupBy { it.district }
                .map { (name, heroList) -> 
                    District(name, heroList.firstOrNull { it.districtUrl != null }?.districtUrl)
                }

            if (districts.isNotEmpty()) {
                val adapter = DistrictAdapter(districts) { district ->
                    val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    val clickedDistricts = sharedPref.getStringSet("clicked_districts", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
                    clickedDistricts.add(district.name)
                    sharedPref.edit().putStringSet("clicked_districts", clickedDistricts).apply()
                    
                    if (clickedDistricts.size == districts.size) {
                        sharedPref.edit().putBoolean("badge_districts_all", true).apply()
                    }

                    if (district.url != null) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(district.url))
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "URL not available for ${district.name}", Toast.LENGTH_SHORT).show()
                    }
                }
                binding.rvDistricts.layoutManager = 
                    LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
                binding.rvDistricts.adapter = adapter
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error loading districts", e)
        }
    }

    private fun setupHeroesList() {
        try {
            val heroes = JsonHelper.loadHeroes(this)
            
            val adapter = HeroAdapter(heroes) { hero ->
                val intent = Intent(this, StoryActivity::class.java)
                intent.putExtra("HERO_NAME", hero.heroName)
                startActivity(intent)
            }
            
            binding.rvHeroes.layoutManager = LinearLayoutManager(this)
            binding.rvHeroes.adapter = adapter
            
        } catch (e: Exception) {
            Log.e("MainActivity", "Error loading heroes", e)
        }
    }

    private fun setupActionButtons() {
        binding.btnStories.setOnClickListener {
            Toast.makeText(this, "Opening Stories...", Toast.LENGTH_SHORT).show()
        }
        binding.btnQuiz.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            startActivity(intent)
        }
        binding.btnMap.setOnClickListener {
            val query = "Famous Statues of Freedom Fighters in Karnataka"
            val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }
    }
}