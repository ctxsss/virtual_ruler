package com.ctxsss.virtual_ruler;

import net.minecraft.util.math.BlockPos;
import java.util.Locale;

final class MeasureState {
    private boolean enabled;
    private BlockPos a, b;

    boolean enabled() { return enabled; }
    BlockPos start() { return a; }
    boolean locked() { return b != null; }
    BlockPos end(BlockPos preview) { return locked() ? b : preview; }

    void clear() { a = b = null; }

    void setEnabled(boolean value) {
        enabled = value;
        clear();
    }

    void select(BlockPos pos) {
        if (!enabled) return;
        if (a == null || locked()) {
            a = pos.toImmutable();
            b = null;
        } else {
            b = pos.toImmutable();
        }
    }

    record Result(String size, String distance, String midpoint) {}

    static Result calculate(BlockPos a, BlockPos b) {
        int x = Math.abs(a.getX() - b.getX());
        int y = Math.abs(a.getY() - b.getY());
        int z = Math.abs(a.getZ() - b.getZ());
        return new Result((x+1) + "×" + (y+1) + "×" + (z+1),
                String.format(Locale.ROOT, "%.1fm", Math.sqrt(a.getSquaredDistance(b))),
                "(" + mid(a.getX(), b.getX()) + ", " + mid(a.getY(), b.getY())
                        + ", " + mid(a.getZ(), b.getZ()) + ")");
    }

    private static String mid(int a, int b) {
        int sum = a + b;
        if (sum % 2 == 0) return Integer.toString(sum / 2);
        return (sum < 0 ? "-" : "") + (Math.abs(sum) / 2) + ".5";
    }
}
