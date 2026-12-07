package com.qingcheng.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qingcheng.app.MainActivity
import com.qingcheng.app.ui.navigation.AppDestination
import com.qingcheng.app.ui.navigation.navItemTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun trendsTab_showsRangeSelector() {
        composeRule.onNodeWithTag(navItemTag(AppDestination.TRENDS)).performClick()
        composeRule.onNodeWithText("近 7 天").assertIsDisplayed()
    }

    @Test
    fun settingsTab_showsModelSection() {
        composeRule.onNodeWithTag(navItemTag(AppDestination.SETTINGS)).performClick()
        composeRule.onNodeWithText("模型配置").assertIsDisplayed()
    }
}
