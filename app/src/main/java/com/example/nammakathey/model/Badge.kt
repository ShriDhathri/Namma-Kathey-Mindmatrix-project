package com.example.nammakathey.model

data class Badge(
    val name: String,
    val description: String,
    val isUnlocked: Boolean,
    val iconResId: Int = android.R.drawable.btn_star_big_on
)