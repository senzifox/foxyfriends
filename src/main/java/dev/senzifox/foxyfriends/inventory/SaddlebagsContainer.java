package dev.senzifox.foxyfriends.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

final class SaddlebagsContainer implements Container {
	private final Fox fox;
	private final NonNullList<ItemStack> items = NonNullList.withSize(FoxSaddlebags.SLOTS, ItemStack.EMPTY);
	private ItemStack loadedBag = ItemStack.EMPTY;
	private ItemContainerContents loadedContents = ItemContainerContents.EMPTY;

	SaddlebagsContainer(Fox fox) {
		this.fox = fox;
	}

	boolean hasBag() {
		return FoxSaddlebags.isSaddlebags(bag());
	}

	@Override
	public int getContainerSize() {
		return FoxSaddlebags.SLOTS;
	}

	@Override
	public boolean isEmpty() {
		return items().stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(int slot) {
		return items().get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack removed = ContainerHelper.removeItem(items(), slot, count);
		save();
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack removed = ContainerHelper.takeItem(items(), slot);
		save();
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (hasBag()) {
			items().set(slot, stack);
			save();
		}
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return hasBag() && FoxSaddlebags.canStore(stack);
	}

	@Override
	public void setChanged() {
		save();
	}

	@Override
	public boolean stillValid(Player player) {
		return hasBag();
	}

	@Override
	public void clearContent() {
		items().clear();
		save();
	}

	private ItemStack bag() {
		return fox.getItemBySlot(FoxSaddlebags.SLOT);
	}

	private NonNullList<ItemStack> items() {
		ItemStack bag = bag();
		ItemContainerContents contents = bag.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		if (bag != loadedBag || !contents.equals(loadedContents)) {
			items.clear();
			if (FoxSaddlebags.isSaddlebags(bag)) {
				contents.copyInto(items);
			}

			loadedBag = bag;
			loadedContents = contents;
		}

		return items;
	}

	private void save() {
		ItemStack bag = bag();
		if (bag != loadedBag || !FoxSaddlebags.isSaddlebags(bag)) {
			return;
		}

		ItemContainerContents contents = ItemContainerContents.fromItems(items);
		if (!contents.equals(loadedContents)) {
			bag.set(DataComponents.CONTAINER, contents);
			loadedContents = contents;
		}
	}
}
