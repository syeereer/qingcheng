package com.qingcheng.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The prototype loads Fraunces (display), Noto Sans SC (body) and DM Mono
 * (labels). Those web fonts are not bundled here: Android's serif family
 * carries the display numbers, and the platform monospace family carries the
 * small uppercase labels.
 */
val DisplayFamily = FontFamily.Serif
val MonoFamily = FontFamily.Monospace
val BodyFamily = FontFamily.Default

object QcText {
    val BrandName = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
    )
    val HeroNumber = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 56.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 56.sp,
    )
    val RingValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Normal,
    )
    val ScreenTitle = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 31.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 31.sp,
    )
    val TrendValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 54.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 54.sp,
    )
    val MetricValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Normal,
    )
    val BigValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Normal,
    )
    val TileValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 23.sp,
        fontWeight = FontWeight.Normal,
    )
    val WeightValue = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Normal,
        color = Ink,
    )
    val Kicker = TextStyle(
        fontFamily = MonoFamily,
        fontSize = 11.sp,
        color = InkSoft,
    )
    val Unit = TextStyle(
        fontFamily = MonoFamily,
        fontSize = 12.sp,
        color = Ink,
    )
    val TinyMono = TextStyle(
        fontFamily = MonoFamily,
        fontSize = 10.sp,
        color = InkSoft,
    )
    val SectionTitle = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Ink,
    )
    val RowTitle = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Ink,
    )
    val RowSubtitle = TextStyle(
        fontSize = 12.sp,
        color = InkSoft,
    )
    val Body = TextStyle(
        fontSize = 14.sp,
        color = Ink,
    )
}

val QingChengTypography = Typography()
