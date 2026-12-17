package com.example.data

import android.content.Context
import com.example.data.local.FlashcardStatsStore
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.local.SourceFolderStore
import com.example.data.local.StreakPetStore
import com.example.data.local.VideoLibraryStore
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextExtractor
import com.example.media.VideoPlaybackManager

class SaliganAppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: SaliganDatabase by lazy {
        SaliganDatabase.getInstance(appContext)
    }

    val offlinePageStorage: OfflinePageStorage by lazy {
        OfflinePageStorage(appContext)
    }

    val sourceFolderStore: SourceFolderStore by lazy {
        SourceFolderStore.getInstance(appContext)
    }

    val flashcardStatsStore: FlashcardStatsStore by lazy {
        FlashcardStatsStore.getInstance(appContext)
    }

    val streakPetStore: StreakPetStore by lazy {
        StreakPetStore.getInstance(appContext)
    }

    val sourceTextExtractor: SourceTextExtractor by lazy {
        SourceTextExtractor(appContext)
    }

    val sourceStudyGenerator: SourceStudyGenerator by lazy {
        SourceStudyGenerator()
    }

    val videoLibraryStore: VideoLibraryStore by lazy {
        VideoLibraryStore.getInstance(appContext)
    }

    val videoPlaybackManager: VideoPlaybackManager by lazy {
        VideoPlaybackManager(appContext, videoLibraryStore, offlinePageStorage)
    }

    val repository: SaliganRepository by lazy {
        SaliganRepository(
            dao = database.saliganDao(),
            offlineStorage = offlinePageStorage,
            sourceFolderStore = sourceFolderStore,
            streakPetStore = streakPetStore
        )
    }
}
