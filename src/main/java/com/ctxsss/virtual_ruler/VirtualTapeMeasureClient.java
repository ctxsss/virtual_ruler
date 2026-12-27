package com.ctxsss.virtual_ruler;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public final class VirtualTapeMeasureClient implements ClientModInitializer {
    private static final MeasureState STATE = new MeasureState();
    private ClientWorld previousWorld;

    private static BlockHitResult pendingSelection;
    private boolean useHeld;

    // Fabric forwards the same hit instance immediately after a SUCCESS callback.
    public static boolean consumeSelection(BlockHitResult hit) {
        if (pendingSelection == null || pendingSelection != hit) return false;
        pendingSelection = null;
        return true;
    }

    private static BlockPos target(MinecraftClient client) {
        return client.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? hit.getBlockPos() : null;
    }

    @Override
    public void onInitializeClient() {
        MeasureControls controls = new MeasureControls();
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient() && hand == Hand.MAIN_HAND && STATE.enabled()) {
                pendingSelection = hit;
                if (!useHeld) STATE.select(hit.getBlockPos());
                useHeld = true;
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            pendingSelection = null;
            if (!client.options.useKey.isPressed()) useHeld = false;
            if (previousWorld != client.world) {
                STATE.clear();
                previousWorld = client.world;
            }
            if (client.player != null && client.world != null) {
                controls.tick(client.player, STATE, target(client));
            }
        });
        WorldRenderEvents.LAST.register(context -> {
            if (context.world() == previousWorld && STATE.start() != null) {
                MeasureRenderer.draw(context, STATE.start(), STATE.end(target(MinecraftClient.getInstance())), STATE.locked());
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            STATE.setEnabled(false);
            pendingSelection = null;
            useHeld = false;
            previousWorld = null;
        });
    }
}
