package com.hutuneko.iron_machinegun.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.items.ItemStackHandler;

public class ScrollstockInventory extends ItemStackHandler {
    private static final int SLOTS = 1;

    public ScrollstockInventory() {
        super(SLOTS);
    }

    /** NBT から復帰 */
    @Override
    public void deserializeNBT(CompoundTag nbt) {
        super.deserializeNBT(nbt.getCompound("inv"));
    }

    /** NBT に保存 */
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("inv", super.serializeNBT());
        return tag;
    }
}