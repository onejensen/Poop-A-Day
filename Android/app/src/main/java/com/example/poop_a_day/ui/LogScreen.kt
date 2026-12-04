package com.example.poop_a_day.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poop_a_day.R
import com.example.poop_a_day.data.PoopLog
import com.example.poop_a_day.data.PoopRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(repository: PoopRepository, isDarkMode: Boolean = false) {
    val logs = remember { mutableStateOf<List<PoopLog>>(emptyList()) }

    LaunchedEffect(Unit) {
        logs.value = repository.getLogs().sortedByDescending { it.timestamp }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TileBackground(isDarkMode = isDarkMode)

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(text = stringResource(R.string.history_title), fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

            LazyColumn {
                items(logs.value) { log ->
                    LogItem(log)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun LogItem(log: PoopLog) {
    val date = Date(log.timestamp)
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(text = dateFormat.format(date), modifier = Modifier.weight(1f))
        Text(text = timeFormat.format(date))
    }
}
