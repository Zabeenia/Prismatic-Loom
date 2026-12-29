package zabeenia.prismaticcarpets.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Vector3fc;

import java.util.EnumMap;
import java.util.function.Consumer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import zabeenia.prismaticcarpets.PrismaticCarpetComponents;
import zabeenia.prismaticcarpets.PrismaticCarpetData;
import zabeenia.prismaticcarpets.PrismaticCarpets;

public class PrismaticCarpetSpecialRenderer
        implements SpecialModelRenderer<DataComponentMap> {

    private final Model.Simple model;
    private final ModelPart carpet;
    private final Model.Simple facesModel;
    private final Model.Simple[] patternModels = new Model.Simple[4];
    private final Model.Simple fringeModel;
    private final SpriteGetter sprites;

    static EnumMap<Direction, Model.Simple> bakeBaseModels(EntityModelSet models) {
        var baseModels = new EnumMap<Direction, Model.Simple>(Direction.class);
        Direction facing = Direction.NORTH;
        for (int turns = 0; turns < 4; turns++, facing = facing.getClockWise()) {
            var root = models.bakeLayer(PrismaticCarpetLayers.PRISMATIC_CARPET);
            if (turns != 0) {
                PrismaticCarpetLayers.rotateBaseUvs(root, turns);
            }
            baseModels.put(facing, new Model.Simple(root, RenderTypes::entityCutout));
        }
        return baseModels;
    }

    public PrismaticCarpetSpecialRenderer(
            EnumMap<Direction, Model.Simple> baseModels,
            Model.Simple fringeModel,
            SpriteGetter sprites
    ) {
        this.model = baseModels.get(Direction.NORTH);
        this.carpet = this.model.root().getChild("carpet");
        // Weave UVs cancel facing, so clockwise patterns use the variants in reverse order.
        Direction source = Direction.NORTH;
        for (int turns = 0; turns < 4; turns++, source = source.getCounterClockWise()) {
            var faces = baseModels.get(source).root().getChild("carpet").getChild("faces");
            patternModels[turns] = new Model.Simple(faces, RenderTypes::entityCutout);
        }
        this.facesModel = patternModels[0];
        this.fringeModel = fringeModel;
        this.sprites = sprites;
    }

    @Override
    public @Nullable DataComponentMap extractArgument(ItemStack stack) {
        return stack.immutableComponents();
    }

    @Override
    public void getExtents(@NonNull Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        this.model.root().getExtentsForGui(poseStack, output);
        this.fringeModel.root().getExtentsForGui(poseStack, output);
    }

    private @Nullable SpriteId getSprite(String path) {
        Identifier id = Identifier.tryBuild(PrismaticCarpets.MOD_ID, path);
        return id == null ? null : Sheets.BLOCKS_MAPPER.apply(id);
    }

    @Override
    public void submit(
            @Nullable DataComponentMap components,
            @NonNull PoseStack poseStack,
            @NonNull SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
        submit(this.model, components, poseStack, submitNodeCollector, lightCoords, overlayCoords, hasFoil, outlineColor);
    }

    void submit(
            Model.@NonNull Simple baseModel,
            @Nullable DataComponentMap components,
            @NonNull PoseStack poseStack,
            @NonNull SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
        if (components == null) {
            return;
        }

        PrismaticCarpetData data =
                components.get(
                        PrismaticCarpetComponents.PRISMATIC_CARPET_DATA
                );

        if (data == null || data.carpet().isEmpty()) {
            return;
        }

        DyedItemColor dye = components.get(DataComponents.DYED_COLOR);
        SpriteId carpetSprite = getSprite(dye == null ? data.carpet() + "_carpet" : "white_carpet");
        if (carpetSprite == null) {
            carpetSprite = Sheets.BLOCKS_MAPPER.apply(PrismaticCarpets.id("white_carpet"));
        }
        int carpetColor = dye == null ? -1 : 0xFF000000 | dye.rgb();

        SpriteId patternSprite = data.pattern().isEmpty()
                ? null
                : getSprite("patterns/" + data.pattern());
        SpriteId borderSprite = data.border().isEmpty()
                ? null
                : getSprite("borders/" + data.border());
        poseStack.scale(0.5F, 0.5F, 0.5F);

        // Grundteppich
        submitNodeCollector.submitModel(
                baseModel,
                Unit.INSTANCE,
                poseStack,
                lightCoords,
                overlayCoords,
                carpetColor,
                carpetSprite,
                this.sprites,
                outlineColor
        );

        poseStack.pushPose();
        this.carpet.translateAndRotate(poseStack);

        // Standard: Teppich → Pattern → Border
        if (!data.layersSwapped()) {

            if (patternSprite != null) {
                submitNodeCollector.submitModel(
                        this.patternModels[data.patternRotation()],
                        Unit.INSTANCE,
                        poseStack,
                        lightCoords,
                        overlayCoords,
                        -1,
                        patternSprite,
                        this.sprites,
                        outlineColor
                );
            }

            if (borderSprite != null) {
                submitNodeCollector.submitModel(
                        this.facesModel,
                        Unit.INSTANCE,
                        poseStack,
                        lightCoords,
                        overlayCoords,
                        -1,
                        borderSprite,
                        this.sprites,
                        outlineColor
                );
            }

        } else {

            // Getauscht: Teppich → Border → Pattern

            if (borderSprite != null) {
                submitNodeCollector.submitModel(
                        this.facesModel,
                        Unit.INSTANCE,
                        poseStack,
                        lightCoords,
                        overlayCoords,
                        -1,
                        borderSprite,
                        this.sprites,
                        outlineColor
                );
            }

            if (patternSprite != null) {
                submitNodeCollector.submitModel(
                        this.patternModels[data.patternRotation()],
                        Unit.INSTANCE,
                        poseStack,
                        lightCoords,
                        overlayCoords,
                        -1,
                        patternSprite,
                        this.sprites,
                        outlineColor
                );
            }
        }

        poseStack.popPose();

        // Zusätzliche Fringe-Geometrie folgt derselben Pose und bleibt die oberste Lage.
        submitNodeCollector.submitModel(
                this.fringeModel,
                Unit.INSTANCE,
                poseStack,
                lightCoords,
                overlayCoords,
                carpetColor,
                carpetSprite,
                this.sprites,
                outlineColor
        );

        if (hasFoil) {
            submitNodeCollector.order(1).submitModel(
                    this.model,
                    Unit.INSTANCE,
                    poseStack,
                    RenderTypes.patternedShieldGlint(),
                    lightCoords,
                    overlayCoords,
                    -1,
                    this.sprites.get(carpetSprite),
                    0
            );
        }
    }

    public record Unbaked()
            implements SpecialModelRenderer.Unbaked<DataComponentMap> {

        public static final MapCodec<Unbaked> MAP_CODEC =
                MapCodec.unit(new Unbaked());

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public PrismaticCarpetSpecialRenderer bake(
                SpecialModelRenderer.BakingContext context
        ) {
            return new PrismaticCarpetSpecialRenderer(
                    bakeBaseModels(context.entityModelSet()),
                    new Model.Simple(
                            PrismaticCarpetLayers.createFringePart(),
                            RenderTypes::entityCutout
                    ),
                    context.sprites()
            );
        }
    }
}
