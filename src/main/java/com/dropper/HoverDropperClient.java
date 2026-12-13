package com.dropper;

import com.dropper.mixin.AbstractContainerScreenAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

public class HoverDropperClient implements ClientModInitializer {

    /** true = el mod esta activo. Empieza apagado por seguridad. */
    private static boolean enabled = false;
    /** false = suelta solo el stack bajo el cursor; true = al primer toque suelta TODO el inventario. */
    private static boolean dropAll = false;

    private static KeyMapping toggleKey;
    private static KeyMapping modeKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dropper.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.INVENTORY));
        modeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dropper.mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, KeyMapping.Category.INVENTORY));

        ClientTickEvents.END_CLIENT_TICK.register(HoverDropperClient::onTick);
    }

    private static void onTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) return;

        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            player.displayClientMessage(Component.literal("Hover Dropper: " + (enabled ? "ACTIVADO" : "DESACTIVADO")), true);
        }
        while (modeKey.consumeClick()) {
            dropAll = !dropAll;
            player.displayClientMessage(Component.literal("Hover Dropper modo: "
                    + (dropAll ? "TODO el inventario" : "solo el item bajo el cursor")), true);
        }

        if (!enabled || mc.gameMode == null) return;
        if (!(mc.screen instanceof InventoryScreen screen)) return;

        Slot hovered = ((AbstractContainerScreenAccessor) screen).dropper$getHoveredSlot();
        if (hovered == null || !hovered.hasItem() || hovered.index == 0) return;

        AbstractContainerMenu menu = player.inventoryMenu;

        if (!dropAll) {
            throwSlot(mc, player, menu, hovered.index);
            return;
        }

        // Slots del menu del jugador: 0 resultado, 1-4 crafteo, 5-8 armadura, 9-35 inventario, 36-44 hotbar, 45 mano secundaria
        for (int i = 1; i < menu.slots.size(); i++) {
            if (i >= 5 && i <= 8) continue; // no soltar armadura puesta
            if (menu.getSlot(i).hasItem()) {
                throwSlot(mc, player, menu, i);
            }
        }
    }

    /** Equivale a Ctrl+Q sobre el slot: tira el stack completo. */
    private static void throwSlot(Minecraft mc, LocalPlayer player, AbstractContainerMenu menu, int slotIndex) {
        mc.gameMode.handleInventoryMouseClick(menu.containerId, slotIndex, 1, ClickType.THROW, player);
    }
}
