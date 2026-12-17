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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import link.greendrop.autoprefix.settings.ThemeMode
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixOption
import link.greendrop.autoprefix.telecom.PendingSelection
import link.greendrop.autoprefix.telecom.PendingSelections
import link.greendrop.autoprefix.telecom.Selection
import link.greendrop.autoprefix.ui.component.CountdownBar
import link.greendrop.autoprefix.ui.component.DialogDivider
import link.greendrop.autoprefix.ui.component.DialogNote
import link.greendrop.autoprefix.ui.component.DialogOption
import link.greendrop.autoprefix.ui.component.SecondaryButton
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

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
            val themeMode = remember { SharedPreferencesSettingsRepository(this).themeMode }
            AutoPrefixTheme(
                darkTheme = when (themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                },
            ) {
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

@Composable
private fun PickerContent(
    pending: PendingSelection,
    onChoose: (PrefixOption) -> Unit,
    onNoPrefix: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = AutoPrefixTheme.colors
    // 伏せ字（*）を TalkBack に 1 つずつ読ませない。読み上げは下 4 桁だけにする。
    val last4 = pending.maskedNumber.takeLast(4)
    val destinationSpoken = stringResource(R.string.picker_destination_spoken, last4)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.xl)
            .background(colors.surfaceDialog)
            .padding(bottom = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
    ) {
        RemainingBar(pending)
        Column(
            modifier = Modifier.padding(
                start = AutoPrefixSpacing.space24,
                end = AutoPrefixSpacing.space24,
                top = AutoPrefixSpacing.space6,
            ),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space6),
        ) {
            Text(
                stringResource(R.string.picker_title),
                style = AutoPrefixType.titleScreen,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.picker_destination, pending.maskedNumber),
                style = AutoPrefixType.bodySmall,
                color = colors.inkMuted,
                modifier = Modifier.semantics {
                    contentDescription = destinationSpoken
                },
            )
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            DialogDivider()
            pending.options.forEach { option ->
                DialogOption(
                    name = option.name,
                    preview = exampleNumber(option),
                    label = stringResource(R.string.picker_option_label, option.name),
                    previewDescription = stringResource(R.string.picker_option_spoken, option.prefix, last4),
                    onClick = { onChoose(option) },
                )
            }
            val noPrefix = stringResource(R.string.picker_none)
            DialogOption(
                name = noPrefix,
                preview = stringResource(R.string.picker_none_example, pending.maskedNumber),
                label = stringResource(R.string.picker_option_label, noPrefix),
                previewDescription = stringResource(R.string.picker_none_spoken, last4),
                onClick = onNoPrefix,
            )
        }
        DialogNote(stringResource(R.string.picker_note))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AutoPrefixSpacing.space16),
            horizontalArrangement = Arrangement.End,
        ) {
            SecondaryButton(
                text = stringResource(R.string.picker_cancel),
                onClick = onCancel,
                iconRes = R.drawable.ic_phone_off,
            )
        }
        Text(
            stringResource(R.string.picker_footer),
            style = AutoPrefixType.caption,
            color = colors.inkMuted,
            modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space24),
        )
    }
}

/** 残り時間のバー。期限までの時間で、右から左へ減らす。 */
@Composable
private fun RemainingBar(pending: PendingSelection) {
    val total = pending.holdMs.coerceAtLeast(1)
    val remainingAtStart = (pending.deadlineAtMs - SystemClock.elapsedRealtime()).coerceIn(0, total)
    val progress = remember { Animatable(remainingAtStart.toFloat() / total) }
    LaunchedEffect(Unit) {
        progress.animateTo(0f, tween(remainingAtStart.toInt(), easing = LinearEasing))
    }
    CountdownBar(remaining = progress.value, description = stringResource(R.string.picker_remaining))
}

private const val REFRONT_DELAY_MS = 300L
