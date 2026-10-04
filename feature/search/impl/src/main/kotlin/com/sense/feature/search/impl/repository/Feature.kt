package com.sense.feature.search.impl.repository

data class Feature(
    val category: String,
    val title: String,
    val description: String,
    val intents: List<String>,
) {
    fun toSearchDocument(): String = buildString {
        appendLine("Category: $category")
        appendLine("Feature: $title")
        appendLine("Description: $description")
        appendLine("User intents: ")
        append(intents.joinToString(separator = ". "))
    }
}
