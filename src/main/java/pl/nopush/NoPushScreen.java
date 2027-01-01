package pl.nopush;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public class NoPushScreen extends Screen {
    private static final int W = 240, H = 224, ROW = 32, GAP = 5;
    private static final int ACCENT = 0xFF7C5CFF, ON = 0xFF3DDC84, OFF = 0xFF55596B;
    private static final int WHITE = 0xFFFFFFFF, GRAY = 0xFF9AA0B4;

    private static final String[] NAMES = {"NoPush", "Byty", "Ciecze", "Bloki", "Info o graczu"};
    private static final String[] DESCS = {
            "Główny włącznik",
            "Gracze i moby cię nie pchają",
            "Prąd wody i lawy nie znosi",
            "Nie wypycha cię z bloków",
            "Serca i procent zbroi"
    };

    public NoPushScreen() {
        super(Component.literal("NoPush"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int rowY(int i) { return top() + 36 + i * (ROW + GAP); }

    private static boolean value(int i) {
        Config c = Config.get;
        return switch (i) {
            case 0 -> c.enabled;
            case 1 -> c.entities;
            case 2 -> c.liquids;
            case 3 -> c.blocks;
            default -> c.hud;
        };
    }

    private static void toggle(int i) {
        Config c = Config.get;
        switch (i) {
            case 0 -> c.enabled = !c.enabled;
            case 1 -> c.entities = !c.entities;
            case 2 -> c.liquids = !c.liquids;
            case 3 -> c.blocks = !c.blocks;
            default -> c.hud = !c.hud;
        }
        Config.save();
    }

    private boolean over(double mx, double my, int i) {
        return mx >= left() + 10 && mx < left() + W - 10 && my >= rowY(i) && my < rowY(i) + ROW;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();

        panel(g, x, y, W, H, 0xF0151722);
        g.fill(x + 2, y, x + W - 2, y + 2, ACCENT);
        g.drawString(font, "NoPush", x + 12, y + 14, WHITE);
        String hint = "M / ESC - zamknij";
        g.drawString(font, hint, x + W - 12 - font.width(hint), y + 14, GRAY);

        for (int i = 0; i < NAMES.length; i++) {
            int ry = rowY(i);
            boolean on = value(i);
            boolean inactive = i > 0 && i < 4 && !Config.get.enabled;

            panel(g, x + 10, ry, W - 20, ROW, over(mouseX, mouseY, i) ? 0xFF2B2F42 : 0xFF1F2231);
            g.drawString(font, NAMES[i], x + 20, ry + 6, inactive ? GRAY : WHITE);
            g.drawString(font, DESCS[i], x + 20, ry + 19, GRAY);

            // przelacznik
            int sx = x + W - 48, sy = ry + 10;
            panel(g, sx, sy, 28, 12, on ? (inactive ? 0xFF2E6B4B : ON) : OFF);
            int knob = on ? sx + 18 : sx + 2;
            g.fill(knob, sy + 2, knob + 8, sy + 10, WHITE);
        }
    }

    /** Prostokat ze scietymi rogami. */
    private static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (int i = 0; i < NAMES.length; i++) {
                if (over(event.x(), event.y(), i)) {
                    toggle(i);
                    minecraft.getSoundManager().play(
                            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (NoPush.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
