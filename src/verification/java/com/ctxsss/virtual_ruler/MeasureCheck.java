package com.ctxsss.virtual_ruler;

import net.minecraft.util.math.BlockPos;

public final class MeasureCheck {
    public static void main(String[] args) {
        MeasureState state = new MeasureState();
        BlockPos a = BlockPos.ORIGIN;
        BlockPos b = new BlockPos(7, 0, -1);
        state.select(a);
        assert state.start() == null;
        state.setEnabled(true);
        state.select(a);
        assert state.end(null) == null && state.end(b).equals(b) && !state.locked();
        state.select(b);
        assert state.locked() && state.end(a).equals(b);
        assert MeasureState.calculate(a, b).equals(new MeasureState.Result("8×1×2", "7.1m", "(3.5, 0, -0.5)"));
        assert MeasureState.calculate(b, a).equals(MeasureState.calculate(a, b));
        state.select(b);
        assert !state.locked() && state.start().equals(b);
        assert MeasureState.calculate(b, b).equals(new MeasureState.Result("1×1×1", "0.0m", "(7, 0, -1)"));
        assert MeasureState.calculate(new BlockPos(-22000001, 64, 0), new BlockPos(-22000000, 68, 0))
                .midpoint().equals("(-22000000.5, 66, 0)");
        state.clear();
        assert state.enabled() && state.start() == null;
        state.select(a);
        state.setEnabled(false);
        assert state.start() == null && !state.enabled();
        System.out.println("MeasureCheck passed");
    }
}
