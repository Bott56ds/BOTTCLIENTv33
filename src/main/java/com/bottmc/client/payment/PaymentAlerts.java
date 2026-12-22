package com.bottmc.client.payment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PaymentAlerts {
    // Adjust to match DonutSMP's exact payment chat format on your target server.
    private static final Pattern PAY_PATTERN = Pattern.compile(
            "(?:Payment received from|paid you)\\s+([A-Za-z0-9_]+)\\s+\\$?([0-9][0-9.,]*[KMBkmb]?)"
    );

    private static boolean enabled = true;
    private static long bannerUntilMs = 0L;
    private static String bannerText = "";
    private static double totalReceived = 0.0;

    // Populated only by verified handshake/server data—never assumed from vanilla packets.
    private static final Set<UUID> MOD_USERS = ConcurrentHashMap.newKeySet();

    private PaymentAlerts() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static void setModUser(UUID uuid, boolean present) {
        if (present) MOD_USERS.add(uuid);
        else MOD_USERS.remove(uuid);
    }

    public static boolean hasMod(UUID uuid) {
        return enabled && uuid != null && MOD_USERS.contains(uuid);
    }

    public static void onChatMessage(String plainText) {
        if (!enabled || plainText == null || plainText.isBlank()) return;
        Matcher m = PAY_PATTERN.matcher(plainText);
        if (!m.find()) return;

        String payer = m.group(1);
        String rawAmount = m.group(2);
        totalReceived += parseCompactAmount(rawAmount);

        bannerText = payer + " paid " + rawAmount;
        bannerUntilMs = System.currentTimeMillis() + 4000L;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0f, 1.25f);
            if (mc.level != null) {
                for (int i = 0; i < 12; i++) {
                    mc.level.addParticle(
                            ParticleTypes.HAPPY_VILLAGER,
                            mc.player.getX() + (mc.level.random.nextDouble() - 0.5),
                            mc.player.getY() + 1.2,
                            mc.player.getZ() + (mc.level.random.nextDouble() - 0.5),
                            0.0, 0.08, 0.0
                    );
                }
            }
        }
    }

    public static void renderHud(GuiGraphics graphics, int screenWidth) {
        if (!enabled || System.currentTimeMillis() > bannerUntilMs) return;
        Minecraft mc = Minecraft.getInstance();
        String label = "[BOTT PAY] " + bannerText + " (Session: $" + formatCompact(totalReceived) + ")";
        int x = (screenWidth - mc.font.width(label)) / 2;
        graphics.drawString(mc.font, Component.literal(label), x, 18, 0x55FF55, true);
    }

    private static double parseCompactAmount(String raw) {
        String cleaned = raw.replace(",", "").trim();
        double mult = 1.0;
        char last = cleaned.charAt(cleaned.length() - 1);
        if (last == 'K' || last == 'k') { mult = 1e3; cleaned = cleaned.substring(0, cleaned.length() - 1); }
        else if (last == 'M' || last == 'm') { mult = 1e6; cleaned = cleaned.substring(0, cleaned.length() - 1); }
        else if (last == 'B' || last == 'b') { mult = 1e9; cleaned = cleaned.substring(0, cleaned.length() - 1); }
        try {
            return Double.parseDouble(cleaned) * mult;
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    private static String formatCompact(double value) {
        if (value >= 1e9) return String.format("%.1fB", value / 1e9);
        if (value >= 1e6) return String.format("%.1fM", value / 1e6);
        if (value >= 1e3) return String.format("%.1fK", value / 1e3);
        return String.format("%.0f", value);
    }
}
