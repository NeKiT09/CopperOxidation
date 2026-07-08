package org.zawarka.copperOxidation

import org.bstats.bukkit.Metrics
import org.bstats.charts.CustomChart
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin


open class CopperOxidation17 : JavaPlugin() {

    override fun onEnable() {
        Bukkit.getPluginManager().registerEvents(listener(), this)

        val pluginId = 32470
        val metrics = Metrics(this, pluginId)
    }

    override fun onDisable() {}

    protected open fun listener() : Listener{
        return CopperListener17()
    }
}
