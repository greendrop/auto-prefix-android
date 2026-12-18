package link.greendrop.autoprefix.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixEntry

/** 候補（184・186）の、いまの言語での既定の名前。候補でなければ null。 */
@StringRes
private fun defaultNameRes(id: String): Int? = when (id) {
    PrefixEntry.ID_184 -> R.string.add_184_name
    PrefixEntry.ID_186 -> R.string.add_186_name
    else -> null
}

/** 一覧・選択ダイアログに出す名前。候補で名前未変更ならいまの言語の名前、それ以外は保存した名前。 */
@Composable
fun prefixDisplayName(id: String, name: String): String {
    val res = defaultNameRes(id)?.takeIf { PrefixEntry.isDefaultName(id, name) }
    return if (res != null) stringResource(res) else name
}

/** [prefixDisplayName] の、Composable の外で使う版。 */
fun prefixDisplayName(context: Context, id: String, name: String): String {
    val res = defaultNameRes(id)?.takeIf { PrefixEntry.isDefaultName(id, name) }
    return if (res != null) context.getString(res) else name
}
