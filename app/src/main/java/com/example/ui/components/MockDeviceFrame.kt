package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Battery5Bar
import androidx.compose.material.icons.rounded.NetworkCell
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MockDeviceFrame(
    islandContent: @Composable () -> Unit,
    islandYOffsetDp: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Elegant phone frame simulating a premium bezel-less screen
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07090E)) // Extreme dark cosmic blue outer space background
            .padding(8.dp)
            .border(4.dp, Color(0xFF1E222B), RoundedCornerShape(40.dp)) // Phone metal bezel frame
            .clip(RoundedCornerShape(40.dp))
    ) {
        // Phone Wallpaper Screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Deep dark background gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F121C),
                                Color(0xFF08090D),
                                Color(0xFF130F22)
                            )
                        )
                    )
                    // Decorative ambient light sphere at top-center behind island
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x2221F3FF),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, 80.dp.toPx()),
                            radius = 240.dp.toPx()
                        ),
                        center = Offset(size.width / 2f, 80.dp.toPx()),
                        radius = 240.dp.toPx()
                    )
                }
        ) {
            // Status bar row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Time & Carrier info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "9:41",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LTE",
                        color = Color(0xFF707580),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Right: Wifi, Signal, Battery Icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellular4Bar,
                        contentDescription = "Signal strength",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Wi-Fi status",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Battery5Bar,
                        contentDescription = "Battery level",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Body Content (The dashboard controller)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 44.dp)
            ) {
                content()
            }

            // Floating Dynamic Island overlay (positioned over the screen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = islandYOffsetDp.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                islandContent()
            }
        }
    }
}
