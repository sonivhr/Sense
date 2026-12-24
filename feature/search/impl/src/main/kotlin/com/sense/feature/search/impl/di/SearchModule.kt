package com.sense.feature.search.impl.di

import com.sense.core.navigation.EntryProviderInstaller
import com.sense.core.navigation.Navigator
import com.sense.feature.search.api.SearchKey
import com.sense.feature.search.impl.composables.SearchScreen
import com.sense.feature.search.impl.repository.FakeSearchRepository
import com.sense.feature.search.impl.repository.FeatureEmbeddingModel
import com.sense.feature.search.impl.repository.MediaPipeFeatureEmbeddingModel
import com.sense.feature.search.impl.repository.SearchRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
object SearchModule {
    @Provides
    @IntoSet
    fun provideSearchEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller =
        {
            entry<SearchKey> {
                SearchScreen(onBackClick = { navigator.goBack() })
            }
        }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchRepositoryModule {
    @Binds
    abstract fun bindSearchRepository(repository: FakeSearchRepository): SearchRepository

    @Binds
    abstract fun bindFeatureEmbeddingModel(model: MediaPipeFeatureEmbeddingModel): FeatureEmbeddingModel
}
