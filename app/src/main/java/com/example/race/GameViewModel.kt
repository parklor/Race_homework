package com.example.race

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random


class GameViewModel: ViewModel() {
    // 螢幕尺寸狀態
    var screenWidthPx by mutableStateOf(0f)
        private set
    var screenHeightPx by mutableStateOf(0f)
        private set

    // Horse 實例列表 (3匹馬)
    var horses by mutableStateOf(List(3) { index -> Horse(index) })
        private set

    // 遊戲運行狀態
    var gameRunning by mutableStateOf(false)
        private set

    // 新增狀態：記錄贏家的索引 (1-based)，0 表示沒有贏家
    var winnerIndex by mutableStateOf(0)
        private set

    // 圖片尺寸常量 (應與 GameScreen 中的圖片尺寸保持一致)
    private val imageSizePx = 200f // 假設圖片寬度為 200f

    fun setGameSize(w: Float, h: Float) {
        screenWidthPx = w
        screenHeightPx = h
    }

    fun moveCircle(x: Float, y: Float) {
        gameRunning = false

        // 使用 setPositionX/Y 公共方法來修改 private set 的 horseX/Y 屬性
        horses[0].setPositionX(horses[0].horseX + x)
        horses[0].setPositionY(horses[0].horseY + y)

        winnerIndex = 0 // 拖曳時清空贏家狀態
    }

    fun toggleGame() {
        if (gameRunning) {
            
            gameRunning = false
        } else {
            // 準備開始新遊戲：重設狀態和馬匹位置 (符合作業要求)
            winnerIndex = 0 // 清除上一輪贏家

            // 符合作業要求：三匹馬回到起點(x軸均設為0)
            horses.forEach { horse ->
                horse.reset() // Horse.kt 中的 reset 應將 horseX 設為 0
            }

            gameRunning = true

            // 啟動一個協程來處理自動移動和動畫
            viewModelScope.launch {
                // 定義終點線的位置 (螢幕寬度減去馬匹寬度)
                val finishLine = screenWidthPx - imageSizePx

                while (gameRunning) {

                    for (i in horses.indices) {
                        horses[i].HorseRun()

                        // 檢查是否衝線 (螢幕寬度 - 圖片寬度 200px)
                        if (horses[i].horseX >= finishLine) {

                            // 衝線！
                            gameRunning = false // 結束遊戲迴圈
                            winnerIndex = i + 1 // 記錄贏家 (1-based index)

                            horses[i].setPositionX(finishLine)

                            // 立即跳出 for 迴圈，否則下一匹馬可能會在同一幀內獲勝
                            break
                        }
                    }

                    // 如果遊戲還在運行，則繼續動畫
                    if (gameRunning) {
                        delay(100) // 控制動畫速度 (每 100ms 更新一次)
                    }
                }
            }
        }
    }
}