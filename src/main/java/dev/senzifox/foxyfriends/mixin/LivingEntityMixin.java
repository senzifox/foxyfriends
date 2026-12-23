package dev.senzifox.foxyfriends.mixin;

import dev.senzifox.foxyfriends.care.FoxCare;
import dev.senzifox.foxyfriends.mouth.FoxMouth;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import dev.senzifox.foxyfriends.wounded.FoxWounds;
import net.minecraft.server.level.ServerLevel;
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

	@Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
	private void foxyfriends$saveFoxFromDeath(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof Fox fox)) {
			return;
		}

		if (cir.getReturnValueZ()) {
			FoxCare.onSavedByTotem(fox);
		} else if (FoxWounds.tryWound(fox, source)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "die", at = @At("HEAD"))
	private void foxyfriends$announceFoxDeath(DamageSource source, CallbackInfo ci) {
		if ((Object) this instanceof Fox fox) {
			FoxOwnership.announceDeath(fox);
		}
	}

	@Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$protectWoundedFox(ServerLevel level, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Fox fox && FoxWounds.isProtectedFrom(fox, source)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$hideWoundedFoxFromEnemies(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Fox fox && FoxWounds.isWounded(fox)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "heal", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$keepWoundedFoxDown(float amount, CallbackInfo ci) {
		if ((Object) this instanceof Fox fox && FoxWounds.isWounded(fox)) {
			ci.cancel();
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
