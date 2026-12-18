package link.greendrop.autoprefix.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/*
 * 部品の見本帳。このファイルを開くと、ui/component の部品をライトとダークで一覧できる。
 * 部品を追加したら、ここにも並べる。トークンの見本は ui/theme/DesignSystemCatalog.kt。
 * アプリの画面からは使わない。
 */

@Preview(name = "ライト", widthDp = 390, heightDp = 3400, showBackground = true, backgroundColor = 0xFFF4F7F7)
@Preview(
    name = "ダーク",
    widthDp = 390,
    heightDp = 3400,
    showBackground = true,
    backgroundColor = 0xFF101515,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ComponentCatalogPreview() {
    PreviewSurface {
        CatalogItem("Switch") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space16),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AutoPrefixSwitch(checked = true, onCheckedChange = {}, size = SwitchSize.Large)
                AutoPrefixSwitch(checked = false, onCheckedChange = {}, size = SwitchSize.Large)
                AutoPrefixSwitch(checked = true, onCheckedChange = {})
                AutoPrefixSwitch(checked = false, onCheckedChange = {})
            }
        }
        CatalogItem("PrefixBadge") {
            Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12)) {
                PrefixBadge("0000")
                PrefixBadge("184")
                PrefixBadge("186")
            }
        }
        CatalogItem("SwitchBanner") {
            SwitchBanner(
                title = "発信時に選択ダイアログを表示",
                description = "標準の電話アプリで発信すると、ここで選んだ候補が表示されます",
                checked = true,
                onCheckedChange = {},
            )
        }
        CatalogItem("ListRow") {
            Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
                SectionHeader(title = "ダイアログに出すプレフィックス", hint = "長押しで並べ替え")
                ListGroup {
                    PrefixListRow(code = "0000", name = "通話サービスA", enabled = true, onEnabledChange = {}, onClick = {})
                    PrefixListRow(
                        code = "184",
                        name = "番号を通知しない",
                        enabled = false,
                        onEnabledChange = {},
                        onClick = {},
                        showDivider = false,
                    )
                }
            }
        }
        CatalogItem("NoticeCard") {
            NoticeCard(
                title = "まだプレフィックスを付けられません",
                description = "発信の転送アプリに設定されるまで、発信はプレフィックスなしで行われます",
                itemLabel = "発信の転送アプリ",
                itemStatus = "未設定",
                actionLabel = "設定する",
                onAction = {},
            )
        }
        CatalogItem("DialogOption") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AutoPrefixRadius.xl)
                    .background(AutoPrefixTheme.colors.surfaceDialog),
            ) {
                DialogOption(
                    name = "通話サービスA",
                    code = "0000",
                    label = "通話サービスAで発信",
                    onClick = {},
                )
                DialogOption(
                    name = "番号を通知しない",
                    code = "184",
                    label = "番号を通知しないで発信",
                    onClick = {},
                )
                DialogNoPrefixOption(
                    name = "プレフィックスなし",
                    label = "プレフィックスなしで発信",
                    onClick = {},
                    fillProgress = { 0.4f },
                )
            }
        }
        CatalogItem("Button") {
            Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrimaryButton(text = "設定する", onClick = {})
                    SecondaryButton(text = "キャンセル", onClick = {}, iconRes = R.drawable.ic_phone_off)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TertiaryButton(text = "すべて表示", onClick = {})
                    DestructiveButton(text = "削除", onClick = {})
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
                    AutoPrefixIconButton(iconRes = R.drawable.ic_settings, contentDescription = "アプリの設定", onClick = {})
                    AutoPrefixIconButton(iconRes = R.drawable.ic_arrow_back, contentDescription = "戻る", onClick = {})
                    AutoPrefixIconButton(iconRes = R.drawable.ic_close, contentDescription = "閉じる", onClick = {})
                }
            }
        }
        CatalogItem("Form（入力欄・行・番号の例）") {
            Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12)) {
                AutoPrefixTextField(label = "表示名", value = "非通知", onValueChange = {})
                AutoPrefixTextField(
                    label = "プレフィックス番号",
                    value = "18",
                    onValueChange = {},
                    large = true,
                    error = "3桁以上で入力してください",
                )
                CallExampleCard(title = "発信される番号の例", prefix = "184", number = "090-1234-5678")
                NavigationRow(title = "番号を自分で入力", iconRes = R.drawable.ic_edit, onClick = {})
                ListGroup {
                    SuggestionRow(name = "非通知", description = "相手に番号を表示しない", code = "184", onClick = {})
                    SuggestionRow(
                        name = "番号通知",
                        description = "相手に番号を表示する",
                        code = "186",
                        onClick = {},
                        showDivider = false,
                    )
                }
            }
        }
        CatalogItem("Fab") {
            AddFab(text = "追加", onClick = {})
        }
        CatalogItem("Settings（設定の行・3 択・スイッチのカード）") {
            ListGroup {
                SettingsRow(title = "言語", subtitle = "システムのデフォルト（日本語）", leadingIconRes = R.drawable.ic_language, trailing = SettingsTrailing.Chevron)
                SegmentedRow(title = "テーマ", leadingIconRes = R.drawable.ic_theme, options = listOf("システム", "ライト", "ダーク"), selectedIndex = 1, onSelect = {})
                SettingsRow(title = "利用規約", trailing = SettingsTrailing.External, onClick = {})
                SettingsRow(title = "バージョン", trailing = SettingsTrailing.Value("1.0 (1)"), showDivider = false)
            }
            SwitchCard(title = "判定を記録する", description = "オフのときは記録しません", checked = false, onCheckedChange = {})
        }
        CatalogItem("Diagnostics（記録の行・空の表示）") {
            DiagnosticLogRow(time = "12/16 22:41:05", number = "*******5678", result = "付与", resultTone = LogChipTone.Positive, reason = "選択：184", elapsed = "12ms")
            DiagnosticLogRow(
                time = "12/16 21:10:32", number = "*******1234", result = "そのまま", resultTone = LogChipTone.Neutral,
                reason = "無効", elapsed = "143ms", slowLabel = "遅い",
            )
            EmptyStateCard(title = "記録はありません", iconRes = R.drawable.ic_log_empty)
        }
    }
}

/** 見本帳の 1 項目。部品の名前を見出しにして、その下に見本を置く。 */
@Composable
private fun CatalogItem(name: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AutoPrefixSpacing.space8),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        Text(text = name, style = AutoPrefixType.caption, color = AutoPrefixTheme.colors.inkMuted)
        content()
    }
}
