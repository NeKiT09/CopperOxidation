package org.zawarka.copperOxidation

import org.bukkit.event.Listener

open class CopperOxidation219 : CopperOxidation17() {

    override fun listener(): Listener {
        return CopperListener219()
    }
}
