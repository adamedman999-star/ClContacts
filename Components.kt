package com.tim.clcontacts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Modifier.clClick(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@Composable
fun Ico(res: Int, size: Dp = 24.dp, tint: Color = LocalContentColor.current, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(res),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}

@Composable
fun CircleBtn(res: Int, bg: Color, tint: Color, size: Dp = 44.dp, icon: Dp = 22.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).background(bg).clClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Ico(res, icon, tint)
    }
}

private val AVATAR_ALPHAS = floatArrayOf(0.14f, 0.19f, 0.24f, 0.29f)

@Composable
fun Avatar(name: String?, size: Dp = 44.dp) {
    val ch = name?.trim()?.firstOrNull { it.isLetter() }
    val shade = AVATAR_ALPHAS[((name?.hashCode() ?: 0) and 0x7fffffff) % AVATAR_ALPHAS.size]
    Box(
        Modifier.size(size).clip(CircleShape).background(ClOrange.copy(alpha = shade)),
        contentAlignment = Alignment.Center,
    ) {
        if (ch != null) {
            Text(ch.uppercase(), color = ClOrange, fontSize = (size.value * 0.4f).sp, fontWeight = FontWeight.Medium)
        } else {
            Ico(R.drawable.ic_user, size * 0.5f, ClOrange)
        }
    }
}

@Composable
fun Logo(word: String, size: TextUnit = 28.sp) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = ClOrange)) { append("Cl") }
            append(word)
        },
        fontSize = size,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
    )
}
