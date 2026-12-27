package zabeenia.prismaticcarpets.client;

import java.util.EnumMap;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import zabeenia.prismaticcarpets.PrismaticCarpetBlockEntity;
import zabeenia.prismaticcarpets.PrismaticCarpetBlock;
import zabeenia.prismaticcarpets.PrismaticCarpetComponents;
import zabeenia.prismaticcarpets.PrismaticCarpetData;

@NullMarked
public class PrismaticCarpetBlockEntityRenderer
        implements BlockEntityRenderer<
        PrismaticCarpetBlockEntity,
        PrismaticCarpetBlockEntityRenderState> {

    private final PrismaticCarpetSpecialRenderer carpetRenderer;
    private final EnumMap<Direction, Model.Simple> baseModels = new EnumMap<>(Direction.class);

    public PrismaticCarpetBlockEntityRenderer(
            BlockEntityRendererProvider.Context context
    ) {
        Direction facing = Direction.NORTH;
        for (int turns = 0; turns < 4; turns++, facing = facing.getClockWise()) {
            var root = context.entityModelSet().bakeLayer(PrismaticCarpetLayers.PRISMATIC_CARPET);
            if (turns != 0) {
                PrismaticCarpetLayers.rotateBaseUvs(root, turns);
            }
            baseModels.put(facing, new Model.Simple(root, RenderTypes::entityCutout));
        }
        this.carpetRenderer = new PrismaticCarpetSpecialRenderer(
                baseModels.get(Direction.NORTH),
                new Model.Simple(
                        PrismaticCarpetLayers.createFringePart(),
                        RenderTypes::entityCutout
                ),
                context.sprites()
        );
    }

    @Override
    public PrismaticCarpetBlockEntityRenderState createRenderState() {
        return new PrismaticCarpetBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(
            PrismaticCarpetBlockEntity blockEntity,
            PrismaticCarpetBlockEntityRenderState state,
            float tickProgress,
            Vec3 cameraPos,
            @Nullable CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderer.super.extractRenderState(
                blockEntity,
                state,
                tickProgress,
                cameraPos,
                crumblingOverlay
        );

        state.setCarpet(blockEntity.getCarpet());
        state.setDyedColor(blockEntity.components().get(DataComponents.DYED_COLOR));
        state.setPattern(blockEntity.getPattern());
        state.setBorder(blockEntity.getBorder());
        state.setLayersSwapped(blockEntity.isLayersSwapped());
        state.setFacing(
                blockEntity.getBlockState().getValue(PrismaticCarpetBlock.FACING)
        );
    }

    @Override
    public void submit(
            PrismaticCarpetBlockEntityRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState cameraState
    ) {
        if (state.getCarpet().isEmpty()) {
            return;
        }

        DataComponentMap components = DataComponentMap.builder()
                .set(DataComponents.DYED_COLOR, state.getDyedColor())
                .set(
                        PrismaticCarpetComponents.PRISMATIC_CARPET_DATA,
                        new PrismaticCarpetData(
                                state.getCarpet(),
                                state.getPattern(),
                                state.getBorder(),
                                state.isLayersSwapped()
                        )
                )
                .build();

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        float rotation = switch (state.getFacing()) {
            case NORTH -> 0.0F;
            case EAST -> 270.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
        poseStack.rotateDegrees(Axis.YP, rotation);
        this.carpetRenderer.submit(
                baseModels.get(state.getFacing()),
                components,
                poseStack,
                submitNodeCollector,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                false,
                0
        );
        poseStack.popPose();
    }
}
