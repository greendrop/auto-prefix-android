package link.greendrop.autoprefix.ui

import android.content.ContentResolver
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixOption
import link.greendrop.autoprefix.telecom.PendingSelection
import link.greendrop.autoprefix.telecom.PendingSelections
import link.greendrop.autoprefix.telecom.Selection
import link.greendrop.autoprefix.ui.component.DialogDivider
import link.greendrop.autoprefix.ui.component.DialogNoPrefixOption
import link.greendrop.autoprefix.ui.component.DialogOption
import link.greendrop.autoprefix.ui.component.SecondaryButton
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.isDark
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/**
 * 発信のたびに、電話アプリの上に出すプレフィックスの選択画面。
 *
 * 権限は使わない。別タスク（`taskAffinity=""`）で、ダイアログのテーマで出す。
 * 応答は [PendingSelection] が 1 回だけ行い、終わったらこの画面を閉じる。
 */
class PrefixPickerActivity : AppCompatActivity() {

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
            AutoPrefixTheme(darkTheme = themeMode.isDark()) {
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
    // 最初のフレームが描かれた時刻を残す。起動で失った時間を診断で測る。
    LaunchedEffect(pending) {
        withFrameNanos { pending.markShown(SystemClock.elapsedRealtime()) }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.xl)
            .background(colors.surfaceDialog)
            .padding(bottom = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
    ) {
        Text(
            stringResource(R.string.picker_title),
            style = AutoPrefixType.titleScreen,
            color = colors.ink,
            modifier = Modifier
                .padding(
                    start = AutoPrefixSpacing.space24,
                    end = AutoPrefixSpacing.space24,
                    top = AutoPrefixSpacing.space20,
                )
                .semantics { heading() },
        )
        // 候補は一覧の順 →「プレフィックスなし」はいつも最後 →「キャンセル」はいつも右下。
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            DialogDivider()
            pending.options.forEach { option ->
                val optionName = prefixDisplayName(option.id, option.name)
                DialogOption(
                    name = optionName,
                    code = option.prefix,
                    label = stringResource(R.string.picker_option_label, optionName),
                    onClick = { onChoose(option) },
                )
            }
            val noPrefix = stringResource(R.string.picker_none)
            DialogNoPrefixOption(
                name = noPrefix,
                label = stringResource(R.string.picker_option_label, noPrefix),
                onClick = onNoPrefix,
                fillProgress = rememberFillProgress(pending),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AutoPrefixSpacing.space16),
            horizontalArrangement = Arrangement.End,
        ) {
            SecondaryButton(
                text = stringResource(R.string.picker_cancel),
                onClick = onCancel,
                iconRes = R.drawable.ic_close,
            )
        }
    }
}

/**
 * 「プレフィックスなし」の背景が満ちる割合。期限までの時間で、左から右へ 0 → 1。
 * 端末の「アニメーションを削除」（Reduce Motion）がオンのときは動かさず、最初から満ちた状態で止める。
 * 時間切れの動作は変わらない。
 */
@Composable
private fun rememberFillProgress(pending: PendingSelection): () -> Float {
    val context = LocalContext.current
    if (remember { isReduceMotion(context.contentResolver) }) return { 1f }
    val total = pending.holdMs.coerceAtLeast(1)
    val remainingAtStart = (pending.deadlineAtMs - SystemClock.elapsedRealtime()).coerceIn(0, total)
    val progress = remember { Animatable(1f - remainingAtStart.toFloat() / total) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(remainingAtStart.toInt(), easing = LinearEasing))
    }
    return { progress.value }
}

/** 端末のアニメーションの倍率が 0（「アニメーションを削除」）か。 */
private fun isReduceMotion(resolver: ContentResolver): Boolean =
    Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

private const val REFRONT_DELAY_MS = 300L
