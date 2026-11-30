package dev.senzifox.foxyfriends.client.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.senzifox.foxyfriends.FoxyFriends;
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
	public static final RenderStateDataKey<Boolean> WORN = RenderStateDataKey.create(() -> "foxyfriends:saddlebags_worn");
	private static final ModelLayerLocation LAYER = new ModelLayerLocation(FoxyFriends.id("fox_saddlebags"), "main");
	private static final Identifier TEXTURE = FoxyFriends.id("textures/entity/fox/saddlebags/fox_saddlebags.png");
	private static final int UNDYED_COLOR = -1;
	private static final int ORDER = 4;
	private final FoxSaddlebagsModel model;

	public FoxSaddlebagsLayer(RenderLayerParent<FoxRenderState, FoxModel> renderer, EntityRendererProvider.Context context) {
		super(renderer);
		model = new FoxSaddlebagsModel(context.bakeLayer(LAYER));
	}

	public static void registerModelLayers() {
		ModelLayerRegistry.registerModelLayer(LAYER, FoxSaddlebagsModel::createLayer);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, FoxRenderState state, float yRot, float xRot) {
		if (!Boolean.TRUE.equals(state.getData(WORN)) || state.isBaby || state.isInvisible) {
			return;
		}

		submitNodeCollector.order(ORDER)
			.submitModel(
				model,
				state,
				poseStack,
				RenderTypes.entityCutout(TEXTURE),
				lightCoords,
				OverlayTexture.NO_OVERLAY,
				UNDYED_COLOR,
				null,
				state.outlineColor
			);
	}
}
