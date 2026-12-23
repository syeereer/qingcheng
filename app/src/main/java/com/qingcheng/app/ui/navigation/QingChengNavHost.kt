package com.qingcheng.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.ui.components.Hairline
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.NavInactive
import com.qingcheng.app.ui.theme.NavSurface
import com.qingcheng.app.ui.theme.Paper

internal fun navItemTag(destination: AppDestination): String = "nav-${destination.name}"

@Composable
fun QingChengNavHost(
    modifier: Modifier = Modifier,
    content: @Composable (AppDestination) -> Unit,
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val destinations = AppDestination.entries

    Scaffold(
        modifier = modifier,
        containerColor = Paper,
        bottomBar = {
            QingChengBottomBar(
                selected = destinations[selectedIndex],
                onSelect = { destination -> selectedIndex = destinations.indexOf(destination) },
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content(destinations[selectedIndex])
        }
    }
}

@Composable
private fun QingChengBottomBar(
    selected: AppDestination,
    onSelect: (AppDestination) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(NavSurface)
            .navigationBarsPadding(),
    ) {
        Hairline()
        Row(Modifier.fillMaxWidth().height(76.dp)) {
            AppDestination.entries.forEach { destination ->
                val active = destination == selected
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(destination) }
                        .testTag(navItemTag(destination)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier
                            .width(32.dp)
                            .height(28.dp)
                            .background(
                                color = if (active) Lime else Color.Transparent,
                                shape = RoundedCornerShape(13.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label,
                            modifier = Modifier.size(17.dp),
                            tint = if (active) Ink else NavInactive,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        destination.label,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) Ink else NavInactive,
                    )
                }
            }
        }
    }
}
