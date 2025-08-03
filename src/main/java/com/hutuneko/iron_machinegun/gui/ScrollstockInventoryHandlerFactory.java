package com.hutuneko.iron_machinegun.gui;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ScrollstockInventoryHandlerFactory implements ICapabilityProvider, net.minecraftforge.common.util.INBTSerializable<CompoundTag> {
    private final ScrollstockInventory inventory;
    private final LazyOptional<IItemHandler> handler;

    public ScrollstockInventoryHandlerFactory(ItemStack stack) {
        this.inventory = new ScrollstockInventory();
        if (stack.hasTag() && Objects.requireNonNull(stack.getTag()).contains("inv")) {
            inventory.deserializeNBT(stack.getTag());
        }
        this.handler = LazyOptional.of(() -> inventory);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return handler.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return inventory.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        inventory.deserializeNBT(nbt);
    }
}
