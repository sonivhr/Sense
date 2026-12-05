package com.sense.feature.search.impl.repository

data class Feature(
    val category: String,
    val title: String,
    val description: String,
    val intents: List<String>,
)
