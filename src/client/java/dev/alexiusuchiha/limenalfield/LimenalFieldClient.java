package dev.alexiusuchiha.limenalfield;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class LimenalFieldClient implements ClientModInitializer {
    private final KeyMapping.Category category = KeyMapping.Category.register(
            LimenalFieldMod.id("controls")
    );
    private final KeyMapping teleportKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.limenal_field.teleport",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_K,
                    category
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (teleportKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new FallTransitionScreen());
                }
            }
        });
    }
}
