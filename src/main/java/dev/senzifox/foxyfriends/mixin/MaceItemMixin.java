package dev.senzifox.foxyfriends.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.senzifox.foxyfriends.defense.FoxPounce;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MaceItem.class)
public abstract class MaceItemMixin {
	@ModifyReturnValue(method = "knockbackPredicate", at = @At("RETURN"))
	private static Predicate<LivingEntity> foxyfriends$spareFoxOwnerAndPets(Predicate<LivingEntity> knockedBack, Entity attacker) {
		return knockedBack.and(nearby -> !FoxPounce.isSparedFromKnockback(attacker, nearby));
	}
}
