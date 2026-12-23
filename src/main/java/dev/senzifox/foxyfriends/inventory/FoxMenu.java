package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.mouth.FoxMouth;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
//? if >=26.4 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class FoxMenu extends AbstractContainerMenu {
	public static final int STORAGE_LEFT = 79;
	public static final int STORAGE_TOP = 17;
	private static final Identifier MOUTH_ICON = FoxyFriends.id("container/slot/fox_mouth");
	private static final Identifier ARMOR_ICON = FoxyFriends.id("container/slot/fox_armor");
	private static final Identifier SADDLEBAGS_ICON = FoxyFriends.id("container/slot/fox_bag");
	private static final double MAX_DISTANCE = 8.0;
	private static final int SLOT_SIZE = 18;
	private static final int STORAGE_START = 3;
	private static final int PLAYER_INVENTORY_START = STORAGE_START + FoxSaddlebags.SLOTS;
	private static final int HOTBAR_START = PLAYER_INVENTORY_START + 27;
	private static final int HOTBAR_END = HOTBAR_START + 9;
	private final Fox fox;
	private final Slot mouthSlot;
	private final Slot armorSlot;
	private final Slot saddlebagsSlot;

	public FoxMenu(int containerId, Inventory inventory, Fox fox) {
		this(containerId, inventory, fox, new SaddlebagsContainer(fox));
	}

	FoxMenu(int containerId, Inventory inventory, Fox fox, Container storage) {
		super(FoxInventory.MENU.get(), containerId);
		this.fox = fox;
		mouthSlot = addSlot(new MouthSlot(fox, 8, 18));
		armorSlot = addSlot(new AdultEquipmentSlot(fox, inventory.player, EquipmentSlot.BODY, 8, 36, ARMOR_ICON));
		saddlebagsSlot = addSlot(new AdultEquipmentSlot(fox, inventory.player, FoxSaddlebags.SLOT, 8, 54, SADDLEBAGS_ICON));
		for (int i = 0; i < FoxSaddlebags.SLOTS; i++) {
			addSlot(new StorageSlot(fox, inventory.player, storage, i, STORAGE_LEFT + 1 + i * SLOT_SIZE, STORAGE_TOP + 1));
		}

		addStandardInventorySlots(inventory, 8, 84);
	}

	public Fox fox() {
		return fox;
	}

	public List<Slot> foxSlots() {
		return List.of(mouthSlot, armorSlot, saddlebagsSlot);
	}

	public boolean hasSaddlebags() {
		return !fox.isBaby() && FoxSaddlebags.wears(fox);
	}

	@Override
	public boolean stillValid(Player player) {
		return fox.isAlive()
			&& player.level() == fox.level()
			&& player.closerThan(fox, MAX_DISTANCE)
			&& FoxOwnership.isOwnedBy(fox, player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		boolean movedIntoFox = index >= PLAYER_INVENTORY_START && moveIntoFox(stack);
		if (!movedIntoFox && !moveOut(stack, index)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return movedIntoFox ? ItemStack.EMPTY : original;
	}

	private boolean moveIntoFox(ItemStack stack) {
		return moveIntoEmpty(stack, armorSlot)
			|| moveIntoEmpty(stack, saddlebagsSlot)
			|| hasSaddlebags() && FoxSaddlebags.canStore(stack) && moveItemStackTo(stack, STORAGE_START, PLAYER_INVENTORY_START, false);
	}

	private boolean moveIntoEmpty(ItemStack stack, Slot target) {
		return !target.hasItem() && target.mayPlace(stack) && moveItemStackTo(stack, target.index, target.index + 1, false);
	}

	private boolean moveOut(ItemStack stack, int index) {
		if (index < PLAYER_INVENTORY_START) {
			return moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, true);
		}

		if (index < HOTBAR_START) {
			return moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false);
		}

		return moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_START, false);
	}

	private static final class MouthSlot extends Slot {
		private final Fox fox;

		private MouthSlot(Fox fox, int x, int y) {
			//? if >=26.4 {
			/*super(fox.createEquipmentSlotContainer(EquipmentSlot.MAINHAND), 0, x, y, Slot.Section.EQUIPMENT);
			*///?} else {
			super(fox.createEquipmentSlotContainer(EquipmentSlot.MAINHAND), 0, x, y);
			//?}
			this.fox = fox;
		}

		@Override
		public void setByPlayer(ItemStack stack, ItemStack previous) {
			super.setByPlayer(stack, previous);
			FoxMouth.rememberOwnerItem(fox);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return !FoxArmor.isFoxArmor(stack) && !FoxSaddlebags.isSaddlebags(stack);
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public Identifier getNoItemIcon() {
			return MOUTH_ICON;
		}
	}

	private static void equipmentChanged(Player player, ItemStack equipment) {
		if (player instanceof ServerPlayer serverPlayer && !equipment.isEmpty()) {
			FoxAdvancements.FOX_EQUIPMENT_CHANGED.trigger(serverPlayer, equipment);
		}
	}

	private static final class AdultEquipmentSlot extends Slot {
		private final Fox fox;
		private final Player player;
		private final EquipmentSlot equipmentSlot;
		private final Identifier emptyIcon;

		private AdultEquipmentSlot(Fox fox, Player player, EquipmentSlot equipmentSlot, int x, int y, Identifier emptyIcon) {
			//? if >=26.4 {
			/*super(fox.createEquipmentSlotContainer(equipmentSlot), 0, x, y, Slot.Section.EQUIPMENT);
			*///?} else {
			super(fox.createEquipmentSlotContainer(equipmentSlot), 0, x, y);
			//?}
			this.fox = fox;
			this.player = player;
			this.equipmentSlot = equipmentSlot;
			this.emptyIcon = emptyIcon;
		}

		@Override
		public void setByPlayer(ItemStack stack, ItemStack previous) {
			fox.onEquipItem(equipmentSlot, previous, stack);
			super.setByPlayer(stack, previous);
			equipmentChanged(player, getItem());
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return !fox.isBaby() && fox.isEquippableInSlot(stack, equipmentSlot);
		}

		@Override
		public boolean mayPickup(Player taker) {
			ItemStack equipped = getItem();
			boolean isBound = !equipped.isEmpty() && !taker.isCreative() && EnchantmentHelper.has(equipped, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
			return !isBound && super.mayPickup(taker);
		}

		@Override
		public boolean isActive() {
			return !fox.isBaby();
		}

		@Override
		public Identifier getNoItemIcon() {
			return emptyIcon;
		}

		//? if >=26.4 {
		/*@Override
		public Component getNarrationName() {
			return Component.translatable("narration.slot.name." + equipmentSlot.getName());
		}
		*///?}
	}

	private static final class StorageSlot extends Slot {
		private final Fox fox;
		private final Player player;

		private StorageSlot(Fox fox, Player player, Container storage, int index, int x, int y) {
			//? if >=26.4 {
			/*super(storage, index, x, y, Slot.Section.CONTAINER);
			*///?} else {
			super(storage, index, x, y);
			//?}
			this.fox = fox;
			this.player = player;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			equipmentChanged(player, fox.getItemBySlot(FoxSaddlebags.SLOT));
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return isActive() && FoxSaddlebags.canStore(stack);
		}

		@Override
		public boolean isActive() {
			return !fox.isBaby() && FoxSaddlebags.wears(fox);
		}
	}
}
