package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

public final class FoxSaddlebags {
	public static final int ROW_SLOTS = 5;
	public static final int MAX_ROWS = 3;
	public static final int MAX_SLOTS = ROW_SLOTS * MAX_ROWS;
	public static final EquipmentSlot SLOT = EquipmentSlot.SADDLE;
	public static final Item FOX_SADDLEBAGS = register("fox_saddlebags");
	public static final Item LARGE_FOX_SADDLEBAGS = register("large_fox_saddlebags");

	private FoxSaddlebags() {
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.insertAfter(Items.SADDLE, FOX_SADDLEBAGS, LARGE_FOX_SADDLEBAGS));
	}

	public static @Nullable InteractionResult interact(Fox fox, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!isSaddlebags(stack)
			|| fox.isBaby()
			|| !fox.getItemBySlot(SLOT).isEmpty()
			|| !FoxOwnership.isOwnedBy(fox, player)) {
			return null;
		}

		if (!fox.level().isClientSide()) {
			fox.setItemSlot(SLOT, stack.copyWithCount(1));
			fox.setGuaranteedDrop(SLOT);
			fox.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value());
			stack.consume(1, player);
		}

		return InteractionResult.SUCCESS;
	}

	public static boolean isSaddlebags(ItemStack stack) {
		return rows(stack) > 0;
	}

	public static int rows(ItemStack stack) {
		if (stack.is(FOX_SADDLEBAGS)) {
			return 1;
		}

		return stack.is(LARGE_FOX_SADDLEBAGS) ? MAX_ROWS : 0;
	}

	public static int slots(ItemStack stack) {
		return rows(stack) * ROW_SLOTS;
	}

	public static boolean canStore(ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems() && !isSaddlebags(stack);
	}

	private static Item register(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FoxyFriends.id(name));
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
