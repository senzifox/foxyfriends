package dev.senzifox.foxyfriends.gametest;

import com.mojang.datafixers.util.Pair;
import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.inventory.FoxInventory;
import dev.senzifox.foxyfriends.inventory.FoxMenu;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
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
	private static final int SADDLEBAGS_SLOT = 2;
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

		ItemStack left = use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());

		helper.assertTrue(hasSaddlebags(fox), "owner should hang saddlebags");
		helper.assertTrue(left.isEmpty(), "saddlebags should leave the hand");
		helper.succeed();
	}

	@GameTest
	public void strangerCannotHangSaddlebags(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, player(helper));

		ItemStack left = use(fox, player(helper), FoxSaddlebags.FOX_SADDLEBAGS.get());

		helper.assertFalse(hasSaddlebags(fox), "stranger should not hang saddlebags");
		helper.assertValueEqual(left.getCount(), 1, "saddlebags count");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsItemsSurviveReload(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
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
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		storageSlot(owner, fox, 0).setByPlayer(new ItemStack(Items.EMERALD, 3));

		use(fox, owner, Items.SHEARS);

		helper.assertFalse(hasSaddlebags(fox), "owner should shear saddlebags off");
		assertDroppedWithEmeralds(helper, fox);
		helper.succeed();
	}

	@GameTest
	public void strangerCannotShearSaddlebags(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());

		use(fox, MockServerPlayers.create(helper, GameType.SURVIVAL), Items.SHEARS);

		helper.assertTrue(hasSaddlebags(fox), "fox should keep its saddlebags");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsDropWithItemsOnDeath(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		storageSlot(owner, fox, 0).setByPlayer(new ItemStack(Items.EMERALD, 3));

		fox.kill(helper.getLevel());

		assertDroppedWithEmeralds(helper, fox);
		helper.succeed();
	}

	@GameTest
	public void burnedSaddlebagsSpillTheirItems(GameTestHelper helper) {
		ItemStack bag = new ItemStack(FoxSaddlebags.FOX_SADDLEBAGS.get());
		bag.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.EMERALD, 3))));
		Vec3 pos = helper.absoluteVec(Vec3.atBottomCenterOf(FOX_POS));
		ItemEntity dropped = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, bag, 0.0, 0.0, 0.0);
		helper.getLevel().addFreshEntity(dropped);

		dropped.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lava(), 100.0F);

		int emeralds = helper.getLevel().getEntitiesOfClass(ItemEntity.class, dropped.getBoundingBox().inflate(2.0), drop -> drop.getItem().is(Items.EMERALD))
			.stream()
			.mapToInt(drop -> drop.getItem().getCount())
			.sum();
		helper.assertTrue(dropped.isRemoved(), "saddlebags should burn");
		helper.assertValueEqual(emeralds, 3, "emeralds spilled from burned saddlebags");
		helper.succeed();
	}

	@GameTest
	public void equipmentUpdateHidesSaddlebagsContentsButFoxKeepsThem(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		storageSlot(owner, fox, 0).setByPlayer(new ItemStack(Items.EMERALD, 3));

		ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(fox.getId(), List.of(Pair.of(FoxSaddlebags.SLOT, saddlebags(fox))));

		ItemStack sent = packet.getSlots().getFirst().getSecond();
		helper.assertTrue(FoxSaddlebags.isSaddlebags(sent), "packet should still show the saddlebags");
		helper.assertValueEqual(countInside(sent, Items.EMERALD), 0, "emeralds sent to nearby players");
		helper.assertValueEqual(countInside(saddlebags(fox), Items.EMERALD), 3, "emeralds left in the fox saddlebags");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsNeverNestInsideEachOther(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		Slot slot = storageSlot(owner, fox, 0);

		helper.assertTrue(slot.mayPlace(new ItemStack(Items.SHULKER_BOX)), "shulker box in storage");
		helper.assertTrue(slot.mayPlace(new ItemStack(Items.BUNDLE)), "bundle in storage");
		helper.assertFalse(slot.mayPlace(new ItemStack(FoxSaddlebags.FOX_SADDLEBAGS.get())), "saddlebags in storage");
		helper.assertFalse(FoxSaddlebags.FOX_SADDLEBAGS.get().canFitInsideContainerItems(), "saddlebags in shulker boxes and bundles");
		helper.succeed();
	}

	@GameTest
	public void saddlebagsTakenOffInWindowKeepTheirItems(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		FoxMenu menu = menu(owner, fox);
		menu.getSlot(FIRST_STORAGE_SLOT).setByPlayer(new ItemStack(Items.DIAMOND, 7));

		menu.clicked(SADDLEBAGS_SLOT, 0, ContainerInput.QUICK_MOVE, owner);

		helper.assertFalse(hasSaddlebags(fox), "saddlebags should leave the fox");
		helper.assertTrue(menu.getSlot(FIRST_STORAGE_SLOT).getItem().isEmpty(), "storage should be empty without saddlebags");
		ItemStack bag = inventoryStack(owner, FoxSaddlebags::isSaddlebags);
		helper.assertValueEqual(countInside(bag, Items.DIAMOND), 7, "diamonds inside taken saddlebags");
		helper.succeed();
	}

	@GameTest
	public void storageMergesAndGivesBackWithoutDuplicates(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		FoxMenu menu = menu(owner, fox);
		menu.getSlot(FIRST_STORAGE_SLOT).setByPlayer(new ItemStack(Items.DIAMOND, 7));

		menu.setCarried(new ItemStack(Items.DIAMOND, 5));
		menu.clicked(FIRST_STORAGE_SLOT, 0, ContainerInput.PICKUP, owner);
		helper.assertTrue(menu.getCarried().isEmpty(), "carried diamonds should go into storage");
		helper.assertValueEqual(countInside(saddlebags(fox), Items.DIAMOND), 12, "diamonds inside after merge");

		menu.clicked(FIRST_STORAGE_SLOT, 0, ContainerInput.PICKUP, owner);
		helper.assertValueEqual(menu.getCarried().getCount(), 12, "carried diamonds after taking");
		helper.assertValueEqual(countInside(saddlebags(fox), Items.DIAMOND), 0, "diamonds inside after taking");
		helper.succeed();
	}

	@GameTest
	public void windowOfDeadFoxGivesNothing(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		use(fox, owner, FoxSaddlebags.FOX_SADDLEBAGS.get());
		FoxMenu menu = menu(owner, fox);
		menu.getSlot(FIRST_STORAGE_SLOT).setByPlayer(new ItemStack(Items.EMERALD, 3));

		fox.kill(helper.getLevel());
		menu.clicked(FIRST_STORAGE_SLOT, 0, ContainerInput.PICKUP, owner);
		menu.clicked(FIRST_STORAGE_SLOT, 0, ContainerInput.QUICK_MOVE, owner);

		helper.assertFalse(menu.stillValid(owner), "window of a dead fox should close");
		helper.assertTrue(menu.getCarried().isEmpty(), "nothing should be carried from a dead fox");
		helper.assertTrue(inventoryStack(owner, stack -> stack.is(Items.EMERALD)).isEmpty(), "no emeralds in the owner inventory");
		assertDroppedWithEmeralds(helper, fox);
		helper.succeed();
	}

	@GameTest
	public void shiftClickSortsItemsIntoFox(GameTestHelper helper) {
		Player owner = player(helper);
		Fox fox = spawnTamed(helper, owner);
		FoxMenu menu = menu(owner, fox);

		shiftClickFromInventory(menu, owner, 0, new ItemStack(Items.STICK));
		helper.assertTrue(mouth(fox).isEmpty(), "shift-click should never fill the mouth");

		shiftClickFromInventory(menu, owner, 1, new ItemStack(FoxSaddlebags.FOX_SADDLEBAGS.get()));
		helper.assertTrue(hasSaddlebags(fox), "saddlebags should go onto the fox");

		shiftClickFromInventory(menu, owner, 2, new ItemStack(FoxArmor.IRON_FOX_ARMOR.get()));
		helper.assertTrue(fox.getBodyArmorItem().is(FoxArmor.IRON_FOX_ARMOR.get()), "armor should go onto the fox");

		shiftClickFromInventory(menu, owner, 3, new ItemStack(Items.COBBLESTONE, 16));
		helper.assertTrue(menu.getSlot(FIRST_STORAGE_SLOT).getItem().is(Items.COBBLESTONE), "cobblestone should go into storage");

		shiftClickFromInventory(menu, owner, 4, new ItemStack(FoxSaddlebags.FOX_SADDLEBAGS.get()));
		for (int i = 0; i < FoxSaddlebags.SLOTS; i++) {
			helper.assertFalse(FoxSaddlebags.isSaddlebags(menu.getSlot(FIRST_STORAGE_SLOT + i).getItem()), "second saddlebags in storage");
		}

		helper.assertTrue(mouth(fox).isEmpty(), "shift-click should never fill the mouth");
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

	private static ItemStack saddlebags(Fox fox) {
		return fox.getItemBySlot(FoxSaddlebags.SLOT);
	}

	private static ItemStack mouth(Fox fox) {
		return fox.getItemBySlot(EquipmentSlot.MAINHAND);
	}

	private static FoxMenu menu(Player owner, Fox fox) {
		return new FoxMenu(0, owner.getInventory(), fox);
	}

	private static Slot storageSlot(Player owner, Fox fox, int index) {
		return menu(owner, fox).getSlot(FIRST_STORAGE_SLOT + index);
	}

	private static void shiftClickFromInventory(FoxMenu menu, Player owner, int inventoryIndex, ItemStack stack) {
		Inventory inventory = owner.getInventory();
		inventory.setItem(inventoryIndex, stack);
		Slot slot = menu.slots.stream()
			.filter(candidate -> candidate.container == inventory && candidate.getContainerSlot() == inventoryIndex)
			.findFirst()
			.orElseThrow();
		menu.clicked(slot.index, 0, ContainerInput.QUICK_MOVE, owner);
	}

	private static ItemStack inventoryStack(Player owner, Predicate<ItemStack> filter) {
		Inventory inventory = owner.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (filter.test(inventory.getItem(i))) {
				return inventory.getItem(i);
			}
		}

		return ItemStack.EMPTY;
	}

	private static int countInside(ItemStack bag, Item item) {
		return bag.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
			.nonEmptyItemCopyStream()
			.filter(stack -> stack.is(item))
			.mapToInt(ItemStack::getCount)
			.sum();
	}

	private static void assertDroppedWithEmeralds(GameTestHelper helper, Fox fox) {
		List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(
			ItemEntity.class,
			fox.getBoundingBox().inflate(2.0),
			drop -> FoxSaddlebags.isSaddlebags(drop.getItem())
		);
		helper.assertValueEqual(drops.size(), 1, "dropped saddlebags");
		helper.assertValueEqual(countInside(drops.getFirst().getItem(), Items.EMERALD), 3, "emeralds inside dropped saddlebags");
	}
}
