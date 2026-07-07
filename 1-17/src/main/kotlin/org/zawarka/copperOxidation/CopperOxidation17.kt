package org.zawarka.copperOxidation

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

open class CopperOxidation17 : JavaPlugin() {

    override fun onEnable() {
        Bukkit.getPluginManager().registerEvents(listener(), this)
        CopperOxidationUtils.FRESH_COPPER.addAll(copperList())
    }

    override fun onDisable() {}

    protected open fun copperList() : MutableSet<Material>{
        return mutableSetOf()
    }

    protected open fun listener() : Listener{
        return CopperListener17()
    }
}
