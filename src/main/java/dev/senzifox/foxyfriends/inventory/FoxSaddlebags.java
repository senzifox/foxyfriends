package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

public final class FoxSaddlebags {
	public static final int SLOTS = 5;
	public static final EquipmentSlot SLOT = EquipmentSlot.SADDLE;
	public static final Supplier<Item> FOX_SADDLEBAGS = register();

	private FoxSaddlebags() {
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.insertAfter(Items.SADDLE, FOX_SADDLEBAGS.get()));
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
			if (player instanceof ServerPlayer serverPlayer) {
				FoxAdvancements.FOX_EQUIPMENT_CHANGED.trigger(serverPlayer, fox.getItemBySlot(SLOT));
			}
		}

		return InteractionResult.SUCCESS;
	}

	public static boolean isSaddlebags(ItemStack stack) {
		return stack.is(FOX_SADDLEBAGS.get());
	}

	public static boolean wears(Fox fox) {
		return isSaddlebags(fox.getItemBySlot(SLOT));
	}

	public static ItemStack withoutContents(ItemStack stack) {
		if (!isSaddlebags(stack)) {
			return stack;
		}

		ItemStack copy = stack.copy();
		copy.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		return copy;
	}

	public static boolean canStore(ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems() || stack.is(ItemTags.SHULKER_BOXES);
	}

	private static Supplier<Item> register() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FoxyFriends.id("fox_saddlebags"));
		return LoaderPlatform.INSTANCE.register(BuiltInRegistries.ITEM, key.identifier(), () -> new SaddlebagsItem(new Item.Properties()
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
			.setId(key)));
	}

	private static final class SaddlebagsItem extends Item {
		private SaddlebagsItem(Properties properties) {
			super(properties);
		}

		@Override
		public boolean canFitInsideContainerItems() {
			return false;
		}

		@Override
		public void onDestroyed(ItemEntity entity) {
			ItemContainerContents contents = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
			if (contents != null) {
				ItemUtils.onContainerDestroyed(entity, contents.nonEmptyItemCopyStream());
			}
		}
	}
}
