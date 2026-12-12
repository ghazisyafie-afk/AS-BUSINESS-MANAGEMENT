package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AsBlackDeep
import com.example.ui.theme.AsBlackPanelDark
import com.example.ui.theme.AsRadialMid
import com.example.ui.theme.AsRadialTop

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AsBlackDeep)
    ) {
        // Replicates QR Menu AS: radial-gradient(ellipse at 50% -12%, #65101f 0%, #2a0c14 23%, #111115 53%, #09090b 78%)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width > 0f && size.height > 0f) {
                val center = Offset(size.width * 0.5f, -size.height * 0.06f)
                val radius = (size.maxDimension * 0.86f).coerceAtLeast(1f)
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to AsRadialTop,
                            0.23f to AsRadialMid,
                            0.53f to AsBlackPanelDark,
                            0.78f to AsBlackDeep,
                            1.00f to Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    )
                )
            }
        }
        content()
    }
}
