package com.aquib.nuzhat.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquib.nuzhat.data.db.dao.CrashLogDao
import com.aquib.nuzhat.data.db.dao.TaskHistoryDao
import com.aquib.nuzhat.data.db.dao.UnknownActionDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RawErrorEntry(
    val source: String,
    val timestamp: Long,
    val summary: String,
    val rawDetail: String
)

/**
 * Collects unprocessed error details from failed actions, unknown actions and crash logs
 * into one read-only "Raw Error" view for debugging on-device.
 */
@HiltViewModel
class RawErrorViewModel @Inject constructor(
    private val taskHistoryDao: TaskHistoryDao,
    private val unknownActionDao: UnknownActionDao,
    private val crashLogDao: CrashLogDao
) : ViewModel() {

    val entries: StateFlow<List<RawErrorEntry>> = combine(
        taskHistoryDao.getTaskHistoryFlow(),
        unknownActionDao.getAllUnknownActions(),
        crashLogDao.getAllFlow()
    ) { history, unknown, crashes ->
        val fromHistory = history
            .filter { !it.success || !it.errorMessage.isNullOrBlank() }
            .map { row ->
                RawErrorEntry(
                    source = "ACTION FAILED",
                    timestamp = row.timestamp,
                    summary = "${row.actionType} - ${row.description}",
                    rawDetail = buildString {
                        appendLine("planId: ${row.planId}")
                        appendLine("stepId: ${row.stepId}")
                        appendLine("action: ${row.actionType}")
                        appendLine("params: ${row.paramsJson}")
                        appendLine("error: ${row.errorMessage ?: "(none)"}")
                        appendLine("result: ${row.resultData ?: "(none)"}")
                    }.trim()
                )
            }

        val fromUnknown = unknown.map { row ->
            RawErrorEntry(
                source = "UNKNOWN ACTION",
                timestamp = row.timestamp,
                summary = "Unrecognized action: ${row.attemptedAction}",
                rawDetail = buildString {
                    appendLine("goal: ${row.goal}")
                    appendLine("attemptedAction: ${row.attemptedAction}")
                    appendLine("fixStatus: ${row.fixStatus}")
                    appendLine("wasAutoFixed: ${row.wasAutoFixed}")
                    appendLine("fixedWith: ${row.fixedWith ?: "(none)"}")
                }.trim()
            )
        }

        val fromCrashes = crashes.map { crash ->
            RawErrorEntry(
                source = "CRASH",
                timestamp = crash.timestamp,
                summary = "${crash.exceptionClass}: ${crash.message ?: "No message"}",
                rawDetail = buildString {
                    appendLine("thread: ${crash.threadName}")
                    appendLine(
                        "device: ${crash.device.deviceManufacturer} ${crash.device.deviceModel} " +
                            "/ Android ${crash.device.androidRelease} (SDK ${crash.device.androidSdkInt})"
                    )
                    appendLine(
                        "app: ${crash.device.appVersionName} (${crash.device.appVersionCode})"
                    )
                    appendLine("exception: ${crash.exceptionClass}")
                    appendLine("message: ${crash.message ?: "(none)"}")
                    appendLine(crash.stackTrace)
                }.trim()
            )
        }

        (fromHistory + fromUnknown + fromCrashes).sortedByDescending { it.timestamp }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun clearAll() {
        viewModelScope.launch {
            taskHistoryDao.clearAll()
            unknownActionDao.clearAll()
            crashLogDao.clearAll()
        }
    }
}
