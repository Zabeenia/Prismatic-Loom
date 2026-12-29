package zabeenia.prismaticcarpets.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.component.DyedItemColor;
import org.jspecify.annotations.Nullable;

public class PrismaticCarpetBlockEntityRenderState
        extends BlockEntityRenderState {

    private String carpet = "";
    private @Nullable DyedItemColor dyedColor;
    private String pattern = "";
    private int patternRotation;
    private String border = "";
    private boolean layersSwapped = false;
    private Direction facing = Direction.NORTH;

    @Nullable CarpetLight light;

    public String getCarpet() {
        return carpet;
    }

    public @Nullable DyedItemColor getDyedColor() {
        return dyedColor;
    }

    public void setDyedColor(@Nullable DyedItemColor dyedColor) {
        this.dyedColor = dyedColor;
    }

    public String getPattern() {
        return pattern;
    }

    public int getPatternRotation() {
        return patternRotation;
    }

    public String getBorder() {
        return border;
    }

    public boolean isLayersSwapped() {
        return layersSwapped;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setCarpet(String carpet) {
        this.carpet = carpet;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    public void setPatternRotation(int patternRotation) {
        this.patternRotation = patternRotation;
    }

    public void setBorder(String border) {
        this.border = border;
    }

    public void setLayersSwapped(boolean layersSwapped) {
        this.layersSwapped = layersSwapped;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }
}
