package link.greendrop.autoprefix.log

import android.content.Context
import android.os.Bundle
import android.provider.CallLog

/**
 * 直近の通話履歴を読んで、検証に必要な項目だけを返す（`READ_CALL_LOG` が必要）。
 *
 * 番号は先頭 4 桁と下 4 桁以外を伏せる。連絡先名は有無だけ、SIM の ID は末尾 4 文字だけ返す。
 */
class CallLogInspector(private val context: Context) {

    data class Item(
        val dateMillis: Long,
        val type: String,
        val maskedNumber: String,
        val hasName: Boolean,
        val accountSuffix: String,
        val durationSec: Long,
    )

    fun recent(limit: Int = 10): List<Item> {
        val projection = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.PHONE_ACCOUNT_ID,
            CallLog.Calls.DATE,
            CallLog.Calls.TYPE,
            CallLog.Calls.DURATION,
        )
        val args = Bundle().apply {
            putInt(android.content.ContentResolver.QUERY_ARG_LIMIT, limit)
            putString(
                android.content.ContentResolver.QUERY_ARG_SQL_SORT_ORDER,
                "${CallLog.Calls.DATE} DESC",
            )
        }
        val items = mutableListOf<Item>()
        context.contentResolver.query(CallLog.Calls.CONTENT_URI, projection, args, null)?.use { c ->
            val iNumber = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val iName = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val iAccount = c.getColumnIndexOrThrow(CallLog.Calls.PHONE_ACCOUNT_ID)
            val iDate = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val iType = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val iDuration = c.getColumnIndexOrThrow(CallLog.Calls.DURATION)
            while (c.moveToNext()) {
                items += Item(
                    dateMillis = c.getLong(iDate),
                    type = typeLabel(c.getInt(iType)),
                    maskedNumber = NumberMask.maskKeepEdges(c.getString(iNumber).orEmpty()),
                    hasName = !c.getString(iName).isNullOrEmpty(),
                    accountSuffix = c.getString(iAccount).orEmpty().takeLast(4),
                    durationSec = c.getLong(iDuration),
                )
            }
        }
        return items
    }

    private fun typeLabel(type: Int): String = when (type) {
        CallLog.Calls.OUTGOING_TYPE -> "発信"
        CallLog.Calls.INCOMING_TYPE -> "着信"
        CallLog.Calls.MISSED_TYPE -> "不在着信"
        CallLog.Calls.REJECTED_TYPE -> "拒否"
        CallLog.Calls.BLOCKED_TYPE -> "ブロック"
        else -> "その他($type)"
    }
}
