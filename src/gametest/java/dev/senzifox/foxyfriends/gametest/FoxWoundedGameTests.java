package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.config.FoxConfig;
import dev.senzifox.foxyfriends.config.FoxyFriendsConfig;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import dev.senzifox.foxyfriends.wounded.FoxWounds;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

public class FoxWoundedGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 1, 1);
	private static final float LETHAL_DAMAGE = 1000.0F;
	private static final float LIGHT_DAMAGE = 0.5F;
	private static final float WOUNDED_HEALTH = 1.0F;
	private static final float GOLDEN_APPLE_NUTRITION = 4.0F;

	@GameTest
	public void lethalHitWoundsTamedFox(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));

		hitHard(helper, fox);

		helper.assertTrue(fox.isAlive(), "tamed fox should survive a lethal hit");
		helper.assertTrue(FoxWounds.isWounded(fox), "tamed fox should be wounded");
		helper.assertValueEqual(fox.getHealth(), WOUNDED_HEALTH, "wounded fox health");

		fox.setInvulnerableTime(0);
		fox.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), LIGHT_DAMAGE);

		helper.assertValueEqual(fox.getHealth(), WOUNDED_HEALTH, "wounded fox should ignore further damage");
		helper.succeed();
	}

	@GameTest
	public void wildFoxStillDies(GameTestHelper helper) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setNoAi(true);

		hitHard(helper, fox);

		helper.assertFalse(fox.isAlive(), "wild fox should die");
		helper.succeed();
	}

	@GameTest
	public void killCommandKillsWoundedFox(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		hitHard(helper, fox);
		fox.setInvulnerableTime(0);

		fox.kill(helper.getLevel());

		helper.assertFalse(fox.isAlive(), "kill should still kill a wounded fox");
		helper.succeed();
	}

	@GameTest
	public void totemInMouthSavesBeforeWounding(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		fox.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TOTEM_OF_UNDYING));

		hitHard(helper, fox);

		helper.assertTrue(fox.isAlive(), "fox with a totem should survive");
		helper.assertFalse(FoxWounds.isWounded(fox), "totem should save the fox before it is wounded");
		helper.assertTrue(fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(), "totem should be used up");
		helper.succeed();
	}

	@GameTest
	public void goldenAppleRevivesWoundedFox(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		hitHard(helper, fox);

		ItemStack left = feed(fox, owner, Items.GOLDEN_APPLE);

		helper.assertFalse(FoxWounds.isWounded(fox), "golden apple should revive the fox");
		helper.assertFalse(fox.isSleeping(), "revived fox should get up");
		helper.assertValueEqual(fox.getHealth(), WOUNDED_HEALTH + GOLDEN_APPLE_NUTRITION, "revived fox health");
		helper.assertTrue(left.isEmpty(), "golden apple should be eaten");
		helper.succeed();
	}

	@GameTest
	public void healingFoodDoesNotReviveWoundedFox(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		hitHard(helper, fox);

		ItemStack left = feed(fox, owner, Items.SWEET_BERRIES);

		helper.assertTrue(FoxWounds.isWounded(fox), "berries should not revive the fox");
		helper.assertValueEqual(fox.getHealth(), WOUNDED_HEALTH, "wounded fox health after berries");
		helper.assertFalse(fox.isInLove(), "wounded fox should not fall in love");
		helper.assertFalse(left.isEmpty(), "berries should stay in hand");
		helper.succeed();
	}

	@GameTest
	public void woundedFoxStaysWoundedAfterReload(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		hitHard(helper, fox);

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		fox.saveWithoutId(output);
		Fox loaded = EntityTypes.FOX.create(helper.getLevel(), EntitySpawnReason.LOAD);
		loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));

		helper.assertTrue(FoxWounds.isWounded(loaded), "fox should stay wounded after reload");
		helper.succeed();
	}

	@GameTest
	public void tamedFoxDiesWhenWoundingIsOff(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		FoxyFriendsConfig previous = FoxConfig.get();
		FoxConfig.update(withWounding(previous, false), null);
		try {
			hitHard(helper, fox);
		} finally {
			FoxConfig.update(previous, null);
		}

		helper.assertFalse(fox.isAlive(), "tamed fox should die when wounding is off");
		helper.succeed();
	}

	private static FoxyFriendsConfig withWounding(FoxyFriendsConfig config, boolean isWoundedInsteadOfDeath) {
		return new FoxyFriendsConfig(
			config.wanderHunting(),
			config.wildTameChance(),
			config.tamedMaxHealth(),
			config.tamedAttackDamage(),
			isWoundedInsteadOfDeath,
			config.regenAmount(),
			config.regenIntervalTicks(),
			config.regenCalmTicks(),
			config.newSpecies()
		);
	}

	private static Fox spawnTamed(GameTestHelper helper, Player owner) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setAge(0);
		fox.setNoAi(true);
		FoxOwnership.tame(fox, owner);
		return fox;
	}

	private static void hitHard(GameTestHelper helper, Fox fox) {
		fox.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), LETHAL_DAMAGE);
	}

	private static ItemStack feed(Fox fox, Player player, Item item) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		player.interactOn(fox, InteractionHand.MAIN_HAND, Vec3.ZERO);
		return player.getItemInHand(InteractionHand.MAIN_HAND);
	}
}
