package com.example.copier.client;

import com.example.copier.ModRegistry;
import com.example.copier.network.OpenCopierPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class CopierClient implements ClientModInitializer {
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.copier.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.copier"
        ));

        HandledScreens.register(ModRegistry.COPIER_SCREEN_HANDLER, CopierScreen::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                handleOpenKey(client);
            }
        });
    }

    private static void handleOpenKey(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }

        if (client.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (client.world.getBlockState(pos).isOf(ModRegistry.COPIER_BLOCK)) {
                ClientPlayNetworking.send(new OpenCopierPayload(pos));
                return;
            }
        }

        client.player.sendMessage(Text.translatable("message.copier.look_at"), true);
    }
}