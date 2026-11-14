package com.aei.academicapp.ui.theme

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aei.academicapp.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

object Intro {
    var done by mutableStateOf(false)
    var target by mutableStateOf<Offset?>(null)
    var targetSizePx by mutableStateOf(0f)
}

// Loads a picture safely. Returns null (instead of crashing) if it cannot be read.
@Composable
fun rememberResBitmap(@DrawableRes id: Int, maxWidthPx: Int): ImageBitmap? {
    val context = LocalContext.current
    return remember(id, maxWidthPx) {
        try {
            val res = context.resources
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(res, id, bounds)
            var sample = 1
            if (bounds.outWidth > 0) {
                while (bounds.outWidth / (sample * 2) >= maxWidthPx) sample *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeResource(res, id, options)?.asImageBitmap()
        } catch (e: Throwable) {
            null
        }
    }
}

@Composable
private fun LogoImage(modifier: Modifier) {
    val bmp = rememberResBitmap(R.drawable.app_logo, 512)
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier.background(AppBlue))
    }
}

// The small logo at the top-left of the login screen
@Composable
fun HeaderLogo() {
    LogoImage(
        Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(percent = 22))
            .alpha(if (Intro.done) 1f else 0f)
            .onGloballyPositioned { c ->
                if (!Intro.done) {
                    Intro.target = c.positionInRoot()
                    Intro.targetSizePx = c.size.width.toFloat()
                }
            }
    )
}

// The college gate photo on the login screen, shown in its own shape
@Composable
fun CampusPhoto() {
    val bmp = rememberResBitmap(R.drawable.college_gate, 1200)
    val base = Modifier
        .fillMaxWidth()
        .aspectRatio(1080f / 782f)
        .clip(RoundedCornerShape(20.dp))
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = "College front gate",
            contentScale = ContentScale.Crop,
            modifier = base
        )
    } else {
        Box(base.background(SoftBg))
    }
}

@Composable
fun LogoIntroOverlay() {
    if (!Intro.done) IntroContent()
}

@Composable
private fun IntroContent() {
    val density = LocalDensity.current
    val progress = remember { Animatable(0f) }
    val target = Intro.target

    // Safety: never block the app if the login screen does not appear
    LaunchedEffect(Unit) {
        delay(4000)
        if (!Intro.done && Intro.target == null) Intro.done = true
    }

    LaunchedEffect(target) {
        if (target != null) {
            delay(450)
            progress.animateTo(1f, tween(750, easing = FastOutSlowInEasing))
            Intro.done = true
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()
        val startSize = with(density) { 134.dp.toPx() }
        val endSize =
            if (Intro.targetSizePx > 0f) Intro.targetSizePx else with(density) { 36.dp.toPx() }
        val startX = (screenW - startSize) / 2f
        val startY = (screenH - startSize) / 2f
        val endX = target?.x ?: startX
        val endY = target?.y ?: startY

        val p = progress.value
        val size = startSize + (endSize - startSize) * p
        val x = startX + (endX - startX) * p
        val y = startY + (endY - startY) * p

        Box(Modifier.fillMaxSize().background(AppBg.copy(alpha = 1f - p)))
        LogoImage(
            Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(with(density) { size.toDp() })
                .clip(RoundedCornerShape(percent = (22 * p).roundToInt()))
        )
    }
}