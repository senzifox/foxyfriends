package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

public class FoxArmorGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 0, 1);
	private static final BlockPos BABY_POS = new BlockPos(1, 0, 4);
	private static final int DISPENSE_TICKS = 10;
	private static final int DAMAGE = 100;
	private static final int EXPERIENCE = 10;

	@GameTest
	public void strangerCannotPutArmorOnFox(GameTestHelper helper) {
		Fox fox = spawnTame(helper, helper.makeMockPlayer(GameType.SURVIVAL));

		ItemStack armor = use(fox, helper.makeMockPlayer(GameType.SURVIVAL), FoxArmor.IRON_FOX_ARMOR.get());

		assertBare(helper, fox);
		helper.assertValueEqual(armor.getCount(), 1, "armor count");
		helper.succeed();
	}

	@GameTest
	public void dressedFoxKeepsItsArmor(GameTestHelper helper) {
		Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
		Fox fox = spawnTame(helper, owner);
		use(fox, owner, FoxArmor.IRON_FOX_ARMOR.get());

		ItemStack armor = use(fox, owner, FoxArmor.DIAMOND_FOX_ARMOR.get());

		helper.assertTrue(fox.getBodyArmorItem().is(FoxArmor.IRON_FOX_ARMOR.get()), "fox should keep iron armor");
		helper.assertValueEqual(armor.getCount(), 1, "armor count");
		helper.succeed();
	}

	@GameTest
	public void strangerCannotShearArmorOff(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTame(helper, owner);
		use(fox, owner, FoxArmor.GOLDEN_FOX_ARMOR.get());

		use(fox, MockServerPlayers.create(helper, GameType.SURVIVAL), Items.SHEARS);

		helper.assertTrue(fox.getBodyArmorItem().is(FoxArmor.GOLDEN_FOX_ARMOR.get()), "fox should keep golden armor");
		helper.succeed();
	}

	@GameTest
	public void ownerShearsArmorOff(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTame(helper, owner);
		use(fox, owner, FoxArmor.GOLDEN_FOX_ARMOR.get());

		use(fox, owner, Items.SHEARS);

		assertBare(helper, fox);
		List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(
			ItemEntity.class,
			fox.getBoundingBox().inflate(2.0),
			drop -> drop.getItem().is(FoxArmor.GOLDEN_FOX_ARMOR.get())
		);
		helper.assertValueEqual(drops.size(), 1, "dropped golden armor");
		helper.succeed();
	}

	@GameTest
	public void armorSurvivesReload(GameTestHelper helper) {
		Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
		Fox fox = spawnTame(helper, owner);
		use(fox, owner, FoxArmor.NETHERITE_FOX_ARMOR.get());

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		fox.saveWithoutId(output);
		Fox loaded = EntityTypes.FOX.create(helper.getLevel(), EntitySpawnReason.LOAD);
		loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));

		helper.assertTrue(loaded.getBodyArmorItem().is(FoxArmor.NETHERITE_FOX_ARMOR.get()), "armor after reload");
		helper.assertTrue(loaded.getDropChances().isPreserved(EquipmentSlot.BODY), "armor should still drop on death");
		helper.succeed();
	}

	@GameTest
	public void dispenserDressesTamedAdultFox(GameTestHelper helper) {
		Fox fox = spawnTame(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		fox.setNoAi(true);

		DispenserBlockEntity dispenser = dispense(helper, FOX_POS, FoxArmor.IRON_FOX_ARMOR.get());

		helper.runAfterDelay(DISPENSE_TICKS, () -> {
			helper.assertTrue(dispenser.isEmpty(), "dispenser should fire");
			helper.assertTrue(fox.getBodyArmorItem().is(FoxArmor.IRON_FOX_ARMOR.get()), "fox should wear iron armor");
			helper.succeed();
		});
	}

	@GameTest
	public void dispenserSkipWildAndBabyFoxes(GameTestHelper helper) {
		Fox wild = spawnAdult(helper);
		wild.setNoAi(true);
		Fox baby = helper.spawn(EntityTypes.FOX, BABY_POS);
		baby.setBaby(true);
		baby.setNoAi(true);
		FoxOwnership.tame(baby, helper.makeMockPlayer(GameType.SURVIVAL));

		DispenserBlockEntity wildDispenser = dispense(helper, FOX_POS, FoxArmor.IRON_FOX_ARMOR.get());
		DispenserBlockEntity babyDispenser = dispense(helper, BABY_POS, FoxArmor.IRON_FOX_ARMOR.get());

		helper.runAfterDelay(DISPENSE_TICKS, () -> {
			helper.assertTrue(wildDispenser.isEmpty() && babyDispenser.isEmpty(), "dispensers should fire");
			assertBare(helper, wild);
			assertBare(helper, baby);
			helper.succeed();
		});
	}

	@GameTest
	public void ownerExperienceMendsFoxArmor(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTame(helper, owner);
		ItemStack armor = wearDamagedMendingArmor(helper, fox);

		touchExperienceOrb(helper, owner, fox);

		helper.assertTrue(armor.getDamageValue() < DAMAGE, "owner experience should mend fox armor");
		helper.succeed();
	}

	@GameTest
	public void strangerExperienceDoesNotMendFoxArmor(GameTestHelper helper) {
		Fox fox = spawnTame(helper, MockServerPlayers.create(helper, GameType.SURVIVAL));
		ItemStack armor = wearDamagedMendingArmor(helper, fox);

		touchExperienceOrb(helper, MockServerPlayers.create(helper, GameType.SURVIVAL), fox);

		helper.assertValueEqual(armor.getDamageValue(), DAMAGE, "fox armor damage");
		helper.succeed();
	}

	private static ItemStack wearDamagedMendingArmor(GameTestHelper helper, Fox fox) {
		ItemStack armor = new ItemStack(FoxArmor.IRON_FOX_ARMOR.get());
		armor.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING), 1);
		armor.setDamageValue(DAMAGE);
		fox.setItemSlot(EquipmentSlot.BODY, armor);
		return fox.getBodyArmorItem();
	}

	private static void touchExperienceOrb(GameTestHelper helper, Player player, Fox fox) {
		player.setPos(fox.position());
		new ExperienceOrb(helper.getLevel(), fox.getX(), fox.getY(), fox.getZ(), EXPERIENCE).playerTouch(player);
	}

	private static Fox spawnAdult(GameTestHelper helper) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setAge(0);
		return fox;
	}

	private static Fox spawnTame(GameTestHelper helper, Player owner) {
		Fox fox = spawnAdult(helper);
		FoxOwnership.tame(fox, owner);
		return fox;
	}

	private static void assertBare(GameTestHelper helper, Fox fox) {
		helper.assertTrue(fox.getBodyArmorItem().isEmpty(), "fox should wear no armor");
	}

	private static ItemStack use(Fox fox, Player player, Item item) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		player.interactOn(fox, InteractionHand.MAIN_HAND, Vec3.ZERO);
		return player.getItemInHand(InteractionHand.MAIN_HAND);
	}

	private static DispenserBlockEntity dispense(GameTestHelper helper, BlockPos target, Item item) {
		BlockPos pos = target.west();
		helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
		DispenserBlockEntity dispenser = helper.getBlockEntity(pos, DispenserBlockEntity.class);
		dispenser.setItem(0, new ItemStack(item));
		helper.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
		return dispenser;
	}
}
