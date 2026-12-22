package dev.senzifox.foxyfriends.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class FoxLayerRendering {
	private FoxLayerRendering() {
	}

	public static void submit(SubmitNodeCollector submitNodeCollector, int order, FoxModel model, FoxRenderState state, PoseStack poseStack, RenderType renderType, int lightCoords, int color) {
		submitNodeCollector.order(order)
			.submitModel(
				model,
				state,
				poseStack,
				renderType,
				lightCoords,
				OverlayTexture.NO_OVERLAY,
				color,
				null,
				state.outlineColor
				//? if <26.3 {
				/*, null
				*///?}
			);
	}
}
