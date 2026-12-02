package dev.senzifox.foxyfriends.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.senzifox.foxyfriends.client.armor.FoxArmorLayer;
import dev.senzifox.foxyfriends.client.collar.FoxCollarLayer;
import dev.senzifox.foxyfriends.client.inventory.FoxSaddlebagsLayer;
import dev.senzifox.foxyfriends.client.pat.FoxPatAnimation;
import dev.senzifox.foxyfriends.client.species.FoxSpeciesTextures;
import dev.senzifox.foxyfriends.collar.FoxCollar;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import dev.senzifox.foxyfriends.species.FoxSpeciesData;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.fox.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoxRenderer.class)
public abstract class FoxRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/fox/Fox;Lnet/minecraft/client/renderer/entity/state/FoxRenderState;F)V", at = @At("TAIL"))
	private void foxyfriends$extractGear(Fox fox, FoxRenderState state, float partialTicks, CallbackInfo ci) {
		state.setData(FoxCollarLayer.COLLAR_COLOR, FoxOwnership.isTame(fox) ? FoxCollar.getColor(fox) : null);
		state.setData(FoxCollarLayer.COLLAR_GLOWING, FoxCollar.isGlowing(fox));
		state.setData(FoxArmorLayer.BODY_ARMOR, fox.getBodyArmorItem().copy());
		state.setData(FoxSaddlebagsLayer.WORN, FoxSaddlebags.isSaddlebags(fox.getItemBySlot(FoxSaddlebags.SLOT)));
		state.setData(FoxPatAnimation.SQUASH, FoxPatAnimation.squash(fox, partialTicks));
		state.setData(FoxSpeciesTextures.SPECIES, FoxSpeciesData.get(fox));
		state.setData(FoxSpeciesTextures.ALBINO, FoxSpeciesData.isAlbino(fox));
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/FoxRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$speciesTexture(FoxRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = FoxSpeciesTextures.get(state);
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}

	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/FoxRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
	private void foxyfriends$squashWhenPatted(FoxRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
		FoxPatAnimation.apply(state, poseStack);
	}
}
