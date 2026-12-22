package com.bottmc.client.mixin;

import com.bottmc.client.payment.PaymentAlerts;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityRenderer.class)
public abstract class NametagMixin<T extends Entity> {
    @ModifyVariable(
            method = "renderNameTag",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Component bott$appendBotBadge(Component original, T entity) {
        if (entity instanceof Player player && PaymentAlerts.hasMod(player.getUUID())) {
            return Component.empty().append(original).append(Component.literal(" \uD83E\uDD16"));
        }
        return original;
    }
}
