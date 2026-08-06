package com.whiteout.task.game.domain.engine

import com.whiteout.task.R
import com.whiteout.task.game.domain.model.BlockItem
import com.whiteout.task.game.domain.model.BlockType
import javax.inject.Inject
import kotlin.random.Random

class BlockFactory @Inject constructor() {

    private val baseSpeed = 0.006f

    private val goodImageResIds = listOf(
        R.drawable.item_good_1, R.drawable.item_good_2, R.drawable.item_good_3
    )
    private val rareImageResIds = listOf(
        R.drawable.item_super_1, R.drawable.item_super_2
    )
    private val badImageResIds = listOf(
        R.drawable.item_bad_1, R.drawable.item_bad_2
    )

    fun createBlock(existingItems: List<BlockItem>): BlockItem {
        val (type, resId) = resolveTypeAndImage(existingItems)

        val paddingY = 0.1f
        val availableHeightRange = 0.8f
        val randomY = paddingY + Random.nextFloat() * availableHeightRange

        return BlockItem(
            id = System.nanoTime(),
            type = type,
            imageRes = resId,
            x = 0f,
            y = randomY,
            vx = baseSpeed + Random.nextFloat() * 0.005f,
            vy = 0f
        )
    }

    private fun resolveTypeAndImage(existingItems: List<BlockItem>): Pair<BlockType, Int> {
        val badCount = existingItems.count { it.type == BlockType.BAD }
        val badRatio = if (existingItems.isEmpty()) 0f else badCount.toFloat() / existingItems.size

        val r = Random.nextFloat()

        return when {
            r < 0.15f -> BlockType.RARE to rareImageResIds.random()
            r < 0.40f -> resolveTypeWhenMediumRoll(badRatio)
            else -> BlockType.GOOD to goodImageResIds.random()
        }
    }

    private fun resolveTypeWhenMediumRoll(badRatio: Float): Pair<BlockType, Int> {
        return if (badRatio < 0.55f) {
            BlockType.BAD to badImageResIds.random()
        } else if (Random.nextFloat() < 0.2f) {
            BlockType.RARE to rareImageResIds.random()
        } else {
            BlockType.GOOD to goodImageResIds.random()
        }
    }
}
