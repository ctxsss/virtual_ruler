package com.ctxsss.virtual_ruler;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

final class MeasureControls {
    private final KeyBinding toggle = bind("toggle", GLFW.GLFW_KEY_M);
    private final KeyBinding clear = bind("clear", GLFW.GLFW_KEY_BACKSPACE);
    private BlockPos lastA, lastB;
    private Text readout;

    private static KeyBinding bind(String action, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.virtual_ruler." + action,
                InputUtil.Type.KEYSYM, key, "category.virtual_ruler"));
    }

    void tick(ClientPlayerEntity player, MeasureState state, BlockPos preview) {
        while (toggle.wasPressed()) {
            state.setEnabled(!state.enabled());
            player.sendMessage(Text.translatable(state.enabled() ? "virtual_ruler.on" : "virtual_ruler.off")
                    .formatted(state.enabled() ? Formatting.GREEN : Formatting.RED), true);
        }
        while (clear.wasPressed()) {
            state.clear();
            player.sendMessage(Text.translatable("virtual_ruler.cleared").formatted(Formatting.YELLOW), true);
        }
        BlockPos a = state.start(), b = state.end(preview);
        if (a == null || b == null) {
            if (readout != null && a != null) player.sendMessage(Text.empty(), true);
            lastA = lastB = null;
            readout = null;
            return;
        }
        if (!a.equals(lastA) || !b.equals(lastB)) {
            lastA = a;
            lastB = b;
            MeasureState.Result result = MeasureState.calculate(a, b);
            readout = Text.translatable("virtual_ruler.result",
                    Text.literal(result.size()).formatted(Formatting.GREEN),
                    Text.literal(result.distance()).formatted(Formatting.AQUA),
                    Text.literal(result.midpoint()).formatted(Formatting.GOLD)).formatted(Formatting.WHITE);
        }
        player.sendMessage(readout, true);
    }
}
