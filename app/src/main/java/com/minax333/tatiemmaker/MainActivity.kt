package com.minax333.tatiemmaker

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ImageLayer(
    val id: Long,
    val name: String,
    val image: ImageBitmap,
    val width: Int,
    val height: Int
)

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var layers by remember { mutableStateOf(emptyList<ImageLayer>()) }
    var selectedLayerId by remember { mutableStateOf<Long?>(null) }
    val selectedLayer = layers.firstOrNull { it.id == selectedLayerId }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val importedLayers = withContext(Dispatchers.IO) {
                    uris.mapIndexedNotNull { index, uri ->
                        loadPngLayer(context, uri, System.nanoTime() + index)
                    }
                }

                if (importedLayers.isNotEmpty()) {
                    layers = layers + importedLayers
                    selectedLayerId = importedLayers.last().id
                    Toast.makeText(
                        context,
                        "${importedLayers.size}個のPNGを読み込みました",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "PNGを読み込めませんでした",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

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
                Text(
                    text = if (layers.isEmpty()) "PNG素材を読み込んで開始" else "${layers.size}個の素材を読み込み済み",
                    color = Accent,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.22f)
                        .fillMaxHeight()
                        .background(PanelBackground, RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF30333E), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text("素材", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("PNGパーツを追加", color = MutedText, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { importLauncher.launch(arrayOf("image/png")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("＋ PNGを追加", fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("読み込み済み (${layers.size})", color = MutedText, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        layers.forEach { layer ->
                            val isSelected = layer.id == selectedLayerId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedLayerId = layer.id },
                                color = if (isSelected) Color(0xFF3B2932) else Color(0xFF242630),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(Modifier.padding(8.dp)) {
                                    Text(
                                        layer.name,
                                        color = if (isSelected) Color.White else Color(0xFFD5D7E0),
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${layer.width} × ${layer.height}",
                                        color = MutedText,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PanelBackground, RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF30333E), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxHeight(0.84f)
                                .fillMaxWidth(0.78f)
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF666A77), RoundedCornerShape(4.dp))
                        ) {
                            val cell = 18.dp.toPx()
                            val columns = (size.width / cell).toInt() + 1
                            val rows = (size.height / cell).toInt() + 1

                            drawRect(Color(0xFF343741))
                            for (y in 0 until rows) {
                                for (x in 0 until columns) {
                                    if ((x + y) % 2 == 0) {
                                        drawRect(
                                            color = Color(0xFF454854),
                                            topLeft = Offset(x * cell, y * cell),
                                            size = Size(cell, cell)
                                        )
                                    }
                                }
                            }

                            layers.forEach { layer ->
                                val maxWidth = size.width * 0.82f
                                val maxHeight = size.height * 0.82f
                                val scale = minOf(
                                    maxWidth / layer.image.width,
                                    maxHeight / layer.image.height
                                )
                                val imageWidth = (layer.image.width * scale).toInt().coerceAtLeast(1)
                                val imageHeight = (layer.image.height * scale).toInt().coerceAtLeast(1)
                                drawImage(
                                    image = layer.image,
                                    dstOffset = IntOffset(
                                        ((size.width - imageWidth) / 2f).toInt(),
                                        ((size.height - imageHeight) / 2f).toInt()
                                    ),
                                    dstSize = IntSize(imageWidth, imageHeight)
                                )
                            }
                        }

                        if (layers.isEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("キャンバス", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text("左の「PNGを追加」から素材を読み込もう", color = MutedText, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.22f)
                        .fillMaxHeight()
                        .background(PanelBackground, RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF30333E), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text("レイヤー / プロパティ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))

                    if (selectedLayer == null) {
                        Text("素材を選択すると情報が表示されます", color = MutedText, fontSize = 11.sp)
                    } else {
                        Text("選択中の素材", color = MutedText, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            selectedLayer.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("画像サイズ", color = MutedText, fontSize = 10.sp)
                        Text(
                            "${selectedLayer.width} × ${selectedLayer.height} px",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                layers = layers.filterNot { it.id == selectedLayer.id }
                                selectedLayerId = layers.lastOrNull()?.id
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("この素材を削除", fontSize = 11.sp, maxLines = 1)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("レイヤー数", color = MutedText, fontSize = 10.sp)
                    Text("${layers.size}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun loadPngLayer(
    context: android.content.Context,
    uri: Uri,
    id: Long
): ImageLayer? {
    return try {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        val maxDimension = 2048
        var sampleSize = 1
        while (
            bounds.outWidth / sampleSize > maxDimension ||
            bounds.outHeight / sampleSize > maxDimension
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val name = context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "image.png"

        ImageLayer(
            id = id,
            name = name,
            image = bitmap.asImageBitmap(),
            width = bounds.outWidth,
            height = bounds.outHeight
        )
    } catch (_: Exception) {
        null
    }
}
