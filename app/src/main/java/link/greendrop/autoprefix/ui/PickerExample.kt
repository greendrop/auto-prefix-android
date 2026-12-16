package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixOption
import link.greendrop.autoprefix.log.NumberMask

/** 選択肢に出す、付与後の番号の例（例：`184 *******5678`）。元の番号は下 4 桁以外を伏せる。 */
fun exampleNumber(option: PrefixOption): String =
    option.prefix + " " + NumberMask.maskExceptLast4(option.number.removePrefix(option.prefix))
