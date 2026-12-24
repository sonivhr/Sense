package com.sense.feature.search.impl.repository

import android.content.Context
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.text.textembedder.TextEmbedder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface FeatureEmbeddingModel {
    fun encode(text: String): FloatArray
}

@Singleton
class MediaPipeFeatureEmbeddingModel @Inject constructor(
    @ApplicationContext context: Context,
) : FeatureEmbeddingModel {
    private val embedder: TextEmbedder by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val baseOptions = BaseOptions
            .builder()
            .setModelAssetPath(MODEL_ASSET_PATH)
            .build()
        val options = TextEmbedder.TextEmbedderOptions
            .builder()
            .setBaseOptions(baseOptions)
            .build()
        TextEmbedder.createFromOptions(context, options)
    }

    @Synchronized
    override fun encode(text: String): FloatArray =
        embedder
            .embed(text)
            .embeddingResult()
            .embeddings()
            .first()
            .floatEmbedding()
            .copyOf()

    private companion object {
        const val MODEL_ASSET_PATH = "bert_embedder.tflite"
    }
}
