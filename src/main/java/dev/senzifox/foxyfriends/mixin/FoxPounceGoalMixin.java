package dev.senzifox.foxyfriends.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.senzifox.foxyfriends.defense.FoxPounce;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.MaceItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Fox.FoxPounceGoal.class)
public abstract class FoxPounceGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@Inject(method = "start", at = @At("TAIL"))
	private void foxyfriends$leadMovingEnemy(CallbackInfo ci) {
		LivingEntity target = this$0.getTarget();
		if (target != null && FoxPounce.canPounceOnEnemy(this$0)) {
			FoxPounce.leapAhead(this$0, target);
		}
	}

	@ModifyReturnValue(method = "canContinueToUse", at = @At("RETURN"))
	private boolean foxyfriends$endEnemyPounceOnLanding(boolean isPouncing) {
		return isPouncing && !(this$0.onGround() && FoxPounce.canPounceOnEnemy(this$0));
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/fox/Fox;doHurtTarget(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean foxyfriends$strikeEnemyOnlyWhileFalling(Fox fox, ServerLevel level, Entity target, Operation<Boolean> strike) {
		return (!FoxPounce.canPounceOnEnemy(fox) || MaceItem.canSmashAttack(fox)) && strike.call(fox, level, target);
	}
}
