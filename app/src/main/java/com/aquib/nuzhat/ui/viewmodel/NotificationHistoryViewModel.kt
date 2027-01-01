package com.aquib.nuzhat.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquib.nuzhat.core.memory.NotificationHistoryCleaner
import com.aquib.nuzhat.data.db.dao.NotificationDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationHistoryViewModel @Inject constructor(
    val notificationDao: NotificationDao,
    private val notificationHistoryCleaner: NotificationHistoryCleaner
) : ViewModel() {

    /** Clears the history and the patterns learned from it, so neither reaches a prompt. */
    fun clearAll() {
        viewModelScope.launch { notificationHistoryCleaner.clearHistory() }
    }
}
