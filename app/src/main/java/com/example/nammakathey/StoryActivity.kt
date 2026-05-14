package com.example.nammakathey

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.nammakathey.adapter.StoryPagerAdapter
import com.example.nammakathey.databinding.ActivityStoryBinding
import com.example.nammakathey.model.Hero
import com.example.nammakathey.utils.JsonHelper
import java.util.Locale

class StoryActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityStoryBinding
    private var tts: TextToSpeech? = null
    private var currentHero: Hero? = null
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize TTS
        tts = TextToSpeech(this, this)

        val heroName = intent.getStringExtra("HERO_NAME") ?: return
        val heroes = JsonHelper.loadHeroes(this)
        currentHero = heroes.find { it.heroName == heroName } ?: return

        setupStory(currentHero!!)
    }

    private fun setupStory(hero: Hero) {
        val pages = hero.storyPages ?: emptyList()
        val adapter = StoryPagerAdapter(pages, hero.imageUrl)
        binding.viewPagerStory.adapter = adapter

        binding.progressBar.max = pages.size
        binding.progressBar.progress = 1

        binding.viewPagerStory.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.progressBar.progress = position + 1
                binding.btnPrevious.visibility = if (position > 0) View.VISIBLE else View.GONE
                binding.btnNext.text = if (position == pages.size - 1) getString(R.string.btn_finish) else getString(R.string.btn_next)
                
                // Stop speaking when turning page
                stopSpeaking()
            }
        })

        binding.fabTTS.setOnClickListener {
            speakCurrentPage()
        }

        binding.fabMap.setOnClickListener {
            openStatueLocation()
        }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPagerStory.currentItem
            if (current < pages.size - 1) {
                binding.viewPagerStory.currentItem = current + 1
            } else {
                // Unlock Badge
                val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
                sharedPref.edit().putBoolean("badge_story_1", true).apply()

                finish()
            }
        }

        binding.btnPrevious.setOnClickListener {
            val current = binding.viewPagerStory.currentItem
            if (current > 0) {
                binding.viewPagerStory.currentItem = current - 1
            }
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            updateTtsLanguage()
        } else {
            Log.e("TTS", "Initialization failed")
        }
    }

    private fun updateTtsLanguage() {
        val langCode = if (currentHero?.language?.lowercase() == "kannada") "kn" else "en"
        val locale = Locale(langCode)
        val result = tts?.setLanguage(locale)
        
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.e("TTS", "Language $langCode is not supported")
            isTtsReady = false
        }
    }

    private fun speakCurrentPage() {
        if (!isTtsReady) {
            Log.w("TTS", "TTS not ready")
            return
        }

        val currentPos = binding.viewPagerStory.currentItem
        val text = currentHero?.storyPages?.getOrNull(currentPos) ?: ""
        
        if (tts?.isSpeaking == true) {
            stopSpeaking()
        } else {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "StoryID")
        }
    }

    private fun stopSpeaking() {
        tts?.stop()
    }

    private fun openStatueLocation() {
        val location = currentHero?.statueLocation ?: return
        val heroName = currentHero?.heroName ?: ""
        
        // Create a query for Google Maps: "Statue of [Hero Name] in [Location]"
        val query = "Statue of $heroName in $location, Karnataka"
        val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")
        
        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            // Fallback: Open in browser if Google Maps app is not installed
            val browserIntent = Intent(Intent.ACTION_VIEW, 
                Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}"))
            startActivity(browserIntent)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}