package com.example.nammakathey.model

data class Hero(
    val district: String,
    val heroName: String,
    val imageUrl: String? = null,
    val language: String? = null,
    val storyPages: List<String>? = null,
    val statueLocation: String? = null,
    val quiz: List<QuizItem>? = null,
    val districtUrl: String? = null
)

data class QuizItem(
    val question: String,
    val answer: String
)

data class District(
    val name: String,
    val url: String?
)