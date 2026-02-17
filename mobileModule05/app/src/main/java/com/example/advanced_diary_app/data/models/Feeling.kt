package com.example.advanced_diary_app.data.models

import androidx.compose.ui.graphics.Color
import com.example.advanced_diary_app.R
import com.example.advanced_diary_app.ui.theme.SentimentBad
import com.example.advanced_diary_app.ui.theme.SentimentExcellent
import com.example.advanced_diary_app.ui.theme.SentimentGood
import com.example.advanced_diary_app.ui.theme.SentimentNeutral
import com.example.advanced_diary_app.ui.theme.SentimentTerrible

enum class Feeling(val value: Int, val icon: Int, val color: Color, val label: String) {
    TERRIBLE(1, R.drawable.sentiment_very_dissatisfied, SentimentTerrible, "Terrible"),
    BAD(2, R.drawable.sentiment_dissatisfied, SentimentBad, "Dissatisfied"),
    NEUTRAL(3, R.drawable.sentiment_neutral, SentimentNeutral, "Neutral"),
    GOOD(4, R.drawable.sentiment_satisfied, SentimentGood, "Satisfied"),
    EXCELLENT(5, R.drawable.sentiment_very_satisfied, SentimentExcellent, "Excellent");

    companion object {
        fun fromFirebaseValue(value: Int): Feeling? = entries.find { it.value == value }
    }
}