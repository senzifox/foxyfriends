package dev.senzifox.foxyfriends.client.collar;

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
//? if >=26.4 {
/*import net.minecraft.util.CommonColors;
*///?}
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.DyeColor;

public class FoxCollarLayer extends RenderLayer<FoxRenderState, FoxModel> {
	public static final RenderStateKey<DyeColor> COLLAR_COLOR = RenderStateKey.create("foxyfriends:collar_color");
	public static final RenderStateKey<Boolean> COLLAR_GLOWING = RenderStateKey.create("foxyfriends:collar_glowing");
	private static final Identifier COLLAR_LOCATION = FoxyFriends.id("textures/entity/fox/collar.png");
	private static final Identifier BABY_COLLAR_LOCATION = FoxyFriends.id("textures/entity/fox/collar_baby.png");

	public FoxCollarLayer(RenderLayerParent<FoxRenderState, FoxModel> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, FoxRenderState state, float yRot, float xRot) {
		DyeColor collarColor = COLLAR_COLOR.get(state);
		if (collarColor != null && !state.isInvisible) {
			Identifier collarLocation = state.isBaby ? BABY_COLLAR_LOCATION : COLLAR_LOCATION;
			int collarLight = Boolean.TRUE.equals(COLLAR_GLOWING.get(state)) ? LightCoordsUtil.FULL_BRIGHT : lightCoords;
			submitNodeCollector.order(1)
				.submitModel(
					this.getParentModel(),
					state,
					poseStack,
					RenderTypes.entityCutout(collarLocation),
					collarLight,
					OverlayTexture.NO_OVERLAY,
					//? if >=26.4 {
					/*CommonColors.TEXTURE_TINT_COLORS.pick(collarColor),
					*///?} else {
					collarColor.getTextureDiffuseColor(),
					//?}
					null,
					state.outlineColor
				);
		}
	}
}
