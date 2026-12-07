package dev.senzifox.foxyfriends.armor;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record HealEffect(LevelBasedValue amount, LevelBasedValue interval) implements EnchantmentEntityEffect {
	public static final MapCodec<HealEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		LevelBasedValue.CODEC.fieldOf("amount").forGetter(HealEffect::amount),
		LevelBasedValue.CODEC.fieldOf("interval").forGetter(HealEffect::interval)
	).apply(instance, HealEffect::new));

	@Override
	public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
		int ticks = Math.max(1, Math.round(interval.calculate(enchantmentLevel)));
		if (entity instanceof LivingEntity living && living.tickCount % ticks == 0) {
			living.heal(amount.calculate(enchantmentLevel));
		}
	}

	@Override
	public MapCodec<HealEffect> codec() {
		return CODEC;
	}
}
