package dev.senzifox.foxyfriends.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.senzifox.foxyfriends.armor.FoxArmorMending;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
	@WrapOperation(
		method = "repairPlayerItems",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getRandomItemWith(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Ljava/util/Optional;"
		)
	)
	private Optional<EnchantedItemInUse> foxyfriends$mendOwnFoxArmor(
		DataComponentType<?> component,
		LivingEntity player,
		Predicate<ItemStack> filter,
		Operation<Optional<EnchantedItemInUse>> original
	) {
		return FoxArmorMending.pickRepairTarget(component, player, filter, () -> original.call(component, player, filter));
	}
}
