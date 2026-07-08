package org.zawarka.copperOxidation

import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.MultipleFacing
import org.bukkit.block.data.Orientable
import org.bukkit.block.data.Waterlogged
import org.bukkit.block.data.type.Chest
import org.bukkit.block.data.type.CopperBulb
import org.bukkit.block.data.type.CopperGolemStatue
import org.bukkit.block.data.type.Door
import org.bukkit.block.data.type.TrapDoor
import org.bukkit.entity.CopperGolem
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerInteractAtEntityEvent
import org.bukkit.event.player.PlayerInteractEvent

open class CopperListener219 : CopperListener17() {

    @EventHandler
    open fun onCopperGolemClick(event: PlayerInteractAtEntityEvent) {
        val entity = event.rightClicked as? CopperGolem ?: return
        val player = event.player
        val hand = event.hand
        val item = player.inventory.getItem(hand) ?: return

        if(!isBottle(item)) return

        val state = entity.weatherState

        entity.weatherState = try{
            CopperGolem.CopperWeatherState.entries[state.ordinal + 1]
        }catch(_:Exception){
            return
        }

        if (player.gameMode != GameMode.CREATIVE) {
            item.type = Material.GLASS_BOTTLE
        }
        visualEffects(entity.location)
    }

    @EventHandler(ignoreCancelled = true)
    override fun onCopperClick(event: PlayerInteractEvent) {
        val player = event.player
        val item = event.item ?: return

        val block = event.clickedBlock ?: return

        val next = getNextBlock(event.item, event.clickedBlock) ?: return

        val success =
            when (val data = block.blockData) {
                is CopperGolemStatue ->{
                    copperGolemStatue(block, next, data, player)
                }

                is CopperBulb -> {
                    copperBulb(block, next, data, player)
                }

                else -> {
                    super.onCopperClick(event)
                    return
                }
            }

        successAction(success, player, item, block)
    }

    protected open fun copperGolemStatue(block: Block, next: Material, data: CopperGolemStatue, player: Player): Boolean {
        if (!player.isSneaking) return false

        val newData = next.createBlockData() as? CopperGolemStatue ?: return false
        newData.facing = data.facing
        newData.isWaterlogged = data.isWaterlogged
        newData.copperGolemPose = data.copperGolemPose

        block.blockData = newData
        return true
    }

    private fun copperBulb(block: Block, next: Material, data: CopperBulb, player: Player): Boolean {
        val newData = next.createBlockData() as? CopperBulb ?: return false
        newData.isPowered = data.isPowered
        newData.isLit = data.isLit

        block.blockData = newData
        return true
    }

}