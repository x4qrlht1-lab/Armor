package com.example.armorkey;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ArmorKeyMod implements ClientModInitializer {
    private static KeyBinding removeKey;
    private static KeyBinding wearKey;
    private static final List<ItemStack> saved = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        removeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorkey.remove", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.armorkey"));
        wearKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorkey.wear", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.armorkey"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (removeKey.wasPressed()) removeAll(client);
            while (wearKey.wasPressed()) wearAll(client);
        });
    }

    private static void removeAll(MinecraftClient c) {
        if (c.player == null || c.interactionManager == null) return;
        saved.clear();
        for (int slot = 5; slot <= 8; slot++) {
            ItemStack s = c.player.playerScreenHandler.getSlot(slot).getStack();
            if (!s.isEmpty()) {
                saved.add(s.copy());
                c.interactionManager.clickSlot(0, slot, 0, SlotActionType.QUICK_MOVE, c.player);
            }
        }
    }

    private static void wearAll(MinecraftClient c) {
        if (c.player == null || c.interactionManager == null) return;
        for (ItemStack target : saved) {
            for (int i = 9; i <= 44; i++) {
                ItemStack s = c.player.playerScreenHandler.getSlot(i).getStack();
                if (!s.isEmpty() && ItemStack.canCombine(s, target)) {
                    c.interactionManager.clickSlot(0, i, 0, SlotActionType.QUICK_MOVE, c.player);
                    break;
                }
            }
        }
        saved.clear();
    }
}
