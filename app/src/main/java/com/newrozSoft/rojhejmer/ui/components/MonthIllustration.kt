package com.newrozSoft.rojhejmer.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.newrozSoft.rojhejmer.R

/**
 * Resource-backed scenes for the drawer header.
 *
 * Each entry has a language-independent [stableId] and points to its own
 * independently cropped 842x544 resource. The order follows the supplied
 * 12-panel artwork: 01 Rêbendan ... 12 Kanûn.
 */
enum class MonthHeaderScene(
    val stableId: String,
    @param:DrawableRes val drawableRes: Int
) {
    REBENDAN("rebendan_january", R.drawable.header_month_01_rebendan),
    RESEME("reseme_february", R.drawable.header_month_02_reseme),
    ADAR("adar_march", R.drawable.header_month_03_adar),
    NISAN("nisan_april", R.drawable.header_month_04_nisan),
    GULAN("gulan_may", R.drawable.header_month_05_gulan),
    HEZIRAN("heziran_june", R.drawable.header_month_06_heziran),
    TIRMEH("tirmeh_july", R.drawable.header_month_07_tirmeh),
    TEBAX("tebax_august", R.drawable.header_month_08_tebax),
    ILON("ilon_september", R.drawable.header_month_09_ilon),
    COTMEH("cotmeh_october", R.drawable.header_month_10_cotmeh),
    MIJDAR("mijdar_november", R.drawable.header_month_11_mijdar),
    KANUN("kanun_december", R.drawable.header_month_12_kanun);

    companion object {
        /**
         * Kurdish calendar months start in March:
         * 1 Xakelêve -> Adar (March), 2 Gulan -> Nîsan (April), ...,
         * 10 Befranbar -> Kanûn (December), 11 Rêbendan -> Rêbendan (January),
         * 12 Reşeme -> Reşeme (February).
         *
         * The mapping is purely numeric, so switching the app language never
         * changes the selected scene.
         */
        fun forKurdishCalendarMonth(month: Int): MonthHeaderScene {
            val kurdishMonth = month.coerceIn(1, 12)
            return entries[(kurdishMonth + 1) % 12]
        }
    }
}

/**
 * Resource-backed seasonal header for the current Kurdish month.
 * Keeps the existing composable entry point used by the navigation drawer.
 */
@Composable
fun MonthHeaderIllustration(
    month: Int,
    modifier: Modifier = Modifier
) {
    val scene = MonthHeaderScene.forKurdishCalendarMonth(month)
    Image(
        painter = painterResource(id = scene.drawableRes),
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}
