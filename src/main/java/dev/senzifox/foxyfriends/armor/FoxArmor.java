package dev.senzifox.foxyfriends.armor;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
//? if >=26.4 {
/*import net.minecraft.core.dispenser.DispenseBehaviorIds;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jspecify.annotations.Nullable;

public final class FoxArmor {
	public static final Supplier<Item> LEATHER_FOX_ARMOR = register("leather_fox_armor", ArmorMaterials.LEATHER, new Item.Properties());
	public static final Supplier<Item> COPPER_FOX_ARMOR = register("copper_fox_armor", ArmorMaterials.COPPER, new Item.Properties());
	public static final Supplier<Item> IRON_FOX_ARMOR = register("iron_fox_armor", ArmorMaterials.IRON, new Item.Properties());
	public static final Supplier<Item> GOLDEN_FOX_ARMOR = register("golden_fox_armor", ArmorMaterials.GOLD, new Item.Properties());
	public static final Supplier<Item> DIAMOND_FOX_ARMOR = register("diamond_fox_armor", ArmorMaterials.DIAMOND, new Item.Properties());
	public static final Supplier<Item> NETHERITE_FOX_ARMOR = register("netherite_fox_armor", ArmorMaterials.NETHERITE, new Item.Properties().fireResistant());
	private static final List<Supplier<Item>> ITEMS = List.of(
		LEATHER_FOX_ARMOR,
		COPPER_FOX_ARMOR,
		IRON_FOX_ARMOR,
		GOLDEN_FOX_ARMOR,
		DIAMOND_FOX_ARMOR,
		NETHERITE_FOX_ARMOR
	);
	private static final Map<Item, Supplier<Item>> HORSE_ARMOR_IN_CHESTS = Map.of(
		Items.COPPER_HORSE_ARMOR, COPPER_FOX_ARMOR,
		Items.IRON_HORSE_ARMOR, IRON_FOX_ARMOR,
		Items.GOLDEN_HORSE_ARMOR, GOLDEN_FOX_ARMOR,
		Items.DIAMOND_HORSE_ARMOR, DIAMOND_FOX_ARMOR
	);
	private static final float CHEST_LOOT_SHARE = 0.2F;

	private FoxArmor() {
	}

	public static void init() {
		LoaderPlatform.INSTANCE.addToCreativeTab(CreativeModeTabs.COMBAT, Items.WOLF_ARMOR, ITEMS);
		LoaderPlatform.INSTANCE.onLootGenerated(FoxArmor::shareHorseArmorInChests);
		LoaderPlatform.INSTANCE.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, FoxyFriends.id("heal"), () -> HealEffect.CODEC);
	}

	public static @Nullable InteractionResult interact(Fox fox, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!fox.isEquippableInSlot(stack, EquipmentSlot.BODY)
			|| fox.isBaby()
			|| !fox.getBodyArmorItem().isEmpty()
			|| !FoxOwnership.isOwnedBy(fox, player)) {
			return null;
		}

		if (!fox.level().isClientSide()) {
			fox.setItemSlot(EquipmentSlot.BODY, stack.copyWithCount(1));
			fox.setGuaranteedDrop(EquipmentSlot.BODY);
			stack.consume(1, player);
			if (player instanceof ServerPlayer serverPlayer) {
				FoxAdvancements.FOX_EQUIPMENT_CHANGED.trigger(serverPlayer, fox.getBodyArmorItem());
			}
		}

		return InteractionResult.SUCCESS;
	}

	public static boolean isFoxArmor(ItemStack stack) {
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null
			&& equippable.slot() == EquipmentSlot.BODY
			&& equippable.canBeEquippedBy(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(EntityTypes.FOX));
	}

	public static boolean isOwnArmor(ItemStack stack) {
		return ITEMS.stream().anyMatch(item -> stack.is(item.get()));
	}

	private static void shareHorseArmorInChests(Identifier tableId, LootContext context, List<ItemStack> drops) {
		if (!tableId.getPath().startsWith("chests/")) {
			return;
		}

		drops.replaceAll(stack -> {
			Supplier<Item> foxArmor = HORSE_ARMOR_IN_CHESTS.get(stack.getItem());
			return foxArmor != null && context.getRandom().nextFloat() < CHEST_LOOT_SHARE ? stack.transmuteCopy(foxArmor.get()) : stack;
		});
	}

	private static Supplier<Item> register(String name, ArmorMaterial material, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FoxyFriends.id(name));
		ResourceKey<EquipmentAsset> asset = ResourceKey.create(EquipmentAssets.ROOT_ID, FoxyFriends.id(material.assetId().identifier().getPath()));
		return LoaderPlatform.INSTANCE.register(BuiltInRegistries.ITEM, key.identifier(), () -> new Item(properties
			.durability(ArmorType.BODY.getDurability(material.durability()))
			.repairable(material.repairIngredient())
			.enchantable(material.enchantmentValue())
			.attributes(material.createAttributes(ArmorType.BODY))
			.component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(EquipmentSlot.BODY)
					.setEquipSound(material.equipSound())
					.setAsset(asset)
					.setAllowedEntities(EntityTypes.FOX)
					.setCanBeSheared(true)
					//? if >=26.4 {
					/*.setShearingSound(SoundEvents.ARMOR_UNEQUIP_WOLF)
					*///?} else {
					.setShearingSound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_UNEQUIP_WOLF))
					//?}
					.build()
			)
			//? if >=26.4 {
			/*.dispensed(DispenseBehaviorIds.EQUIPMENT)
			*///?}
			.setId(key)));
	}
}
