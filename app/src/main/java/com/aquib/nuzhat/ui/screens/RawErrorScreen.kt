package com.aquib.nuzhat.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquib.nuzhat.ui.theme.AccentCyan
import com.aquib.nuzhat.ui.theme.AccentPurple
import com.aquib.nuzhat.ui.theme.AccentRed
import com.aquib.nuzhat.ui.theme.AppTheme
import com.aquib.nuzhat.ui.theme.BorderColor
import com.aquib.nuzhat.ui.viewmodel.RawErrorEntry
import com.aquib.nuzhat.ui.viewmodel.RawErrorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RawErrorScreen(
    viewModel: RawErrorViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val entries by viewModel.entries.collectAsState()
    val themeColors = AppTheme.colors
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var showClearConfirmation by remember { mutableStateOf(false) }

    fun copyAll() {
        val text = entries.joinToString("\n\n====================\n\n") { entry ->
            "[${entry.source}] ${formatTimestamp(entry.timestamp)}\n${entry.summary}\n${entry.rawDetail}"
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Nuzhat raw errors", text))
        Toast.makeText(context, "Raw errors copied", Toast.LENGTH_SHORT).show()
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Clear all raw errors?") },
            text = { Text("This removes failed action logs, unknown action logs and crash logs from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAll()
                    showClearConfirmation = false
                }) {
                    Text("Clear", color = themeColors.accentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) { Text("Cancel") }
            },
            containerColor = themeColors.surface,
            titleContentColor = themeColors.textPrimary,
            textContentColor = themeColors.textSecondary
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "RAW ERRORS (${entries.size})",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(enabled = entries.isNotEmpty(), onClick = { copyAll() }) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy all raw errors",
                            tint = if (entries.isEmpty()) {
                                themeColors.textSecondary.copy(alpha = 0.4f)
                            } else {
                                themeColors.textSecondary
                            }
                        )
                    }
                    IconButton(
                        enabled = entries.isNotEmpty(),
                        onClick = { showClearConfirmation = true }
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Clear raw errors",
                            tint = if (entries.isEmpty()) {
                                themeColors.textSecondary.copy(alpha = 0.4f)
                            } else {
                                AccentRed
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = themeColors.surface,
                    titleContentColor = themeColors.textPrimary,
                    navigationIconContentColor = themeColors.textPrimary
                ),
                modifier = Modifier.border(0.5.dp, themeColors.borderColor.copy(alpha = 0.5f))
            )
        },
        containerColor = themeColors.background
    ) { padding ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No raw errors recorded",
                        fontSize = 16.sp,
                        color = themeColors.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Failed actions, unknown commands and crashes appear here as raw debug text.",
                        fontSize = 12.sp,
                        color = themeColors.textSecondary.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries) { entry ->
                    val key = "${entry.source}-${entry.timestamp}-${entry.summary.hashCode()}"
                    RawErrorCard(
                        entry = entry,
                        expanded = expandedKey == key,
                        onToggle = { expandedKey = if (expandedKey == key) null else key }
                    )
                }
            }
        }
    }
}

@Composable
private fun RawErrorCard(
    entry: RawErrorEntry,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val themeColors = AppTheme.colors
    val accent = when (entry.source) {
        "CRASH" -> AccentRed
        "UNKNOWN ACTION" -> AccentPurple
        else -> AccentCyan
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .clickable { onToggle() },
        colors = CardDefaults.cardColors(containerColor = themeColors.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.source,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = accent,
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatTimestamp(entry.timestamp),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = themeColors.textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.summary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = themeColors.textPrimary
            )
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .background(themeColors.background, RoundedCornerShape(8.dp))
                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = entry.rawDetail,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = themeColors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (expanded) "Tap to collapse" else "Tap to view raw error",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = themeColors.textSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
