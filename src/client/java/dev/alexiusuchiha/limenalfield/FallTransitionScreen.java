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
        int horizon = Math.max(0, h * 3 / 5 - age * age / 2);
        graphics.fill(0, 0, w, horizon, 0xFF91A9B6);

        int hillBase = horizon + Math.min(20, age);
        for (int x = 0; x < w; x += 4) {
            int wave = (int) (Math.sin((x + age * 5) * 0.012) * 12);
            int hillTop = Math.max(0, hillBase - 18 - wave);
            graphics.fill(x, hillTop, x + 5, h, age < 8 ? 0xFF3E6548 : 0xFF648D4A);
        }

        int spacing = Math.max(8, h / 12);
        for (int y = horizon + spacing; y < h; y += spacing) {
            graphics.fill(0, y, w, y + 1, 0x55607C43);
        }
        for (int i = -6; i <= 6; i++) {
            int x = w / 2 + i * w / 12;
            graphics.fill(w / 2 + (x - w / 2) / 5, horizon, x, h, 0x66708A4C);
        }

        float progress = Math.min(1.0F, age / 18.0F);
        int center = w / 2;
        for (int y = horizon; y < h; y += 3) {
            float depth = (float) (y - horizon) / Math.max(1, h - horizon);
            int halfWidth = (int) ((6 + progress * w * 0.49F) * (0.18F + depth * 0.82F));
            graphics.fill(center - halfWidth - 5, y, center - halfWidth, y + 3, 0xFF35452E);
            graphics.fill(center + halfWidth, y, center + halfWidth + 5, y + 3, 0xFF35452E);
            graphics.fill(center - halfWidth, y, center + halfWidth, y + 3, 0xFF101116);
        }

        if (age > 5) {
            for (int i = 0; i < 21; i++) {
                int x = Math.floorMod(i * 83 + age * 29, Math.max(1, w));
                int y = Math.floorMod(i * 47 + age * 37, Math.max(1, h));
                graphics.fill(x, y, x + 2, Math.min(h, y + 14 + age * 2), 0x998DA7B2);
            }
        }

        int cross = age < 26 ? 0xCCF3F4EC : 0x668A9188;
        graphics.fill(center - 5, h / 2, center + 5, h / 2 + 1, cross);
        graphics.fill(center, h / 2 - 5, center + 1, h / 2 + 5, cross);
    }
}
