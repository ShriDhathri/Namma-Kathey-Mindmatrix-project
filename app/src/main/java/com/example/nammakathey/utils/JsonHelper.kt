package com.example.nammakathey.utils

import android.content.Context
import com.example.nammakathey.model.Hero
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object JsonHelper {

    fun loadHeroes(context: Context): List<Hero> {

        val jsonString =
            context.assets.open("heroes.json")
                .bufferedReader()
                .use { it.readText() }

        val type =
            object : TypeToken<List<Hero>>() {}.type

        return Gson().fromJson(jsonString, type)
    }
}