package dev.senzifox.foxyfriends.armor;

import dev.senzifox.foxyfriends.taming.FoxOwnership;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class FoxArmorMending {
	private static final double RANGE = 16.0;

	private FoxArmorMending() {
	}

	public static Optional<EnchantedItemInUse> pickRepairTarget(
		DataComponentType<?> component,
		LivingEntity player,
		Predicate<ItemStack> filter,
		Supplier<Optional<EnchantedItemInUse>> vanilla
	) {
		List<EnchantedItemInUse> foxArmor = player.level()
			.getEntitiesOfClass(Fox.class, player.getBoundingBox().inflate(RANGE), fox -> fox.isAlive() && FoxOwnership.isOwnedBy(fox, player))
			.stream()
			.flatMap(fox -> itemsWith(component, fox, EquipmentSlot.BODY, filter).stream())
			.toList();
		if (foxArmor.isEmpty()) {
			return vanilla.get();
		}

		List<EnchantedItemInUse> candidates = new ArrayList<>(foxArmor);
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			candidates.addAll(itemsWith(component, player, slot, filter));
		}

		return Util.getRandomSafe(candidates, player.getRandom());
	}

	private static List<EnchantedItemInUse> itemsWith(DataComponentType<?> component, LivingEntity entity, EquipmentSlot slot, Predicate<ItemStack> filter) {
		ItemStack stack = entity.getItemBySlot(slot);
		if (stack.isEmpty() || !filter.test(stack)) {
			return List.of();
		}

		return stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
			.entrySet()
			.stream()
			.map(Object2IntMap.Entry::getKey)
			.filter(enchantment -> enchantment.value().effects().has(component) && enchantment.value().matchingSlot(slot))
			.map(enchantment -> new EnchantedItemInUse(stack, slot, entity))
			.toList();
	}
}
