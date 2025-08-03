package com.hutuneko.iron_machinegun.item;

import com.hutuneko.iron_machinegun.gui.ScrollstockInventoryHandlerFactory;
import com.hutuneko.iron_machinegun.gui.ScrollstockMenu;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class ItemScrollstock extends Item implements MenuProvider {
    private static final String NBT_OVERRIDE_MODE = "OverrideMode";
    private static final String NBT_SPELL_COUNT = "SpellCount";
    private static final String NBT_LAST_CAST_TICK = "LastCastTick";

    public ItemScrollstock(Properties properties) {
        super(properties.stacksTo(1));
    }

    // Helper methods for NBT state
    private boolean isOverrideMode(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getBoolean(NBT_OVERRIDE_MODE);
    }

    private void setOverrideMode(ItemStack stack, boolean value) {
        stack.getOrCreateTag().putBoolean(NBT_OVERRIDE_MODE, value);
    }

    private int getSpellCount(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getInt(NBT_SPELL_COUNT);
    }

    private void setSpellCount(ItemStack stack, int count) {
        stack.getOrCreateTag().putInt(NBT_SPELL_COUNT, count);
    }

    private long getLastCastTick(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getLong(NBT_LAST_CAST_TICK);
    }

    private void setLastCastTick(ItemStack stack, long tick) {
        stack.getOrCreateTag().putLong(NBT_LAST_CAST_TICK, tick);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new ScrollstockInventoryHandlerFactory(stack);
    }

    // Toggle override mode with right-click
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level world, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!world.isClientSide() && player instanceof ServerPlayer server) {
                NetworkHooks.openScreen(server, this, buf -> buf.writeItem(stack));
            }
        } else {
            // Toggle override mode
            if (!world.isClientSide()) {
                boolean newMode = !isOverrideMode(stack);
                setOverrideMode(stack, newMode);
                // Optionally notify the player
                player.displayClientMessage(
                        Component.literal(newMode ? "Override Mode ON" : "Override Mode OFF"),
                        true
                );
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, Level world, net.minecraft.world.entity.@NotNull Entity entity, int slot, boolean isSelected) {
        if (world.isClientSide) return;
        if (!(entity instanceof ServerPlayer serverPlayer)) return;

        boolean inMainHand = serverPlayer.getMainHandItem() == stack;
        boolean inOffHand = serverPlayer.getOffhandItem() == stack;
        if (!(inMainHand || inOffHand)) return;

        Optional<IItemHandler> cap = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve();
        if (cap.isEmpty()) return;
        IItemHandler inv = cap.get();
        ItemStack scrollStack = inv.getStackInSlot(0);
        if (scrollStack.isEmpty()) return;

        ItemStack scroll = scrollStack.copy();
        ISpellContainer container = ISpellContainer.get(scroll);
        if (container == null) return;

        SpellData data = container.getSpellAtIndex(0);
        AbstractSpell spell = data.getSpell();
        if (spell == null) return;

        int count = getSpellCount(stack);
        boolean overrideMode = isOverrideMode(stack);

        // Get cooldown from config
        double cooldownSeconds = spell.getDefaultConfig().cooldownInSeconds;
        int cooldownTicks = (int)Math.ceil(cooldownSeconds * 20);

        long lastCastTick = getLastCastTick(stack);
        long currentTick = world.getGameTime();

        if (overrideMode) {
            if (count > 0) {
                spell.castSpell(world, data.getLevel(), serverPlayer, CastSource.SCROLL, true);
                setSpellCount(stack, count - 1);
                serverPlayer.displayClientMessage(Component.literal(count + "発"),true);
            }
        } else {
            if (currentTick - lastCastTick >= cooldownTicks) {
                if (count <= scrollStack.getCount()) {
                    setSpellCount(stack, count + 1);
                    setLastCastTick(stack, currentTick);
                    serverPlayer.displayClientMessage(Component.literal(count + "発"), true);
                }
            }
        }
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable(this.getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory inv, Player player) {
        return new ScrollstockMenu(windowId, inv, player.getItemInHand(InteractionHand.MAIN_HAND));
    }
}