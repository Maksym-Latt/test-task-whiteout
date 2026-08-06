package com.whiteout.task.game.domain.model

data class BlockItem(
    val id: Long,
    val type: BlockType,
    val imageRes: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val rotation: Float = 0f,
    val isClicked: Boolean = false
)
