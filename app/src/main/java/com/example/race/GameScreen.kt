package com.example.race

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GameScreen(
    authorName: String, // 符合作業要求，接收作者姓名
    gameViewModel: GameViewModel = viewModel()
) {

    val imageResources = listOf(
        R.drawable.horse0,
        R.drawable.horse1,
        R.drawable.horse2,
        R.drawable.horse3
    )

    // 載入圖片列表
    val imageBitmaps = imageResources.map { ImageBitmap.imageResource(it) }


    // 2. 獲取 ViewModel 狀態
    val horses = gameViewModel.horses // 獲取馬匹列表
    val isRunning = gameViewModel.gameRunning
    val winnerIndex = gameViewModel.winnerIndex // 獲取贏家索引 (1, 2, 3 或 0)

    // 圖片繪製尺寸 (必須與 GameViewModel 中的 imageSizePx 保持一致)
    val imageSize = 200f
    val imageIntSize = imageSize.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF81C784)), // 綠色草地背景
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // =======================================================
        // 標題 (符合作業要求：修改成「賽馬遊戲(作者：您的姓名)。」)
        Text(
            text = "賽馬遊戲(作者：$authorName)。",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        // =======================================================

        // Canvas 畫布
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // 佔據剩餘空間
                .background(Color(0xFFBCAAA4)) // 跑道底色
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    // 拖曳功能 (僅測試用，移動第一匹馬)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            // 拖曳時不應該讓馬匹移動超過螢幕範圍，這裡僅傳遞位移量
                            change.consume()
                            gameViewModel.moveCircle(dragAmount.x, dragAmount.y)
                        }
                    }
            ) {
                // 跑道高度計算 (將三匹馬平均分佈)
                val totalVerticalSpace = size.height
                val trackHeight = totalVerticalSpace / horses.size
                val verticalOffset = (trackHeight - imageSize) / 2 // 垂直居中馬匹

                // ----------------------------------------------------
                // 繪製馬匹、跑道分隔線
                for (i in horses.indices) {
                    val horse = horses[i]

                    val horseY = i * trackHeight + verticalOffset
                    val imageIndex = (horse.horseX / 10f % 3 + 1).toInt().coerceIn(1, 3) // 模擬動畫幀 1, 2, 3
                    val currentImageBitmap = imageBitmaps[imageIndex]

                    // 繪製圖片
                    drawImage(
                        image = currentImageBitmap,
                        // 將 Float 轉換為 IntOffset，可能會造成繪製抖動
                        // 這是 Compose Canvas 繪製圖片時的限制
                        dstOffset = IntOffset(horse.horseX.toInt(), horseY.toInt()),
                        dstSize = IntSize(imageIntSize, imageIntSize)
                    )

                    // 繪製跑道分隔線 (在每匹馬的跑道底部)
                    if (i < horses.size - 1) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.5f),
                            start = Offset(0f, (i + 1) * trackHeight),
                            end = Offset(size.width, (i + 1) * trackHeight),
                            strokeWidth = 5f
                        )
                    }
                }

                // 繪製終點線 (在螢幕右側 200px 處)
                val finishLineX = gameViewModel.screenWidthPx - imageSize
                drawLine(
                    color = Color.Red,
                    start = Offset(finishLineX, 0f),
                    end = Offset(finishLineX, size.height),
                    strokeWidth = 10f
                )
                // ----------------------------------------------------
            }

            // =======================================================
            // 獲勝文字顯示 (符合作業要求：如果有一匹先抵達終點，會有文字顯示：「第x馬獲勝」)
            if (winnerIndex > 0) {
                Text(
                    text = "恭喜！第 $winnerIndex 號馬獲勝！",
                    color = Color.Red,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center) // 居中顯示
                        .background(Color.White.copy(alpha = 0.8f))
                        .padding(24.dp)
                )
            }
            // =======================================================
        }

        // 按鈕 (遊戲開始/停止)
        Button(
            onClick = { gameViewModel.toggleGame() },
            enabled = !isRunning,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                when {
                    isRunning -> "比賽進行中..."
                    winnerIndex > 0 -> "已結束，按此重設比賽"
                    else -> "開始比賽 (3 匹馬)"
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
fun GameScreenPreview() {
    // 預覽時使用一個虛擬的 GameViewModel
    GameScreen(
        authorName = "預覽作者",
        gameViewModel = viewModel()
    )
}