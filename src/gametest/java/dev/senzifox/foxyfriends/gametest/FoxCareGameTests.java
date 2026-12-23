package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.config.FoxConfig;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

public class FoxCareGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 1, 1);
	private static final float MISSING_HEALTH = 6.0F;

	@GameTest
	public void hurtFoxHealsOnBerriesInsteadOfBreeding(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);
		fox.setHealth(fox.getMaxHealth() - MISSING_HEALTH);
		float before = fox.getHealth();

		ItemStack left = feed(fox, owner, Items.SWEET_BERRIES);

		helper.assertTrue(fox.getHealth() > before, "hurt fox should heal");
		helper.assertFalse(fox.isInLove(), "hurt fox should not fall in love");
		helper.assertTrue(left.isEmpty(), "berries should be eaten");
		helper.succeed();
	}

	@GameTest
	public void healthyFoxBreedsOnBerries(GameTestHelper helper) {
		Player owner = MockServerPlayers.create(helper, GameType.SURVIVAL);
		Fox fox = spawnTamed(helper, owner);

		feed(fox, owner, Items.SWEET_BERRIES);

		helper.assertTrue(fox.isInLove(), "healthy fox should fall in love");
		helper.succeed();
	}

	@GameTest
	public void tamedFoxKeepsFullHealthAfterReload(GameTestHelper helper) {
		Fox fox = spawnTamed(helper, helper.makeMockPlayer(GameType.SURVIVAL));
		float tamedMaxHealth = (float) FoxConfig.get().tamedMaxHealth();

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		fox.saveWithoutId(output);
		Fox loaded = EntityTypes.FOX.create(helper.getLevel(), EntitySpawnReason.LOAD);
		loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));

		helper.assertValueEqual(loaded.getMaxHealth(), tamedMaxHealth, "max health after reload");
		helper.assertValueEqual(loaded.getHealth(), tamedMaxHealth, "health after reload");
		helper.succeed();
	}

	private static Fox spawnTamed(GameTestHelper helper, Player owner) {
		Fox fox = helper.spawn(EntityTypes.FOX, FOX_POS);
		fox.setAge(0);
		fox.setNoAi(true);
		FoxOwnership.tame(fox, owner);
		return fox;
	}

	private static ItemStack feed(Fox fox, Player player, Item item) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		player.interactOn(fox, InteractionHand.MAIN_HAND, Vec3.ZERO);
		return player.getItemInHand(InteractionHand.MAIN_HAND);
	}
}
