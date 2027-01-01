package pl.nopush;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public class Hud {
    private static final double RANGE = 32;
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nopush", "info"),
                (g, tick) -> render(g, tick.getGameTimeDeltaPartialTick(true)));
    }

    private static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.get.hud || mc.player == null || mc.level == null || mc.options.hideGui) return;

        Player target = lookedAt(mc, partial);
        if (target == null) target = mc.player;

        String name = target.getName().getString();
        String hearts = String.format(Locale.ROOT, "❤ %.1f / %.0f",
                target.getHealth() / 2, target.getMaxHealth() / 2);
        if (target.getAbsorptionAmount() > 0) {
            hearts += String.format(Locale.ROOT, " (+%.1f)", target.getAbsorptionAmount() / 2);
        }

        int x = 6, y = 6, w = Math.max(104, mc.font.width(name) + 12);
        w = Math.max(w, mc.font.width(hearts) + 12);
        g.fill(x, y, x + w, y + 60, 0xC0151722);
        g.fill(x, y, x + w, y + 2, 0xFF7C5CFF);
        g.drawString(mc.font, name, x + 6, y + 7, 0xFFFFFFFF);
        g.drawString(mc.font, hearts, x + 6, y + 19, 0xFFFF5C6C);

        // cztery czesci zbroi, pod kazda procent wytrzymalosci
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = target.getItemBySlot(SLOTS[i]);
            int cx = x + 4 + i * 25;
            String text = "-";
            int color = 0xFF9AA0B4;
            if (!stack.isEmpty()) {
                g.renderItem(stack, cx + 4, y + 30);
                if (stack.isDamageableItem()) {
                    int pct = (int) Math.ceil(100.0
                            * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage());
                    text = pct + "%";
                    color = pct > 50 ? 0xFF3DDC84 : pct > 20 ? 0xFFFFC857 : 0xFFFF5C6C;
                }
            }
            g.drawCenteredString(mc.font, text, cx + 12, y + 49, color);
        }
    }

    /** Gracz pod celownikiem (do 32 blokow, nie przez sciany). */
    private static Player lookedAt(Minecraft mc, float partial) {
        Vec3 start = mc.player.getEyePosition(partial);
        Vec3 end = mc.player.pick(RANGE, partial, false).getLocation();
        AABB box = new AABB(start, end).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(mc.player, start, end, box,
                e -> e instanceof Player && !e.isSpectator() && !e.isInvisibleTo(mc.player),
                start.distanceToSqr(end));
        return hit == null ? null : (Player) hit.getEntity();
    }
}
