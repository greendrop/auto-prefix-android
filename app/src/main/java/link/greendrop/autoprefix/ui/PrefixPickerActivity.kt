package link.greendrop.autoprefix.ui

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixOption
import link.greendrop.autoprefix.telecom.PendingSelection
import link.greendrop.autoprefix.telecom.PendingSelections
import link.greendrop.autoprefix.telecom.Selection
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/**
 * 発信のたびに、電話アプリの上に出すプレフィックスの選択画面。
 *
 * 権限は使わない。別タスク（`taskAffinity=""`）で、ダイアログのテーマで出す。
 * 応答は [PendingSelection] が 1 回だけ行い、終わったらこの画面を閉じる。
 */
class PrefixPickerActivity : ComponentActivity() {

    private var pending: PendingSelection? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = PendingSelections.current
        if (p == null || p.done) {
            finish()
            return
        }
        pending = p
        p.attach { runOnUiThread { finish() } }

        // 戻るキーは中止。外側のタップでは閉じない（テーマで無効）。
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = p.resolve(Selection.Canceled)
            },
        )

        setContent {
            AutoPrefixTheme {
                PickerContent(
                    pending = p,
                    onChoose = { p.resolve(Selection.Chosen(it)) },
                    onNoPrefix = { p.resolve(Selection.NoPrefix) },
                    onCancel = { p.resolve(Selection.Canceled) },
                )
            }
        }
    }

    /**
     * 選択待ちのまま電話アプリの通話画面に隠されたら（起動の順番で逆になることがある）、前に出し直す。
     * 時間切れで [PendingSelection] が応答したあとは、閉じられるので何もしない。
     */
    override fun onStop() {
        super.onStop()
        val p = pending ?: return
        if (isFinishing || p.done) return
        window.decorView.postDelayed({
            if (!p.done && !isFinishing) {
                startActivity(
                    Intent(this, PrefixPickerActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }, REFRONT_DELAY_MS)
    }

    override fun onDestroy() {
        pending?.detach()
        super.onDestroy()
    }
}

/** デザインの配色（ライト／ダーク）。端末の壁紙色には合わせない。 */
private class PickerColors(
    val card: Color,
    val text: Color,
    val subText: Color,
    val accent: Color,
    val track: Color,
    val iconBackground: Color,
    val divider: Color,
)

private val LightPicker = PickerColors(
    card = Color(0xFFFFFFFF),
    text = Color(0xFF1A1F1E),
    subText = Color(0xFF5B6663),
    accent = Color(0xFF0F766E),
    track = Color(0xFFDDE7E5),
    iconBackground = Color(0xFFDCEDE8),
    divider = Color(0xFFE3EAE8),
)

private val DarkPicker = PickerColors(
    card = Color(0xFF212725),
    text = Color(0xFFE6EBE9),
    subText = Color(0xFF9AA5A2),
    accent = Color(0xFF7DD6C4),
    track = Color(0xFF2C3533),
    iconBackground = Color(0xFF1F3330),
    divider = Color(0xFF2B3230),
)

@Composable
private fun PickerContent(
    pending: PendingSelection,
    onChoose: (PrefixOption) -> Unit,
    onNoPrefix: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = if (isSystemInDarkTheme()) DarkPicker else LightPicker
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card),
    ) {
        RemainingBar(pending, colors)
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp)) {
            Text(
                stringResource(R.string.picker_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )
            Text(
                stringResource(R.string.picker_destination, pending.maskedNumber),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.subText,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Column(Modifier.verticalScroll(rememberScrollState())) {
            pending.options.forEach { option ->
                PickerRow(option.name, exampleNumber(option), colors) { onChoose(option) }
            }
            PickerRow(
                stringResource(R.string.picker_none),
                stringResource(R.string.picker_none_example, pending.maskedNumber),
                colors,
                onNoPrefix,
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.ic_clock),
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp),
            )
            Text(
                stringResource(R.string.picker_note),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.accent,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
            OutlinedButton(
                onClick = onCancel,
                border = BorderStroke(1.dp, colors.subText.copy(alpha = 0.5f)),
            ) {
                Icon(painterResource(R.drawable.ic_phone), contentDescription = null, tint = colors.text, modifier = Modifier.size(20.dp))
                Text(
                    stringResource(R.string.picker_cancel),
                    color = colors.text,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        Text(
            stringResource(R.string.picker_footer),
            style = MaterialTheme.typography.bodySmall,
            color = colors.subText,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}

/** 名前と付与後の番号の例、右に発信のアイコン。行のどこを押しても選べる。 */
@Composable
private fun PickerRow(title: String, example: String, colors: PickerColors, onClick: () -> Unit) {
    HorizontalDivider(color = colors.divider)
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium, color = colors.text)
            Text(example, style = MaterialTheme.typography.bodyMedium, color = colors.subText)
        }
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(colors.iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_phone), contentDescription = null, tint = colors.accent, modifier = Modifier.size(24.dp))
        }
    }
}

/** 残り時間のバー。期限までの時間で、右から左へ減らす。 */
@Composable
private fun RemainingBar(pending: PendingSelection, colors: PickerColors) {
    val total = pending.holdMs.coerceAtLeast(1)
    val remainingAtStart = (pending.deadlineAtMs - SystemClock.elapsedRealtime()).coerceIn(0, total)
    val progress = remember { Animatable(remainingAtStart.toFloat() / total) }
    LaunchedEffect(Unit) {
        progress.animateTo(0f, tween(remainingAtStart.toInt(), easing = LinearEasing))
    }
    LinearProgressIndicator(
        progress = { progress.value },
        modifier = Modifier.fillMaxWidth().height(8.dp),
        color = colors.accent,
        trackColor = colors.track,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

private const val REFRONT_DELAY_MS = 300L
