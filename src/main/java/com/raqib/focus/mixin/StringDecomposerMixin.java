package com.raqib.focus.mixin;

import com.raqib.focus.FocusMode;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// All drawn text passes here: name tags, tab list, scoreboard and chat
@Mixin(StringDecomposer.class)
public class StringDecomposerMixin {
    @ModifyVariable(
        method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
        at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static String focusmode$hide(String text) {
        return FocusMode.hide(text);
    }
}
