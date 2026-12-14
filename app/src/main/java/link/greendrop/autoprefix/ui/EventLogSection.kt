package link.greendrop.autoprefix.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.log.EventLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatTime(millis: Long): String =
    SimpleDateFormat("MM/dd HH:mm:ss", Locale.JAPAN).format(Date(millis))

/** `onPlaceCall` の記録（番号は下 4 桁以外を伏せてある）。 */
@Composable
fun EventLogSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val eventLog = remember { EventLog(context) }
    var entries by remember { mutableStateOf(eventLog.read().take(20)) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("イベントログ", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { entries = eventLog.read().take(20) }) { Text("更新") }
            OutlinedButton(onClick = { eventLog.clear(); entries = emptyList() }) { Text("消去") }
        }
        if (entries.isEmpty()) {
            Text("記録なし", style = MaterialTheme.typography.bodySmall)
        }
        for (e in entries) {
            Text("${formatTime(e.timeMillis)}  ${e.message}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
