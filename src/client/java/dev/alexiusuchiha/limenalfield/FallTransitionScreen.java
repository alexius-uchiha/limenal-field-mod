package dev.alexiusuchiha.limenalfield;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FallTransitionScreen extends Screen {
    private int age;
    private boolean sent;

    public FallTransitionScreen() {
        super(Component.literal("Liminal Field"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        age++;
        if (age >= 13 && !sent) {
            sent = true;
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                client.player.connection.sendCommand("limenalfield_toggle");
            }
        }
        if (age >= 34) {
            Minecraft.getInstance().gui.setScreen(null);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        int horizon = Math.max(0, h * 3 / 5 - age * 3);
        graphics.fill(0, 0, w, horizon, 0xFF91A9B6);
        graphics.fill(0, horizon, w, h, 0xFFB7AA91);

        int spacing = Math.max(8, h / 12);
        for (int y = horizon + spacing; y < h; y += spacing) {
            graphics.fill(0, y, w, y + 1, 0x55706452);
        }
        for (int i = -5; i <= 5; i++) {
            int x = w / 2 + i * w / 12;
            graphics.fill(w / 2 + (x - w / 2) / 5, horizon, x, h, 0x66706452);
        }

        float progress = Math.min(1.0F, age / 18.0F);
        int center = w / 2;
        for (int y = horizon; y < h; y += 3) {
            float depth = (float) (y - horizon) / Math.max(1, h - horizon);
            int halfWidth = (int) ((8 + progress * w * 0.48F) * (0.25F + depth * 0.75F));
            graphics.fill(center - halfWidth - 5, y, center - halfWidth, y + 3, 0xFF716B61);
            graphics.fill(center + halfWidth, y, center + halfWidth + 5, y + 3, 0xFF716B61);
            graphics.fill(center - halfWidth, y, center + halfWidth, y + 3, 0xFF101116);
        }

        if (age > 8) {
            for (int i = 0; i < 13; i++) {
                int x = Math.floorMod(i * 83 + age * 19, Math.max(1, w));
                int y = Math.floorMod(i * 47 + age * 31, Math.max(1, h));
                graphics.fill(x, y, x + 2, Math.min(h, y + 14 + age), 0x998DA7B2);
            }
        }

        if (age < 12) {
            graphics.centeredText(font, Component.literal("Der Boden gibt nach ..."), center, h / 4, 0xFFF4F0E7);
        } else {
            graphics.centeredText(font, Component.literal("Liminal Field"), center, h / 4, 0xFFE5E1DA);
        }
    }
}
