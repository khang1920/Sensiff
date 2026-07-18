package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.SettingsEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FFPerformanceScreen(
    settings: SettingsEntity,
    onToggleSmoothness: (Boolean) -> Unit,
    onUpdateSensitivity: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var isOptimizing by remember { mutableStateOf(false) }

    val neonGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF6200EE), Color(0xFF03DAC6))
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Color(0xFF0B0E14)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("FF PERFORMANCE BOOSTER", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFF3700B3), thickness = 2.dp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Smooth Display (120Hz)", color = Color.White)
                        Switch(
                            checked = settings.isSmoothEnabled,
                            onCheckedChange = onToggleSmoothness,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF03DAC6))
                        )
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sensitivity: ${settings.sensitivity.toInt()}", color = Color.White)
                    Slider(
                        value = settings.sensitivity,
                        onValueChange = onUpdateSensitivity,
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF6200EE), activeTrackColor = Color(0xFF6200EE))
                    )
                }
            }
        }
        item {
            Button(
                onClick = {
                    scope.launch {
                        isOptimizing = true
                        delay(2000)
                        isOptimizing = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
            ) {
                if (isOptimizing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RUN SYSTEM OPTIMIZATION")
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("About Team", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Member: Dev Team", color = Color.Gray)
                    Text("Email: pro-dev@gmail.com", color = Color.Gray)
                    Text("Web: ff-booster.io", color = Color.Gray)
                }
            }
        }
    }
}
