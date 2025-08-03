package com.hutuneko.iron_machinegun;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class SpellbookUtils {
    /**
     * Get the cooldown (in seconds) for the spell at the given index in a scroll.
     * Returns Optional.empty() if index is out of range or data is missing.
     */
    public static Optional<Double> getScrollCooldownSeconds(ItemStack scroll, int index) {
        ISpellContainer container = ISpellContainer.get(scroll);
        if (container == null) return Optional.empty();
        if (index < 0 || index >= container.getMaxSpellCount()) return Optional.empty();
        SpellData data = container.getSpellAtIndex(index);
        if (data == null || data.getSpell() == null) return Optional.empty();
        DefaultConfig cfg = data.getSpell().getDefaultConfig();
        return Optional.of(cfg.cooldownInSeconds);
    }

    /**
     * Get the cooldown (in ticks) for the spell at the given index in a scroll.
     */
    public static Optional<Integer> getScrollCooldownTicks(ItemStack scroll, int index) {
        return getScrollCooldownSeconds(scroll, index)
                .map(sec -> (int) Math.ceil(sec * 20));
    }
}