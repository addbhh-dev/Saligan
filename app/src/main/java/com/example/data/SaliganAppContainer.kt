package com.example.data

import android.content.Context
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository

class SaliganAppContainer(context: Context) {
    private val database: SaliganDatabase by lazy {
        SaliganDatabase.getInstance(context)
    }

    val offlinePageStorage: OfflinePageStorage by lazy {
        OfflinePageStorage(context)
    }

    val repository: SaliganRepository by lazy {
        SaliganRepository(database.saliganDao(), offlinePageStorage)
    }
}
