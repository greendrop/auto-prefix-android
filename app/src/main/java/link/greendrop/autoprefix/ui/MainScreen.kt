package link.greendrop.autoprefix.ui

import android.app.role.RoleManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.ui.component.AddFab
import link.greendrop.autoprefix.ui.component.AutoPrefixIconButton
import link.greendrop.autoprefix.ui.component.EmptyStateCard
import link.greendrop.autoprefix.ui.component.ListGroup
import link.greendrop.autoprefix.ui.component.NoticeCard
import link.greendrop.autoprefix.ui.component.PrefixListRow
import link.greendrop.autoprefix.ui.component.SectionHeader
import link.greendrop.autoprefix.telecom.RoleState
import link.greendrop.autoprefix.ui.component.SwitchBanner
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** オフのとき、一覧を薄くする割合（操作はできる）。 */
private const val DIMMED_ALPHA = 0.6f

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onEdit: (String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // 設定アプリや電話アプリから戻ったときに、ロールを読み直す。
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }

    MainContent(
        state = state,
        onShowDialogChange = viewModel::setShowDialog,
        onPrefixEnabledChange = viewModel::setPrefixEnabled,
        onMove = viewModel::movePrefix,
        onRoleResult = viewModel::refresh,
        onAdd = onAdd,
        onOpenSettings = onOpenSettings,
        onEdit = onEdit,
        modifier = modifier,
    )
}

@Composable
internal fun MainContent(
    state: UiState,
    onShowDialogChange: (Boolean) -> Unit,
    onPrefixEnabledChange: (String, Boolean) -> Unit,
    onMove: (String, Int) -> Unit,
    onRoleResult: () -> Unit,
    onAdd: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (String) -> Unit = {},
) {
    val colors = AutoPrefixTheme.colors
    Box(modifier = modifier.fillMaxSize().background(colors.bgPage)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AutoPrefixSpacing.space16)
                // 追加ボタンに隠れないように、末尾に余白を取る。
                .padding(bottom = FAB_CLEARANCE),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space20),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = AutoPrefixSpacing.space4),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = AutoPrefixType.titleApp,
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() },
                )
                AutoPrefixIconButton(
                    iconRes = R.drawable.ic_settings,
                    contentDescription = stringResource(R.string.main_settings),
                    onClick = onOpenSettings,
                )
            }
            if (state.needsRole) RoleNotice(onRoleResult)
            SwitchBanner(
                title = stringResource(R.string.main_banner_title),
                description = stringResource(if (state.showDialog) R.string.main_banner_on else R.string.main_banner_off),
                checked = state.showDialog,
                onCheckedChange = onShowDialogChange,
            )
            Column(
                modifier = Modifier.alpha(if (state.showDialog) 1f else DIMMED_ALPHA),
                verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
            ) {
                SectionHeader(
                    title = stringResource(R.string.main_list_title),
                    hint = stringResource(R.string.main_list_hint),
                )
                if (state.prefixes.isEmpty()) {
                    EmptyStateCard(
                        title = stringResource(R.string.main_empty_title),
                        iconRes = R.drawable.ic_phone_line,
                        description = stringResource(R.string.main_empty_description),
                    )
                } else {
                    PrefixList(state.prefixes, onPrefixEnabledChange, onMove, onEdit)
                }
            }
        }
        AddFab(
            text = stringResource(R.string.main_add),
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = AutoPrefixSpacing.space16, bottom = AutoPrefixSpacing.space24),
        )
    }
}

@Composable
private fun RoleNotice(onRoleResult: () -> Unit) {
    val context = LocalContext.current
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        onRoleResult()
    }
    NoticeCard(
        title = stringResource(R.string.main_notice_title),
        description = stringResource(R.string.main_notice_description),
        itemLabel = stringResource(R.string.main_notice_item),
        itemStatus = stringResource(R.string.main_notice_status),
        actionLabel = stringResource(R.string.main_notice_action),
        onAction = {
            val rm = context.getSystemService(RoleManager::class.java)
            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION))
        },
    )
}

@Composable
private fun PrefixList(
    prefixes: List<PrefixEntry>,
    onEnabledChange: (String, Boolean) -> Unit,
    onMove: (String, Int) -> Unit,
    onEdit: (String) -> Unit,
) {
    ListGroup {
        prefixes.forEachIndexed { index, entry ->
            key(entry.id) {
                DraggableRow(
                    entry = entry,
                    showDivider = index != prefixes.lastIndex,
                    onEnabledChange = { onEnabledChange(entry.id, it) },
                    onClick = { onEdit(entry.id) },
                    onDropped = { rows -> onMove(entry.id, rows) },
                )
            }
        }
    }
}

/** 行を長押ししてから縦にドラッグし、離したところへ並べ替える。 */
@Composable
private fun DraggableRow(
    entry: PrefixEntry,
    showDivider: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDropped: (rows: Int) -> Unit,
) {
    var offsetY by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var heightPx by remember { mutableFloatStateOf(1f) }
    PrefixListRow(
        code = entry.number,
        name = prefixDisplayName(entry.id, entry.name),
        enabled = entry.enabled,
        onEnabledChange = onEnabledChange,
        onClick = onClick,
        showDivider = showDivider,
        modifier = Modifier
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = offsetY }
            .pointerInput(entry.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { dragging = true },
                    onDrag = { change, amount ->
                        change.consume()
                        offsetY += amount.y
                    },
                    onDragEnd = {
                        val rows = (offsetY / heightPx).roundToInt()
                        dragging = false
                        offsetY = 0f
                        onDropped(rows)
                    },
                    onDragCancel = {
                        dragging = false
                        offsetY = 0f
                    },
                )
            },
    )
}

/** 追加ボタン（高さ約 56）と下の余白の分。 */
private val FAB_CLEARANCE = AutoPrefixSpacing.space40 + AutoPrefixSpacing.space40

private val previewPrefixes = PrefixEntry.presets().map { it.copy(enabled = true) } +
    PrefixEntry("u", "格安通話サービス", "0000", enabled = false)

@Preview(name = "ライト", widthDp = 390, heightDp = 760)
@Preview(name = "ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainContentPreview() {
    AutoPrefixTheme {
        MainContent(UiState(RoleState.HELD, true, previewPrefixes), {}, { _, _ -> }, { _, _ -> }, {}, {}, {})
    }
}

@Preview(name = "オフ・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "オフ・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainContentOffPreview() {
    AutoPrefixTheme {
        MainContent(UiState(RoleState.HELD, false, previewPrefixes), {}, { _, _ -> }, { _, _ -> }, {}, {}, {})
    }
}

@Preview(name = "未設定・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "未設定・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainContentNoRolePreview() {
    AutoPrefixTheme {
        MainContent(UiState(RoleState.NOT_HELD, true, previewPrefixes), {}, { _, _ -> }, { _, _ -> }, {}, {}, {})
    }
}

@Preview(name = "0件・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "0件・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainContentEmptyPreview() {
    AutoPrefixTheme {
        MainContent(UiState(RoleState.HELD, true, emptyList()), {}, { _, _ -> }, { _, _ -> }, {}, {}, {})
    }
}
