package zabeenia.prismaticcarpets.client;

import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;
import org.jspecify.annotations.Nullable;

// Immutable snapshot in model order. Shared edges sample the same four world positions.
record CarpetLight(int nw, int ne, int se, int sw) {
    private static final int SOLID = -1;

    static @Nullable CarpetLight sample(BlockAndLightGetter level, BlockPos pos, int center, Direction facing) {
        var cursor = new BlockPos.MutableBlockPos();
        int n = read(level, cursor.setWithOffset(pos, 0, 0, -1));
        int e = read(level, cursor.setWithOffset(pos, 1, 0, 0));
        int s = read(level, cursor.setWithOffset(pos, 0, 0, 1));
        int w = read(level, cursor.setWithOffset(pos, -1, 0, 0));
        int nw = corner(read(level, cursor.setWithOffset(pos, -1, 0, -1)), n, w, center);
        int ne = corner(n, read(level, cursor.setWithOffset(pos, 1, 0, -1)), center, e);
        int sw = corner(w, center, read(level, cursor.setWithOffset(pos, -1, 0, 1)), s);
        int se = corner(center, e, s, read(level, cursor.setWithOffset(pos, 1, 0, 1)));
        if (nw == center && ne == center && se == center && sw == center) {
            return null;
        }
        return switch (facing) {
            case EAST -> new CarpetLight(ne, se, sw, nw);
            case SOUTH -> new CarpetLight(se, sw, nw, ne);
            case WEST -> new CarpetLight(sw, nw, ne, se);
            default -> new CarpetLight(nw, ne, se, sw);
        };
    }

    private static int read(BlockAndLightGetter level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.isSolidRender() && state.getLightEmission() == 0) {
            return SOLID;
        }
        return LightCoordsUtil.getLightCoords(LightCoordsUtil.BrightnessGetter.DEFAULT, level, state, pos);
    }

    private static int corner(int a, int b, int c, int d) {
        if (a == b && a == c && a == d) {
            return a;
        }
        // Exclude opaque neighbours without discarding genuine zero light in open space.
        int count = 4 - (a == SOLID ? 1 : 0) - (b == SOLID ? 1 : 0)
                - (c == SOLID ? 1 : 0) - (d == SOLID ? 1 : 0);
        float weight = 1.0F / count;
        return LightCoordsUtil.smoothWeightedBlend(a, b, c, d, a == SOLID ? 0 : weight,
                b == SOLID ? 0 : weight, c == SOLID ? 0 : weight, d == SOLID ? 0 : weight);
    }

    int at(float x, float z) {
        if (x == 0 && z == 0) return nw;
        if (x == 1 && z == 0) return ne;
        if (x == 1 && z == 1) return se;
        if (x == 0 && z == 1) return sw;
        return LightCoordsUtil.smoothWeightedBlend(nw, ne, se, sw,
                (1-x)*(1-z), x*(1-z), x*z, (1-x)*z);
    }

    // ModelFeatureRenderer wraps each deferred draw with its own sprite mapping.
    record Mapping(UvMapping sprite, CarpetLight light) implements UvMapping {
        @Override public float getU(float u) { return sprite.getU(u); }
        @Override public float getV(float v) { return sprite.getV(v); }
    }
}
