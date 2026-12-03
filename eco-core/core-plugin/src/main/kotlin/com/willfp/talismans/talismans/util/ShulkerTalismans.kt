package com.willfp.talismans.talismans.util

import com.willfp.talismans.talismans.util.TalismanUtils.convert
import org.bukkit.Tag
import org.bukkit.block.ShulkerBox
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta

/**
 * If this item is a shulker box holding a talisman.
 *
 * @receiver The item.
 * @return If it holds a talisman.
 */
fun ItemStack.holdsTalisman(): Boolean {
    val meta = if (Tag.SHULKER_BOXES.isTagged(type)) itemMeta as? BlockStateMeta else null
    if (meta == null || !meta.hasBlockState()) {
        return false
    }

    val shulkerBox = meta.blockState as? ShulkerBox
    return shulkerBox != null && shulkerBox.inventory.contents.any { item ->
        convert(item)
        TalismanChecks.getTalismanOnItem(item) != null
    }
}
