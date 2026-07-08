package org.zawarka.copperOxidation

import org.bukkit.Material
import org.zawarka.copperOxidation.CopperOxidationUtils.FRESH_COPPER

enum class CopperOxidationState(val prefix: String) {
    FRESH(""),
    EXPOSED("EXPOSED_"),
    WEATHERED("WEATHERED_"),
    OXIDIZED("OXIDIZED_");

    /** Возвращает следующую стадию или null, если это финальная */
    fun next(): CopperOxidationState? = values().getOrNull(ordinal + 1)
}

object CopperOxidationUtils {

    // Все "свежие" медные блоки (без префиксов окисления)
    val FRESH_COPPER = mutableSetOf(
        "COPPER_BLOCK", "CUT_COPPER", "CUT_COPPER_STAIRS",
        "CUT_COPPER_SLAB", "CHISELED_COPPER", "COPPER_GRATE",
        "COPPER_BULB", "COPPER_DOOR", "COPPER_TRAPDOOR", "COPPER_CHAIN",
        "COPPER_LANTERN", "COPPER_CHEST", "COPPER_GOLEM_STATUE", "COPPER_BARS"
    )

}

// ═══════════════════════════════════════════════════════
// EXTENSION-ФУНКЦИИ
// ═══════════════════════════════════════════════════════

/** Получить текущую стадию окисления материала */
fun Material.getOxidationState(): CopperOxidationState? {
    if (this.name.startsWith("WAXED_")) return null
    return when {
        this.name in FRESH_COPPER -> CopperOxidationState.FRESH
        this.name.startsWith(CopperOxidationState.EXPOSED.prefix) -> CopperOxidationState.EXPOSED
        this.name.startsWith(CopperOxidationState.WEATHERED.prefix) -> CopperOxidationState.WEATHERED
        this.name.startsWith(CopperOxidationState.OXIDIZED.prefix) -> CopperOxidationState.OXIDIZED
        else -> null
    }
}

/** Получить базовый тип меди (без учёта стадии окисления) */
fun Material.getBaseCopperType(): Material? {
    val state = getOxidationState() ?: return null
    val coreName = if (state == CopperOxidationState.FRESH) this.name else this.name.removePrefix(state.prefix)
    // EXPOSED_COPPER → "COPPER" → нужно вернуть COPPER_BLOCK
    val fixedName = if (coreName == "COPPER") "COPPER_BLOCK" else coreName
    return Material.values().firstOrNull { it.name == fixedName }
}

/** Получить строго следующую стадию окисления (+1) */
fun Material.getNextOxidationStage(): Material? {
    val base = getBaseCopperType() ?: return null
    val currentState = getOxidationState() ?: return null
    val nextState = currentState.next() ?: return null

    // Собираем корректное имя для следующей стадии
    val targetName = if (nextState == CopperOxidationState.FRESH) {
        if (base == Material.COPPER_BLOCK) "COPPER_BLOCK" else base.name
    } else {
        if (base == Material.COPPER_BLOCK) "${nextState.prefix}COPPER"
        else "${nextState.prefix}${base.name}"
    }

    return Material.values().firstOrNull { it.name == targetName }
}

/** Проверка: окисляемая ли это медь */
fun Material.isOxidizableCopper(): Boolean = getOxidationState() != null

