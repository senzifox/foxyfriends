package dev.senzifox.foxyfriends.client.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.client.render.RenderStateKey;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FoxSaddlebagsLayer extends RenderLayer<FoxRenderState, FoxModel> {
	public static final RenderStateKey<Boolean> WORN = RenderStateKey.create("foxyfriends:saddlebags_worn");
	private static final Identifier TEXTURE = FoxyFriends.id("textures/entity/fox/saddlebags.png");
	private static final int UNDYED_COLOR = -1;
	private static final int ORDER = 2;

	public FoxSaddlebagsLayer(RenderLayerParent<FoxRenderState, FoxModel> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, FoxRenderState state, float yRot, float xRot) {
		if (!Boolean.TRUE.equals(WORN.get(state)) || state.isBaby || state.isInvisible) {
			return;
		}

		submitNodeCollector.order(ORDER)
			.submitModel(
				this.getParentModel(),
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
