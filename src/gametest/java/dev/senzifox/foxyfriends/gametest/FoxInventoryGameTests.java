package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.inventory.FoxInventory;
import dev.senzifox.foxyfriends.inventory.FoxMenu;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

public class FoxInventoryGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 1, 1);
	private static final int FIRST_STORAGE_SLOT = 3;

	@GameTest
	public void ownerOpensFoxInventory(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		besideFox(owner, fox);

		helper.assertTrue(FoxInventory.canOpen(owner, fox), "owner should open the fox inventory");
		helper.succeed();
	}

	@GameTest
	public void strangerCannotOpenFoxInventory(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, player(helper));
		Player stranger = player(helper);
		besideFox(stranger, fox);

		helper.assertFalse(FoxInventory.canOpen(stranger, fox), "stranger should not open the fox inventory");
		helper.succeed();
	}

	@GameTest
	public void ownerHangsSaddlebags(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);

		ItemStack left = use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);

		helper.assertTrue(hasSaddlebags(fox), "owner should hang saddlebags");
		helper.assertTrue(left.isEmpty(), "saddlebags should leave the hand");
		helper.succeed();
	}

	@GameTest
	public void strangerCannotHangSaddlebags(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, player(helper));

		ItemStack left = use(fox, player(helper), FoxSaddlebags.FOX_SADDLEBAGS);

		helper.assertFalse(hasSaddlebags(fox), "stranger should not hang saddlebags");
		helper.assertValueEqual(left.getCount(), 1, "saddlebags count");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsItemsSurviveReload(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);
		storageSlot(owner, fox, 4).setByPlayer(new ItemStack(Items.DIAMOND, 7));

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		fox.saveWithoutId(output);
		Fox loaded = EntityTypes.FOX.create(helper.getLevel(), EntitySpawnReason.LOAD);
		loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));

		ItemStack stored = storageSlot(owner, loaded, 4).getItem();
		helper.assertTrue(stored.is(Items.DIAMOND) && stored.getCount() == 7, "diamonds after reload");
		helper.assertTrue(loaded.getDropChances().isPreserved(FoxSaddlebags.SLOT), "saddlebags should still drop on death");
		helper.succeed();
	}

	@GameTest
	public void ownerShearsSaddlebagsWithItems(GameTestHelper helper) {
		Player owner = helper.makeMockServerPlayer(GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);
		storageSlot(owner, fox, 0).setByPlayer(new ItemStack(Items.EMERALD, 3));

		use(fox, owner, Items.SHEARS);

		helper.assertFalse(hasSaddlebags(fox), "owner should shear saddlebags off");
		assertDroppedWithEmeralds(helper, fox);
		helper.succeed();
	}

	@GameTest
	public void strangerCannotShearSaddlebags(GameTestHelper helper) {
		Player owner = helper.makeMockServerPlayer(GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);

		use(fox, helper.makeMockServerPlayer(GameType.SURVIVAL), Items.SHEARS);

		helper.assertTrue(hasSaddlebags(fox), "fox should keep its saddlebags");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsDropWithItemsOnDeath(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);
		storageSlot(owner, fox, 0).setByPlayer(new ItemStack(Items.EMERALD, 3));

		fox.kill(helper.getLevel());

		assertDroppedWithEmeralds(helper, fox);
		helper.succeed();
	}

	@GameTest
	public void storageRejectsShulkerBoxesAndSaddlebags(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);
		Slot slot = storageSlot(owner, fox, 0);

		helper.assertFalse(slot.mayPlace(new ItemStack(Items.SHULKER_BOX)), "shulker box in storage");
		helper.assertFalse(slot.mayPlace(new ItemStack(FoxSaddlebags.FOX_SADDLEBAGS)), "saddlebags in storage");
		helper.assertTrue(slot.mayPlace(new ItemStack(Items.BUNDLE)), "bundle in storage");
		helper.succeed();
	}

	@GameTest
	public void storageSizeFollowsSaddlebags(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		ItemStack stone = new ItemStack(Items.COBBLESTONE);

		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS);
		helper.assertTrue(storageSlot(owner, fox, 4).mayPlace(stone), "fifth slot of small saddlebags");
		helper.assertFalse(storageSlot(owner, fox, 5).mayPlace(stone), "sixth slot of small saddlebags");

		fox.setItemSlot(FoxSaddlebags.SLOT, new ItemStack(FoxSaddlebags.LARGE_FOX_SADDLEBAGS));
		helper.assertTrue(storageSlot(owner, fox, 14).mayPlace(stone), "last slot of large saddlebags");
		helper.succeed();
	}

	private static Player player(GameTestHelper helper) {
		return helper.makeMockPlayer(GameType.SURVIVAL);
	}

	private static Fox spawnTamed(GameTestHelper helper, Player owner) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setAge(0);
		fox.setNoAi(true);
		FoxOwnership.tame(fox, owner);
		return fox;
	}

	private static void besideFox(Player player, Fox fox) {
		player.setPos(fox.position().add(1.0, 0.0, 0.0));
	}

	private static ItemStack use(Fox fox, Player player, Item item) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		player.interactOn(fox, InteractionHand.MAIN_HAND, Vec3.ZERO);
		return player.getItemInHand(InteractionHand.MAIN_HAND);
	}

	private static boolean hasSaddlebags(Fox fox) {
		return FoxSaddlebags.isSaddlebags(fox.getItemBySlot(FoxSaddlebags.SLOT));
	}

	private static Slot storageSlot(Player owner, Fox fox, int index) {
		return new FoxMenu(0, owner.getInventory(), fox).getSlot(FIRST_STORAGE_SLOT + index);
	}

	private static void assertDroppedWithEmeralds(GameTestHelper helper, Fox fox) {
		List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(
			ItemEntity.class,
			fox.getBoundingBox().inflate(2.0),
			drop -> FoxSaddlebags.isSaddlebags(drop.getItem())
		);
		helper.assertValueEqual(drops.size(), 1, "dropped saddlebags");
		int emeralds = drops.getFirst().getItem()
			.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
			.nonEmptyItemCopyStream()
			.filter(stack -> stack.is(Items.EMERALD))
			.mapToInt(ItemStack::getCount)
			.sum();
		helper.assertValueEqual(emeralds, 3, "emeralds inside dropped saddlebags");
	}
}
