package com.sense.feature.search.impl.repository

internal data class FeatureEmbeddings(
    val feature: Feature,
    val titleEmbedding: FloatArray,
    val descriptionEmbedding: FloatArray,
    val intentEmbeddings: List<Pair<String, FloatArray>>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FeatureEmbeddings

        if (feature != other.feature) return false
        if (!titleEmbedding.contentEquals(other.titleEmbedding)) return false
        if (!descriptionEmbedding.contentEquals(other.descriptionEmbedding)) return false
        if (intentEmbeddings.size != other.intentEmbeddings.size) return false

        for (i in intentEmbeddings.indices) {
            if (intentEmbeddings[i].first != other.intentEmbeddings[i].first) return false
            if (!intentEmbeddings[i].second.contentEquals(other.intentEmbeddings[i].second)) return false
        }

        return true
    }

    override fun hashCode(): Int {
        var result = feature.hashCode()
        result = 31 * result + titleEmbedding.contentHashCode()
        result = 31 * result + descriptionEmbedding.contentHashCode()
        result = 31 * result + intentEmbeddings.hashCode()
        return result
    }
}

internal fun rankFeaturesBySimilarity(
    featureEmbeddings: List<FeatureEmbeddings>,
    query: String,
    queryEmbedding: FloatArray,
    minScoreThreshold: Float = DEFAULT_MIN_SCORE_THRESHOLD,
): List<Feature> =
    featureEmbeddings
        .mapNotNull { target ->
            val score = calculateMatchScore(
                query = query,
                queryEmbedding = queryEmbedding,
                target = target,
            )
            if (score >= minScoreThreshold) {
                target.feature to score
            } else {
                null
            }
        }.sortedByDescending { it.second }
        .map { it.first }

internal fun calculateMatchScore(
    query: String,
    queryEmbedding: FloatArray,
    target: FeatureEmbeddings,
): Float {
    val lexical = calculateLexicalScore(query, target.feature)

    val titleSim = cosineSimilarity(queryEmbedding, target.titleEmbedding)
    val descSim = cosineSimilarity(queryEmbedding, target.descriptionEmbedding)
    val maxIntentSim = target.intentEmbeddings
        .maxOfOrNull { (_, embedding) -> cosineSimilarity(queryEmbedding, embedding) }
        ?: -1f

    val semantic = maxOf(maxIntentSim, titleSim, descSim * 0.9f)
    val lexicalBonus = if (lexical >= 0.8f) {
        0.2f
    } else if (lexical > 0f) {
        0.1f
    } else {
        0.0f
    }

    return maxOf(lexical, semantic) + lexicalBonus
}

internal fun calculateLexicalScore(
    query: String,
    feature: Feature,
): Float {
    val queryLower = query.lowercase()
    val titleLower = feature.title.lowercase()
    val categoryLower = feature.category.lowercase()
    val descriptionLower = feature.description.lowercase()

    // Exact title match
    if (titleLower == queryLower) return 1.0f

    // Exact intent match
    val intentsLower = feature.intents.map { it.lowercase() }
    if (intentsLower.any { it == queryLower }) return 0.95f

    // Title starts with query
    if (titleLower.startsWith(queryLower)) return 0.90f

    // Intent starts with query
    if (intentsLower.any { it.startsWith(queryLower) }) return 0.85f

    // Title contains query
    if (titleLower.contains(queryLower)) return 0.80f

    // Intent contains query
    if (intentsLower.any { it.contains(queryLower) }) return 0.75f

    // Category or description contains query
    if (categoryLower.contains(queryLower) || descriptionLower.contains(queryLower)) return 0.60f

    // Word token match
    val queryTokens = queryLower.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (queryTokens.isNotEmpty()) {
        val titleTokens = titleLower.split(Regex("\\s+")).toSet()
        val matchCount = queryTokens.count { token -> titleTokens.contains(token) }
        if (matchCount > 0) {
            return 0.5f * (matchCount.toFloat() / queryTokens.size)
        }
    }

    return 0f
}

internal fun cosineSimilarity(
    left: FloatArray,
    right: FloatArray,
): Float {
    require(left.isNotEmpty() && left.size == right.size) {
        "Embeddings must be non-empty and have the same dimensions"
    }

    var dotProduct = 0.0
    var leftMagnitudeSquared = 0.0
    var rightMagnitudeSquared = 0.0
    for (index in left.indices) {
        val leftValue = left[index].toDouble()
        val rightValue = right[index].toDouble()
        require(leftValue.isFinite() && rightValue.isFinite()) {
            "Embeddings must contain finite values"
        }
        dotProduct += leftValue * rightValue
        leftMagnitudeSquared += leftValue * leftValue
        rightMagnitudeSquared += rightValue * rightValue
    }

    val magnitudeProduct = kotlin.math.sqrt(leftMagnitudeSquared * rightMagnitudeSquared)
    require(magnitudeProduct > 0.0) { "Embeddings must not be zero vectors" }
    return (dotProduct / magnitudeProduct).toFloat()
}

internal const val DEFAULT_MIN_SCORE_THRESHOLD = 0.35f
