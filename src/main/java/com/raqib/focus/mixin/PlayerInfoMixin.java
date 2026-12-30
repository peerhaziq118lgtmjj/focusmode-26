package com.raqib.focus.mixin;

import com.mojang.authlib.GameProfile;
import com.raqib.focus.FocusMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
    @Shadow public abstract GameProfile getProfile();

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void focusmode$steve(CallbackInfoReturnable<PlayerSkin> cir) {
        Minecraft client = Minecraft.getInstance();
        if (!FocusMode.enabled || client.player == null
                || getProfile().id().equals(client.player.getUUID())) return;
        cir.setReturnValue(PlayerSkin.insecure(
            new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("entity/player/wide/steve")),
            null, null, PlayerModelType.WIDE));
    }
}
