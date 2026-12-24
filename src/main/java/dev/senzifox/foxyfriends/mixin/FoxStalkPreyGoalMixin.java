package dev.senzifox.foxyfriends.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.senzifox.foxyfriends.defense.FoxPounce;
import net.minecraft.world.entity.animal.fox.Fox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$StalkPreyGoal")
public abstract class FoxStalkPreyGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@ModifyExpressionValue(method = "canUse", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z"))
	private boolean foxyfriends$stalkEnemiesWithMace(boolean isPrey) {
		return isPrey || FoxPounce.canPounceOnEnemy(this$0);
	}
}
