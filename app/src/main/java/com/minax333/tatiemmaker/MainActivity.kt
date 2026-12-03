package com.minax333.tatiemmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YukkuriMakerTheme {
                EditorHome()
            }
        }
    }
}

private val AppBackground = Color(0xFF101116)
private val PanelBackground = Color(0xFF1A1C24)
private val Accent = Color(0xFFFF727F)
private val MutedText = Color(0xFF9A9EAC)

@Composable
private fun YukkuriMakerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            secondary = Color(0xFF8E9BFF),
            background = AppBackground,
            surface = PanelBackground
        ),
        content = content
    )
}

@Composable
private fun EditorHome() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Yukkuri Maker",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.width(14.dp))
                Text("立ち絵エディター", color = MutedText, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("新規プロジェクト", color = Accent, fontSize = 13.sp)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EditorPanel(
                    title = "素材",
                    subtitle = "PNGパーツを追加",
                    modifier = Modifier.weight(0.22f).fillMaxHeight()
                )

                Column(
                    modifier = Modifier.weight(0.56f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PanelBackground, RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF30333E), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Checkerboard(
                            modifier = Modifier
                                .fillMaxHeight(0.82f)
                                .fillMaxWidth(0.56f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("キャンバス", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text("PNGパーツを追加して制作開始", color = MutedText, fontSize = 12.sp)
                        }
                    }
                }

                EditorPanel(
                    title = "レイヤー / プロパティ",
                    subtitle = "素材を追加するとここに表示されます",
                    modifier = Modifier.weight(0.22f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun EditorPanel(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PanelBackground, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF30333E), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = MutedText, fontSize = 11.sp)
    }
}

@Composable
private fun Checkerboard(modifier: Modifier = Modifier) {
    val light = Color(0xFF454854)
    val dark = Color(0xFF343741)
    Canvas(
        modifier = modifier
            .background(dark, RoundedCornerShape(4.dp))
            .border(1.dp, Color(0xFF666A77), RoundedCornerShape(4.dp))
    ) {
        val cell = 18.dp.toPx()
        val columns = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        for (y in 0 until rows) {
            for (x in 0 until columns) {
                if ((x + y) % 2 == 0) {
                    drawRect(
                        color = light,
                        topLeft = Offset(x * cell, y * cell),
                        size = androidx.compose.ui.geometry.Size(cell, cell)
                    )
                }
            }
        }
    }
}
