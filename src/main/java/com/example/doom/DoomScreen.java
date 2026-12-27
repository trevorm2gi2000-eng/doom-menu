package com.example.doom;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DoomScreen extends Screen {
    private static final int W = 150, H = 22, GAP = 6;
    private static int power = 1;
    private static boolean wand = false;

    public DoomScreen() { super(Component.literal("D O O M")); }

    private int bx(int i) { return width / 2 - W - GAP / 2 + (i % 2) * (W + GAP); }
    private int by(int i) { return height / 2 - 68 + (i / 2) * (H + GAP); }

    @Override
    protected void init() {
        for (Action a : Action.values()) {
            int i = a.ordinal();
            addRenderableWidget(Button.builder(Component.literal(a.label), b -> {
                ClientPlayNetworking.send(new ActionPayload(i, power, wand));
                onClose();
            }).bounds(bx(i), by(i), W, H).tooltip(Tooltip.create(Component.literal(a.tip))).build());
        }

        addRenderableWidget(new AbstractSliderButton(bx(0), by(8) + 4, W, 20, Component.empty(), (power - 1) / 4.0) {
            { updateMessage(); }
            @Override protected void updateMessage() { setMessage(Component.literal("Power: x" + power)); }
            @Override protected void applyValue() { power = 1 + (int) Math.round(value * 4); }
        });

        addRenderableWidget(Button.builder(mode(), b -> {
            wand = !wand;
            b.setMessage(mode());
        }).bounds(bx(1), by(8) + 4, W, 20).build());
    }

    private static Component mode() {
        return Component.literal(wand ? "Mode: Give wand" : "Mode: Strike now");
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF1D2B53, 0xFFE8875B);
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 12; i++) {
            int x = (int) ((time * (20 + i % 4 * 8) + i * 97) % (width + 40)) - 20;
            int y = 12 + (i * 53) % Math.max(1, height - 30);
            double flap = Math.sin(time * 7 + i);
            for (int d = 0; d < 9; d++) {
                int wy = y - (int) (flap * d * 0.7);
                g.fill(x - d, wy, x - d + 1, wy + 2, 0xFF12121F);
                g.fill(x + d, wy, x + d + 1, wy + 2, 0xFF12121F);
            }
        }
        // Frosted glass panel
        int left = bx(0) - 10, right = bx(1) + W + 10, top = height / 2 - 92, bottom = by(8) + 32;
        g.fill(left, top, right, bottom, 0x66101022);
        g.fill(left, top, right, top + 1, 0x99FFFFFF);
        g.fill(left, bottom - 1, right, bottom, 0x44FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 84, 0xFFFFD166);
        for (Action a : Action.values()) {
            g.renderItem(new ItemStack(a.icon), bx(a.ordinal()) + 3, by(a.ordinal()) + 3);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
