package com.hutuneko.iron_machinegun.gui;

import com.hutuneko.iron_machinegun.ModMenus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ScrollstockMenu extends AbstractContainerMenu {

    public ScrollstockMenu(int id, Inventory playerInv, ItemStack stack) {
        super(ModMenus.SCROLLSTOCK_MENU.get(), id);
        IItemHandler inv = stack.getCapability(ForgeCapabilities.ITEM_HANDLER)
                .orElseThrow(() -> new IllegalStateException("Missing ITEM_HANDLER capability"));

        // バックパック内部スロット (x=80,y=20)
        this.addSlot(new SlotItemHandler(inv, 0, 80, 20));

        // プレイヤーインベントリ
        layoutPlayerSlots(playerInv, 8, 50);
    }

    private void layoutPlayerSlots(Inventory playerInv, int leftCol, int topRow) {
        // メインインベントリ
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9,
                        leftCol + col * 18, topRow + row * 18));
            }
        }
        // ホットバー
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col,
                    leftCol + col * 18, topRow + 58));
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(stackInSlot, 1, this.slots.size(), true))
                    return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(stackInSlot, 0, 1, false))
                    return ItemStack.EMPTY;
            }
            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }
}
