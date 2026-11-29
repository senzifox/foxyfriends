package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;

public final class FoxSaddlebags {
	public static final EquipmentSlot SLOT = EquipmentSlot.SADDLE;
	public static final Item FOX_SADDLEBAGS = register();

	private FoxSaddlebags() {
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.insertAfter(Items.SADDLE, FOX_SADDLEBAGS));
	}

	public static boolean isSaddlebags(ItemStack stack) {
		return stack.is(FOX_SADDLEBAGS);
	}

	private static Item register() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FoxyFriends.id("fox_saddlebags"));
		Item.Properties properties = new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
			.component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(SLOT)
					.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
					.setAllowedEntities(EntityTypes.FOX)
					.setDispensable(false)
					.setCanBeSheared(true)
					.setShearingSound(SoundEvents.SADDLE_UNEQUIP)
					.build()
			)
			.setId(key);
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties));
	}
}
