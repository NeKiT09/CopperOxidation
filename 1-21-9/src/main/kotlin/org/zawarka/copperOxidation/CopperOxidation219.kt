package org.zawarka.copperOxidation

import org.bukkit.Material
import org.bukkit.event.Listener

open class CopperOxidation219 : CopperOxidation21() {
    override fun copperList(): MutableSet<Material> {
        return super.copperList().apply {
            addAll(setOf(
                    Material.COPPER_CHAIN,
                    Material.COPPER_LANTERN, Material.COPPER_CHEST, Material.COPPER_GOLEM_STATUE, Material.COPPER_BARS
                )
            )
        }
    }

    override fun listener(): Listener {
        return CopperListener219()
    }
}
