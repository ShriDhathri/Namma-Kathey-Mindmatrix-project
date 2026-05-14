package com.example.nammakathey

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.nammakathey.adapter.BadgeAdapter
import com.example.nammakathey.databinding.ActivityProfileBinding
import com.example.nammakathey.model.Badge

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val name = sharedPref.getString("user_name", "Little Explorer")
        binding.tvUserName.text = name

        setupBadgesList(sharedPref)

        binding.btnLogout.setOnClickListener {
            sharedPref.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupBadgesList(sharedPref: android.content.SharedPreferences) {
        val badges = listOf(
            Badge("Heritage Explorer", "Unlocked by finishing your first story!", 
                sharedPref.getBoolean("badge_story_1", false)),
            Badge("Quiz Master", "Scored 100% in a quiz!", 
                sharedPref.getBoolean("badge_quiz_perfect", false)),
            Badge("District Traveler", "Visited all district pages!", 
                sharedPref.getBoolean("badge_districts_all", false))
        )

        val adapter = BadgeAdapter(badges)
        binding.rvBadges.adapter = adapter
    }
}