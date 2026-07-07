package org.zawarka.copperOxidation

import org.bukkit.event.Listener

class CopperOxidationPaper219 : CopperOxidation219() {

    override fun listener(): Listener {
        return CopperListenerPaper219()
    }
}
