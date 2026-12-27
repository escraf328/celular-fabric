package com.example.celular.client;

import com.example.celular.CelularMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CelularClient implements ClientModInitializer {

    public static KeyMapping OPEN_KEY;

    @Override
    public void onInitializeClient() {
        OPEN_KEY = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.celular.open", InputConstants.KEY_P, "key.categories.celular"));

        // Click derecho con el celular en la mano -> abre la pantalla.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (world.isClientSide && stack.is(CelularMod.PHONE)) {
                Minecraft.getInstance().setScreen(new PhoneScreen());
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        });

        // Tecla P -> abre el celular si lo llevas en el inventario.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN_KEY.consumeClick()) {
                if (mc.player != null && mc.screen == null && hasPhone(mc.player)) {
                    mc.setScreen(new PhoneScreen());
                }
            }
        });
    }

    private static boolean hasPhone(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(CelularMod.PHONE)) return true;
        }
        return false;
    }
}
