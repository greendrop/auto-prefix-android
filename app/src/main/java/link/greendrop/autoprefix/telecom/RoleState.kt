package link.greendrop.autoprefix.telecom

import android.app.role.RoleManager
import android.content.Context

/** 通話リダイレクトのロールの状態。 */
enum class RoleState { HELD, NOT_HELD, UNAVAILABLE }

fun roleState(context: Context): RoleState {
    val rm = context.getSystemService(RoleManager::class.java)
    return when {
        !rm.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION) -> RoleState.UNAVAILABLE
        rm.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION) -> RoleState.HELD
        else -> RoleState.NOT_HELD
    }
}
