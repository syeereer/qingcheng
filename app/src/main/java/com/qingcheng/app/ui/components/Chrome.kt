package com.qingcheng.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.QcText

/** 1px full-width rule; the prototype leans on these instead of cards. */
@Composable
fun Hairline(color: Color = Line, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
fun VerticalHairline(color: Color = Line, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxHeight().width(1.dp).background(color))
}

/**
 * Lime brand disc plus serif wordmark, with a 36dp outlined action on the
 * right. Matches `.topbar` / `.brand-mark` / `.icon-button`.
 */
@Composable
fun BrandTopBar(
    title: String,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector,
    onTrailingClick: () -> Unit = {},
    trailingDescription: String? = null,
    dateLine: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(32.dp)
                        .background(Lime, CircleShape)
                        .border(1.dp, Ink, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(leadingIcon, contentDescription = null, Modifier.size(17.dp), tint = Ink)
                }
                Spacer(Modifier.width(10.dp))
                Text(title, style = QcText.BrandName)
            }
            Box(
                Modifier
                    .size(48.dp)
                    .border(1.dp, Line, CircleShape)
                    .clickable(onClick = onTrailingClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(trailingIcon, contentDescription = trailingDescription, Modifier.size(20.dp), tint = Ink)
            }
        }
        if (dateLine != null) {
            Text(
                dateLine,
                style = QcText.Kicker,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

/** `.section-head`: bold 14dp title, mono 10dp trailing action. */
@Composable
fun SectionHead(title: String, action: String? = null, onActionClick: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = QcText.SectionTitle)
        if (action != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(action, fontSize = 14.sp, color = InkSoft)
            }
        }
    }
}
