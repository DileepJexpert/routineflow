package com.merapanchang.app.ui

import androidx.annotation.StringRes
import com.merapanchang.app.R

@StringRes
fun festivalNameRes(key: String): Int = when (key) {
    "makar_sankranti" -> R.string.festival_makar_sankranti
    "vasant_panchami" -> R.string.festival_vasant_panchami
    "maha_shivaratri" -> R.string.festival_maha_shivaratri
    "holi" -> R.string.festival_holi
    "ram_navami" -> R.string.festival_ram_navami
    "hanuman_jayanti" -> R.string.festival_hanuman_jayanti
    "akshaya_tritiya" -> R.string.festival_akshaya_tritiya
    "guru_purnima" -> R.string.festival_guru_purnima
    "raksha_bandhan" -> R.string.festival_raksha_bandhan
    "janmashtami" -> R.string.festival_janmashtami
    "ganesh_chaturthi" -> R.string.festival_ganesh_chaturthi
    "navratri_begin" -> R.string.festival_navratri_begin
    "dussehra" -> R.string.festival_dussehra
    "sharad_purnima" -> R.string.festival_sharad_purnima
    "karwa_chauth" -> R.string.festival_karwa_chauth
    "dhanteras" -> R.string.festival_dhanteras
    "diwali" -> R.string.festival_diwali
    "bhai_dooj" -> R.string.festival_bhai_dooj
    "chhath_puja" -> R.string.festival_chhath_puja
    "guru_nanak_jayanti" -> R.string.festival_guru_nanak_jayanti
    else -> R.string.festival_unknown
}

fun moonEmoji(fraction: Double, isWaxing: Boolean): String = when {
    fraction < 0.04 -> "🌑"
    fraction > 0.96 -> "🌕"
    isWaxing -> when {
        fraction < 0.46 -> "🌒"
        fraction <= 0.54 -> "🌓"
        else -> "🌔"
    }
    else -> when {
        fraction > 0.54 -> "🌖"
        fraction >= 0.46 -> "🌗"
        else -> "🌘"
    }
}
