package com.example.race

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels // 引入 viewModels 屬性委託
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
// import androidx.lifecycle.ViewModelProvider // 移除：改用 viewModels()
import androidx.window.layout.WindowMetricsCalculator
import com.example.race.ui.theme.RaceTheme

class MainActivity : ComponentActivity() {

    // 1. 實例化 GameViewModel (使用 viewModels() 屬性委託，更現代且推薦)
    // viewModels() 會自動使用 ViewModelProvider
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 強制設定為橫式螢幕 (Landscape)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        // 取得 Insets Controller 來控制狀態列和導覽列的隱藏
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

        // 隱藏上方狀態列 (Status Bars)
        windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())

        // ----------------------------------------------------
        // 2. 獲取螢幕寬度和高度

        val windowMetricsCalculator = WindowMetricsCalculator.getOrCreate()
        val currentWindowMetrics = windowMetricsCalculator.computeCurrentWindowMetrics(this)
        val bounds = currentWindowMetrics.bounds

        val screenWidthPx = bounds.width().toFloat()
        val screenHeightPx = bounds.height().toFloat()

        // 3. 將尺寸傳遞給 GameViewModel
        gameViewModel.setGameSize(screenWidthPx, screenHeightPx)

        // ----------------------------------------------------

        setContent {
            RaceTheme {
                // 隱藏下方導覽列 (Navigation Bars)
                windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())

                GameScreen(
                    authorName = "羅婉薰", // 傳遞作者姓名 (請替換為您的真實姓名)
                    gameViewModel = gameViewModel // 傳遞 GameViewModel 實例
                )
            }
        }
    }
}