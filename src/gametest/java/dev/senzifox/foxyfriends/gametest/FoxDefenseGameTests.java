package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.defense.FoxTargets;
import dev.senzifox.foxyfriends.mode.FoxMode;
import dev.senzifox.foxyfriends.mode.FoxModes;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.GameType;

public class FoxDefenseGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 0, 1);
	private static final BlockPos OWNER_POS = new BlockPos(3, 0, 1);
	private static final BlockPos ATTACKER_POS = new BlockPos(1, 0, 3);
	private static final BlockPos PET_POS = new BlockPos(3, 0, 3);
	private static final BlockPos BYSTANDER_POS = new BlockPos(1, 0, 5);
	private static final double SMASH_FALL_DISTANCE = 2.5;
	private static final int SETTLE_TICKS = 5;
	private static final int IGNORE_TICKS = 20;

	@GameTest
	public void targetFilterSkipsProtectedEntities(GameTestHelper helper) {
		Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
		Fox tamedFox = create(helper, EntityTypes.FOX);
		FoxOwnership.tame(tamedFox, owner);

		helper.assertTrue(FoxTargets.wantsToAttack(create(helper, EntityTypes.ZOMBIE), owner), "zombie should be a valid target");
		helper.assertFalse(FoxTargets.wantsToAttack(create(helper, EntityTypes.CREEPER), owner), "creeper should be skipped");
		helper.assertFalse(FoxTargets.wantsToAttack(create(helper, EntityTypes.IRON_GOLEM), owner), "iron golem should be skipped");
		helper.assertFalse(FoxTargets.wantsToAttack(create(helper, EntityTypes.WARDEN), owner), "warden should be skipped");
		helper.assertFalse(FoxTargets.wantsToAttack(tamedFox, owner), "tamed fox should be skipped");
		helper.succeed();
	}

	@GameTest(maxTicks = SETTLE_TICKS + IGNORE_TICKS + 20)
	public void foxForgivesItsOwner(GameTestHelper helper) {
		Villager owner = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, OWNER_POS);
		Fox fox = spawnGuard(helper, owner);

		helper.startSequence()
			.thenIdle(SETTLE_TICKS)
			.thenExecute(() -> fox.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(owner), 1.0F))
			.thenIdle(IGNORE_TICKS)
			.thenExecute(() -> helper.assertTrue(fox.getTarget() == null, "fox should not attack its owner"))
			.thenSucceed();
	}

	@GameTest(maxTicks = SETTLE_TICKS + IGNORE_TICKS + 20)
	public void foxIgnoresOwnerHurtingThemselves(GameTestHelper helper) {
		Villager owner = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, OWNER_POS);
		Fox fox = spawnGuard(helper, owner);

		helper.startSequence()
			.thenIdle(SETTLE_TICKS)
			.thenExecute(() -> {
				owner.hurtServer(helper.getLevel(), helper.getLevel().damageSources().explosion(null, owner), 1.0F);
				owner.setLastHurtMob(owner);
			})
			.thenIdle(IGNORE_TICKS)
			.thenExecute(() -> helper.assertTrue(fox.getTarget() == null, "fox should not attack an owner who hurt themselves"))
			.thenSucceed();
	}

	@GameTest(maxTicks = SETTLE_TICKS * 3 + IGNORE_TICKS + 20)
	public void modeChangeEndsRetaliation(GameTestHelper helper) {
		Villager owner = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, OWNER_POS);
		Fox fox = spawnGuard(helper, owner);
		FoxModes.setMode(fox, FoxMode.WANDER);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, ATTACKER_POS);

		helper.startSequence()
			.thenIdle(SETTLE_TICKS)
			.thenExecute(() -> fox.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(zombie), 1.0F))
			.thenIdle(SETTLE_TICKS)
			.thenExecute(() -> helper.assertTrue(fox.getTarget() == zombie, "fox should strike back before the mode change"))
			.thenExecute(() -> FoxModes.setMode(fox, FoxMode.FOLLOW))
			.thenIdle(IGNORE_TICKS)
			.thenExecute(() -> helper.assertTrue(fox.getTarget() == null, "mode change should end retaliation"))
			.thenSucceed();
	}

	@GameTest
	public void maceSmashSparesOwnerAndPets(GameTestHelper helper) {
		Villager owner = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, OWNER_POS);
		Fox fox = spawnGuard(helper, owner);
		Fox pet = helper.spawnWithNoFreeWill(EntityTypes.FOX, PET_POS);
		FoxOwnership.OWNER.set(pet, EntityReference.of(owner));
		Villager bystander = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, BYSTANDER_POS);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, ATTACKER_POS);

		smash(helper, fox, zombie);

		helper.assertTrue(bystander.getDeltaMovement().y > 0.5, "bystander should be knocked back");
		helper.assertTrue(owner.getDeltaMovement().y < 0.5, "owner should not be knocked back");
		helper.assertTrue(pet.getDeltaMovement().y < 0.5, "pet should not be knocked back");
		helper.succeed();
	}

	@GameTest
	public void tamedFoxSmashesOncePerFall(GameTestHelper helper) {
		Villager owner = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, OWNER_POS);
		Fox fox = spawnGuard(helper, owner);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, ATTACKER_POS);

		smash(helper, fox, zombie);

		helper.assertFalse(MaceItem.canSmashAttack(fox), "second hit of the same fall should be a plain bite");
		helper.succeed();
	}

	private static void smash(GameTestHelper helper, Fox fox, LivingEntity target) {
		fox.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.MACE));
		fox.fallDistance = SMASH_FALL_DISTANCE;
		helper.assertTrue(fox.doHurtTarget(helper.getLevel(), target), "smash should hurt the target");
	}

	private static Fox spawnGuard(GameTestHelper helper, LivingEntity owner) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setAge(0);
		FoxOwnership.OWNER.set(fox, EntityReference.of(owner));
		return fox;
	}

	private static <T extends LivingEntity> T create(GameTestHelper helper, EntityType<T> type) {
		return type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
	}
}
