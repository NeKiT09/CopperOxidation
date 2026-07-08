package org.zawarka.copperOxidation

import io.papermc.paper.world.WeatheringCopperState
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.type.CopperGolemStatue
import org.bukkit.entity.CopperGolem
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerInteractAtEntityEvent

class CopperListenerPaper219 : CopperListener219() {

    @EventHandler
    override fun onCopperGolemClick(event: PlayerInteractAtEntityEvent) {
        val entity = event.rightClicked as? CopperGolem ?: return
        val player = event.player
        val hand = event.hand
        val item = player.inventory.getItem(hand)

        if(!isBottle(item)) return

        val state = entity.weatheringState

        entity.weatheringState = try{
            WeatheringCopperState.entries[state.ordinal + 1]
        }catch(_:Exception){
            return
        }

        if (player.gameMode != GameMode.CREATIVE) {
            item.type = Material.GLASS_BOTTLE
        }
        visualEffects(entity.location)
    }

    override fun copperGolemStatue(block: Block, next: Material, data: CopperGolemStatue, player: Player): Boolean {
        if (!player.isSneaking) return false

        val newData = next.createBlockData() as? CopperGolemStatue ?: return false
        newData.facing = data.facing
        newData.isWaterlogged = data.isWaterlogged
        newData.copperGolemPose = data.copperGolemPose

        block.blockData = newData
        return true
    }
}