package dev.senzifox.foxyfriends.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.client.render.FoxLayerRendering;
import dev.senzifox.foxyfriends.client.render.RenderStateKey;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;

public class FoxArmorLayer extends RenderLayer<FoxRenderState, FoxModel> {
	public static final RenderStateKey<ItemStack> BODY_ARMOR = RenderStateKey.create("foxyfriends:body_armor");
	private static final String OVERLAY_SUFFIX = "_overlay";
	private static final int UNDYED_COLOR = -1;
	private static final int BASE_ORDER = 3;
	private static final int GLINT_ORDER = 4;
	private static final int OVERLAY_ORDER = 5;

	public FoxArmorLayer(RenderLayerParent<FoxRenderState, FoxModel> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, FoxRenderState state, float yRot, float xRot) {
		ItemStack armor = BODY_ARMOR.get(state);
		if (armor == null || !FoxArmor.isOwnArmor(armor) || state.isBaby || state.isInvisible) {
			return;
		}

		Equippable equippable = armor.get(DataComponents.EQUIPPABLE);
		if (equippable == null || equippable.assetId().isEmpty()) {
			return;
		}

		Identifier asset = equippable.assetId().get().identifier();
		boolean isLeather = armor.is(FoxArmor.LEATHER_FOX_ARMOR.get());
		int baseColor = isLeather ? DyedItemColor.getOrDefault(armor, DyedItemColor.LEATHER_COLOR) : UNDYED_COLOR;
		FoxLayerRendering.submit(submitNodeCollector, BASE_ORDER, this.getParentModel(), state, poseStack, baseType(armor, texture(asset, "")), lightCoords, baseColor);
		//? if <26.3 {
		/*if (armor.hasFoil()) {
			FoxLayerRendering.submit(submitNodeCollector, GLINT_ORDER, this.getParentModel(), state, poseStack, RenderTypes.armorEntityGlint(), lightCoords, baseColor);
		}
		*///?}
		if (isLeather) {
			FoxLayerRendering.submit(submitNodeCollector, OVERLAY_ORDER, this.getParentModel(), state, poseStack, RenderTypes.entityCutout(texture(asset, OVERLAY_SUFFIX)), lightCoords, UNDYED_COLOR);
		}
	}

	private static RenderType baseType(ItemStack armor, Identifier texture) {
		//? if >=26.3 {
		return armor.hasFoil() ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.entityCutout(texture);
		//?} else {
		/*return RenderTypes.entityCutout(texture);
		*///?}
	}

	private static Identifier texture(Identifier asset, String suffix) {
		return asset.withPath(path -> "textures/entity/fox/armor/" + path + suffix + ".png");
	}
}
