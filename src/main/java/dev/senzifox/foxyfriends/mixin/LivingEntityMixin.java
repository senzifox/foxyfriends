package dev.senzifox.foxyfriends.mixin;

import dev.senzifox.foxyfriends.care.FoxCare;
import dev.senzifox.foxyfriends.mouth.FoxMouth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Shadow
	protected abstract void doHurtEquipment(DamageSource source, float damage, EquipmentSlot... slots);

	@Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
	private void foxyfriends$rewardTotemSavingFox(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && (Object) this instanceof Fox fox) {
			FoxCare.onSavedByTotem(fox);
		}
	}

	@Inject(method = "setItemSlot", at = @At("HEAD"))
	private void foxyfriends$forgetOwnerItemInMouth(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
		if (slot == EquipmentSlot.MAINHAND && (Object) this instanceof Fox fox) {
			FoxMouth.forgetOwnerItem(fox);
		}
	}

	@Inject(method = "hurtArmor", at = @At("HEAD"))
	private void foxyfriends$wearFoxArmor(DamageSource source, float damage, CallbackInfo ci) {
		if ((Object) this instanceof Fox) {
			doHurtEquipment(source, damage, EquipmentSlot.BODY);
		}
	}
}
