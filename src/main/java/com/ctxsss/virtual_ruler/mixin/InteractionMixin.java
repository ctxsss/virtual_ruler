package com.ctxsss.virtual_ruler.mixin;

import com.ctxsss.virtual_ruler.VirtualTapeMeasureClient;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonNetworkHandler.class)
abstract class InteractionMixin {
    // Fabric sends this packet even when UseBlockCallback returns SUCCESS.
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void virtualRuler$keepSelectionLocal(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof PlayerInteractBlockC2SPacket use && use.getHand() == Hand.MAIN_HAND
                && VirtualTapeMeasureClient.consumeSelection(use.getBlockHitResult())) {
            ci.cancel();
        }
    }
}
