package com.example.lottery;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class LotteryMod implements ClientModInitializer {
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.register(
            Identifier.of("lottery", "general")
        );

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.lottery.open",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new LotteryScreen());
                }
            }
        });
    }
}
