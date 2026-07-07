package org.zawarka.copperOxidation

import org.bukkit.Material

open class CopperOxidation21 : CopperOxidation17() {

    override fun copperList() : MutableSet<Material> {
        return super.copperList().apply {
            addAll(setOf(
                    Material.CHISELED_COPPER, Material.COPPER_GRATE,
                    Material.COPPER_BULB, Material.COPPER_DOOR, Material.COPPER_TRAPDOOR
                )
            )
        }
    }
}
