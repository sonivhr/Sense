package com.sense.feature.search.impl.repository

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FeatureRankingTest {
    @Test
    fun cosineSimilarityRanksTheClosestEmbeddingFirst() {
        val exactMatch = featureEmbeddings("Exact match", floatArrayOf(1f, 0f))
        val related = featureEmbeddings("Related", floatArrayOf(0.8f, 0.6f))
        val unrelated = featureEmbeddings("Unrelated", floatArrayOf(0f, 1f))

        val ranked = rankFeaturesBySimilarity(
            featureEmbeddings = listOf(unrelated, related, exactMatch),
            query = "query",
            queryEmbedding = floatArrayOf(1f, 0f),
            minScoreThreshold = 0.0f,
        )

        assertEquals(
            listOf(exactMatch.feature, related.feature, unrelated.feature),
            ranked,
        )
    }

    @Test
    fun lexicalMatchBoostsExactTitleMatch() {
        val exactTitleMatch = featureEmbeddings("Account balance", floatArrayOf(0.1f, 0.9f))
        val otherFeature = featureEmbeddings("Money transfer", floatArrayOf(1f, 0f))

        val ranked = rankFeaturesBySimilarity(
            featureEmbeddings = listOf(otherFeature, exactTitleMatch),
            query = "Account balance",
            queryEmbedding = floatArrayOf(1f, 0f),
            minScoreThreshold = 0.35f,
        )

        assertEquals(exactTitleMatch.feature, ranked.first())
    }

    @Test
    fun intentMatchRanksRelevantIntentHigh() {
        val targetFeature = FeatureEmbeddings(
            feature = Feature("Core", "Money transfer", "Send money", listOf("send cash")),
            titleEmbedding = floatArrayOf(0.1f, 0.9f),
            descriptionEmbedding = floatArrayOf(0.1f, 0.9f),
            intentEmbeddings = listOf("send cash" to floatArrayOf(1f, 0f)),
        )
        val unrelatedFeature = featureEmbeddings("ATM locator", floatArrayOf(0f, 1f))

        val ranked = rankFeaturesBySimilarity(
            featureEmbeddings = listOf(unrelatedFeature, targetFeature),
            query = "transfer money",
            queryEmbedding = floatArrayOf(1f, 0f),
            minScoreThreshold = 0.35f,
        )

        assertEquals(targetFeature.feature, ranked.first())
    }

    @Test
    fun resultsBelowThresholdAreFilteredOut() {
        val lowRelevanceFeature = featureEmbeddings("Irrelevant", floatArrayOf(0f, 1f))

        val ranked = rankFeaturesBySimilarity(
            featureEmbeddings = listOf(lowRelevanceFeature),
            query = "something else",
            queryEmbedding = floatArrayOf(1f, 0f),
            minScoreThreshold = 0.35f,
        )

        assertEquals(emptyList<Feature>(), ranked)
    }

    @Test
    fun cosineSimilarityRejectsZeroVectors() {
        assertThrows(IllegalArgumentException::class.java) {
            cosineSimilarity(floatArrayOf(0f, 0f), floatArrayOf(1f, 0f))
        }
    }

    @Test
    fun blankQueryDoesNotRequireAnEmbeddingModel() =
        runBlocking {
            val repository = FakeSearchRepository(
                embeddingModel = object : FeatureEmbeddingModel {
                    override fun encode(text: String): FloatArray = error("Blank queries should not be embedded")
                },
            )

            assertEquals(emptyList<Feature>(), repository.search("  "))
        }

    private fun featureEmbeddings(
        title: String,
        vector: FloatArray,
    ) = FeatureEmbeddings(
        feature = Feature(
            category = "Test",
            title = title,
            description = "",
            intents = emptyList(),
        ),
        titleEmbedding = vector,
        descriptionEmbedding = vector,
        intentEmbeddings = emptyList(),
    )
}
