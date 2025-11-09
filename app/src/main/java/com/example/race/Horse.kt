package com.example.race

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

class Horse(
    private val index: Int,
) {
    // 賽馬在 X 軸上的位置。Setter 仍保持 private，外部通過 setPositionX 訪問
    var horseX by mutableStateOf(0f)
        private set

    // 賽馬在 Y 軸上的位置。Setter 仍保持 private
    var horseY by mutableStateOf(0f)
        private set

    val name: String = "第${index + 1}號馬"

    fun reset() {
        horseX = 0f
    }

    fun HorseRun() {
        horseX += Random.Default.nextFloat() * 15f + 10f
    }

    fun setPositionX(x: Float) {
        horseX = x
    }

    fun setPositionY(y: Float) {
        horseY = y
    }
}