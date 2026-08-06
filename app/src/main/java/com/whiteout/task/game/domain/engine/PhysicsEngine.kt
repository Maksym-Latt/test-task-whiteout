package com.whiteout.task.game.domain.engine

import com.whiteout.task.game.domain.model.BlockItem
import com.whiteout.task.game.domain.model.BlockType
import javax.inject.Inject

data class PhysicsUpdateResult(
    val updatedItems: List<BlockItem>, val missedGoodBlock: Boolean
)

class PhysicsEngine @Inject constructor() {

    fun update(items: List<BlockItem>): PhysicsUpdateResult {
        var missedGoodBlock = false
        val nextItems = mutableListOf<BlockItem>()

        for (item in items) {
            if (item.isClicked) {
                nextItems.add(item)
                continue
            }

            val newX = item.x + item.vx
            val newRot = (item.rotation + 2f) % 360f

            if (newX >= 1.0f) {
                if (item.type == BlockType.GOOD || item.type == BlockType.RARE) {
                    missedGoodBlock = true
                }
            } else {
                nextItems.add(item.copy(x = newX, rotation = newRot))
            }
        }

        return PhysicsUpdateResult(
            updatedItems = nextItems, missedGoodBlock = missedGoodBlock
        )
    }
}
