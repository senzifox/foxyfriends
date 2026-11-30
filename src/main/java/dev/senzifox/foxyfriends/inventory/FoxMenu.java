package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.mouth.FoxMouth;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FoxMenu extends AbstractContainerMenu {
	public static final int STORAGE_LEFT = 79;
	public static final int STORAGE_TOP = 17;
	private static final Identifier MOUTH_ICON = FoxyFriends.id("container/slot/fox_mouth");
	private static final Identifier ARMOR_ICON = FoxyFriends.id("container/slot/fox_armor");
	private static final Identifier SADDLEBAGS_ICON = FoxyFriends.id("container/slot/fox_bag");
	private static final double MAX_DISTANCE = 8.0;
	private static final int SLOT_SIZE = 18;
	private static final int STORAGE_START = 3;
	private static final int PLAYER_INVENTORY_START = STORAGE_START + FoxSaddlebags.MAX_SLOTS;
	private static final int HOTBAR_START = PLAYER_INVENTORY_START + 27;
	private static final int HOTBAR_END = HOTBAR_START + 9;
	private final Fox fox;
	private final SaddlebagsContainer storage;
	private final Slot mouthSlot;
	private final Slot armorSlot;
	private final Slot saddlebagsSlot;

	public FoxMenu(int containerId, Inventory inventory, Fox fox) {
		super(FoxInventory.MENU, containerId);
		this.fox = fox;
		storage = new SaddlebagsContainer(fox);
		mouthSlot = addSlot(new MouthSlot(fox, 8, 18));
		armorSlot = addSlot(new AdultEquipmentSlot(fox, EquipmentSlot.BODY, 8, 36, ARMOR_ICON));
		saddlebagsSlot = addSlot(new AdultEquipmentSlot(fox, FoxSaddlebags.SLOT, 8, 54, SADDLEBAGS_ICON));
		for (int row = 0; row < FoxSaddlebags.MAX_ROWS; row++) {
			for (int column = 0; column < FoxSaddlebags.ROW_SLOTS; column++) {
				int index = row * FoxSaddlebags.ROW_SLOTS + column;
				addSlot(new StorageSlot(fox, storage, index, STORAGE_LEFT + 1 + column * SLOT_SIZE, STORAGE_TOP + 1 + row * SLOT_SIZE));
			}
		}

		addStandardInventorySlots(inventory, 8, 84);
	}

	public Fox fox() {
		return fox;
	}

	public List<Slot> foxSlots() {
		return List.of(mouthSlot, armorSlot, saddlebagsSlot);
	}

	public int storageRows() {
		return fox.isBaby() ? 0 : storage.slots() / FoxSaddlebags.ROW_SLOTS;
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
			|| storageRows() > 0 && FoxSaddlebags.canStore(stack) && moveItemStackTo(stack, STORAGE_START, STORAGE_START + storage.slots(), false);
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
			super(fox.createEquipmentSlotContainer(EquipmentSlot.MAINHAND), 0, x, y);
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

	private static final class AdultEquipmentSlot extends ArmorSlot {
		private final Fox fox;

		private AdultEquipmentSlot(Fox fox, EquipmentSlot slot, int x, int y, Identifier icon) {
			super(fox.createEquipmentSlotContainer(slot), fox, slot, 0, x, y, icon);
			this.fox = fox;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return !fox.isBaby() && super.mayPlace(stack);
		}

		@Override
		public boolean isActive() {
			return !fox.isBaby();
		}
	}

	private static final class StorageSlot extends Slot {
		private final Fox fox;
		private final SaddlebagsContainer storage;

		private StorageSlot(Fox fox, SaddlebagsContainer storage, int index, int x, int y) {
			super(storage, index, x, y);
			this.fox = fox;
			this.storage = storage;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return isActive() && storage.canPlaceItem(getContainerSlot(), stack);
		}

		@Override
		public boolean isActive() {
			return !fox.isBaby() && getContainerSlot() < storage.slots();
		}
	}
}
