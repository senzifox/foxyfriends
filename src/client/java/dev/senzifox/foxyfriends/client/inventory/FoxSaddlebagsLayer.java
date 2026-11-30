package dev.senzifox.foxyfriends.client.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FoxSaddlebagsLayer extends RenderLayer<FoxRenderState, FoxModel> {
	public static final RenderStateDataKey<Integer> ROWS = RenderStateDataKey.create(() -> "foxyfriends:saddlebags_rows");
	private static final ModelLayerLocation SMALL_LAYER = new ModelLayerLocation(FoxyFriends.id("fox_saddlebags"), "main");
	private static final ModelLayerLocation LARGE_LAYER = new ModelLayerLocation(FoxyFriends.id("large_fox_saddlebags"), "main");
	private static final Identifier SMALL_TEXTURE = FoxyFriends.id("textures/entity/fox/saddlebags/fox_saddlebags.png");
	private static final Identifier LARGE_TEXTURE = FoxyFriends.id("textures/entity/fox/saddlebags/large_fox_saddlebags.png");
	private static final int UNDYED_COLOR = -1;
	private static final int ORDER = 4;
	private final FoxSaddlebagsModel smallModel;
	private final FoxSaddlebagsModel largeModel;

	public FoxSaddlebagsLayer(RenderLayerParent<FoxRenderState, FoxModel> renderer, EntityRendererProvider.Context context) {
		super(renderer);
		smallModel = new FoxSaddlebagsModel(context.bakeLayer(SMALL_LAYER));
		largeModel = new FoxSaddlebagsModel(context.bakeLayer(LARGE_LAYER));
	}

	public static void registerModelLayers() {
		ModelLayerRegistry.registerModelLayer(SMALL_LAYER, FoxSaddlebagsModel::createSmallLayer);
		ModelLayerRegistry.registerModelLayer(LARGE_LAYER, FoxSaddlebagsModel::createLargeLayer);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, FoxRenderState state, float yRot, float xRot) {
		Integer rows = state.getData(ROWS);
		if (rows == null || rows == 0 || state.isBaby || state.isInvisible) {
			return;
		}

		boolean large = rows == FoxSaddlebags.MAX_ROWS;
		submitNodeCollector.order(ORDER)
			.submitModel(
				large ? largeModel : smallModel,
				state,
				poseStack,
				RenderTypes.entityCutout(large ? LARGE_TEXTURE : SMALL_TEXTURE),
				lightCoords,
				OverlayTexture.NO_OVERLAY,
				UNDYED_COLOR,
				null,
				state.outlineColor
			);
	}
}
