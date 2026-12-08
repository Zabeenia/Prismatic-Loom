package zabeenia.prismaticcarpets.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import java.util.Objects;

import zabeenia.prismaticcarpets.ModMenuTypes;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import zabeenia.prismaticcarpets.ModBlockEntities;
import zabeenia.prismaticcarpets.PrismaticCarpetBlockEntity;
import zabeenia.prismaticcarpets.PrismaticLoomMenu;
import zabeenia.prismaticcarpets.PrismaticCarpets;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import zabeenia.prismaticcarpets.ModBlocks;

public class PrismaticCarpetsClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		MenuScreens.ScreenConstructor<PrismaticLoomMenu, PrismaticLoomScreen>
				screenConstructor = PrismaticLoomScreen::new;
		Registry.register(
				BuiltInClientRegistries.MENU_SCREEN,
				Objects.requireNonNull(
						BuiltInRegistries.MENU.getKey(ModMenuTypes.PRISMATIC_LOOM),
						"Prismatic Loom menu type must be registered before its screen"
				),
				screenConstructor
		);

		BlockEntityRendererProvider<PrismaticCarpetBlockEntity, PrismaticCarpetBlockEntityRenderState>
				rendererProvider = PrismaticCarpetBlockEntityRenderer::new;
		Registry.register(
				BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
				Objects.requireNonNull(
						BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlockEntities.PRISMATIC_CARPET),
						"Prismatic Carpet block entity type must be registered before its renderer"
				),
				rendererProvider
		);

		ModelLoadingPlugin.register(plugin ->
				plugin.modifyBlockModelAfterBake().register((model, context) ->
						context.state().is(ModBlocks.PRISMATIC_CARPET)
								? new PrismaticCarpetParticleModel(model)
								: model
				)
		);

		Registry.register(
				BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
				PrismaticCarpets.id("prismatic_carpet"),
				PrismaticCarpetSpecialRenderer.Unbaked.MAP_CODEC
		);

		ModelLayerRegistry.registerModelLayer(
				PrismaticCarpetLayers.PRISMATIC_CARPET,
				PrismaticCarpetLayers::createLayer
		);
	}
}
