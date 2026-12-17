package com.icuai.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pddandroid.R
import com.icuai.app.ui.theme.IcuaiPrimary
import com.icuai.app.ui.theme.IcuaiSecondary

/**
 * Official ICUAI Brand emblem using the app logo pill image.
 */
@Composable
fun IcuaiBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    primaryColor: Color = IcuaiPrimary,
    accentColor: Color = IcuaiSecondary
) {
    val corner = size * 0.28f
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E8F0), shape)
            .padding(size * 0.08f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "ICUAI Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Brand emblem for splash and auth header screens using the app logo pill image.
 */
@Composable
fun IcuaiSplashEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, Color.White.copy(alpha = 0.6f), shape)
            .padding(size * 0.10f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "ICUAI Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
