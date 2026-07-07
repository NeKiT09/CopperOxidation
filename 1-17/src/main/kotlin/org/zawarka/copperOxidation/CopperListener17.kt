package org.zawarka.copperOxidation

import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Bisected
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.MultipleFacing
import org.bukkit.block.data.Orientable
import org.bukkit.block.data.Waterlogged
import org.bukkit.block.data.type.Chest
import org.bukkit.block.data.type.Door
import org.bukkit.block.data.type.TrapDoor
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.PotionMeta


open class CopperListener17 : Listener {


    protected fun getNextBlock(item: ItemStack?, clicked: Block?) : Material? {
        val item = item ?: return null
        if(!isBottle(item)) return null

        val block = clicked ?: return null
        if (!block.type.isOxidizableCopper()) return null

        return block.type.getNextOxidationStage()
    }

    protected fun successAction(success: Boolean, player: Player, item: ItemStack, block: Block) {
        if (success) {
            if (player.gameMode != GameMode.CREATIVE) {
                item.type = Material.GLASS_BOTTLE
            }

            visualEffects(block)
        }
    }

    @EventHandler(ignoreCancelled = true)
    open fun onCopperClick(event: PlayerInteractEvent) {
        val player = event.player
        val item = event.item ?: return

        val block = event.clickedBlock ?: return

        val next = getNextBlock(event.item, event.clickedBlock) ?: return

        val success =
            when (val data = block.blockData) {
                is Chest ->{
                    chest(block, next, data, player)
                }

                is Door -> {
                    door(block, next, data, player)
                }

                is TrapDoor -> {
                    copperTrapdoor(block, next, data, player)
                }

                is MultipleFacing -> {
                    copperBars(block, next, data, player)
                }

                is Orientable ->{
                    copperChain(block, next, data, player)
                }

                is Waterlogged -> {
                    copperGrate(block, next, data, player)
                }

                else -> {
                    simpleBlock(block, next)
                }
            }

        successAction(success, player, item, block)
    }

    fun isBottle(item: ItemStack?) : Boolean {
        item ?: return false

        if (item.type != Material.POTION) return false

        val meta = item.itemMeta as? PotionMeta ?: return false

        return meta.customEffects.isEmpty()
    }

    private fun chest(block: Block, next: Material, data: Chest, player: Player): Boolean {
        if (!player.isSneaking) return false

        val oldChest = block.state as? org.bukkit.block.Chest ?: return false
        val savedContents = oldChest.blockInventory.contents.map { it?.clone() }.toTypedArray()
        val oldCustomName = oldChest.customName
        val oldLock = oldChest.lock
        val oldLootTable = oldChest.lootTable
        val oldSeed = oldChest.seed

        val newData = next.createBlockData() as? Chest ?: return false
        newData.facing = data.facing
        newData.type = data.type
        newData.isWaterlogged = data.isWaterlogged

        block.blockData = newData

        val newChest = block.state as? org.bukkit.block.Chest ?: return false
        newChest.blockInventory.contents = savedContents

        oldCustomName?.let { newChest.customName = it }
        newChest.setLock(oldLock)

        newChest.lootTable = oldLootTable
        newChest.seed = oldSeed


        return true
    }

    private fun door(block: Block, next: Material, data: Door, player: Player): Boolean {
        if (!player.isSneaking) return false

        // 1. Создаём BlockData для нового материала и безопасно приводим к Door
        val newData = next.createBlockData() as? Door ?: return false

        // 2. Копируем ВСЕ свойства двери (состояние не сбросится)
        newData.half = data.half
        newData.facing = data.facing
        newData.isOpen = data.isOpen
        newData.hinge = data.hinge
        newData.isPowered = data.isPowered

        // 3. Применяем к текущему блоку
        block.blockData = newData

        // 4. Находим вторую половину двери
        val otherFace = if (data.half == Bisected.Half.BOTTOM) BlockFace.UP else BlockFace.DOWN
        val otherBlock = block.getRelative(otherFace)

        // 5. Клонируем данные для второй половины и меняем только `half`
        val otherNewData = newData.clone() as Door
        otherNewData.half = if (data.half == Bisected.Half.BOTTOM) Bisected.Half.TOP else Bisected.Half.BOTTOM
        otherBlock.blockData = otherNewData

        return true
    }

    private fun copperTrapdoor(block: Block, next: Material, data: TrapDoor, player: Player): Boolean {
        if (!player.isSneaking) return false

        val newData = next.createBlockData() as? TrapDoor ?: return false
        newData.half = data.half
        newData.facing = data.facing
        newData.isOpen = data.isOpen
        newData.isPowered = data.isPowered
        newData.isWaterlogged = data.isWaterlogged

        block.blockData = newData
        return true
    }

    private fun copperGrate(block: Block, next: Material, data: Waterlogged, player: Player): Boolean {
        val newData = next.createBlockData() as? Waterlogged ?: return false
        newData.isWaterlogged = data.isWaterlogged

        block.blockData = newData
        return true
    }

    private fun copperBars(block: Block, next: Material, data: MultipleFacing, player: Player): Boolean {
        val newData = next.createBlockData() as? MultipleFacing ?: return false

        // Копируем соединения по 4 горизонтам
        listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST).forEach { face ->
            newData.setFace(face, data.hasFace(face))
        }

        // Копируем состояние воды
        if (data is Waterlogged && newData is Waterlogged) newData.isWaterlogged = data.isWaterlogged

        block.blockData = newData
        return true
    }

    private fun copperChain(block: Block, next: Material, data: Orientable, player: Player): Boolean {
        val newData = next.createBlockData() as? Orientable ?: return false

        // 🔑 Копируем ось (X, Y, Z) — цепь сохранит ориентацию
        newData.axis = data.axis

        // 💧 Копируем состояние воды (цепи могут быть погружены)
        if (data is Waterlogged && newData is Waterlogged) {
            newData.isWaterlogged = data.isWaterlogged
        }

        block.blockData = newData
        return true
    }

    fun simpleBlock(block: Block, next: Material) : Boolean {
        block.type = next

        return true
    }

    fun visualEffects(block: Block){
        visualEffects(block.location.add(0.5, 0.5, 0.5))
    }

    fun visualEffects(location: Location){
        val world = location.world

        val location = location.clone()

        world?.playSound(location, Sound.ITEM_AXE_WAX_OFF, SoundCategory.BLOCKS, 0.6f, 1.2f)
        world?.spawnParticle(Particle.WAX_OFF, location, 10, 0.4, 0.4, 0.4, 0.1)
    }
}