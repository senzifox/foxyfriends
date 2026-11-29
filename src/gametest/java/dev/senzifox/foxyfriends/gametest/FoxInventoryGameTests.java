package dev.senzifox.foxyfriends.gametest;

import dev.senzifox.foxyfriends.inventory.FoxInventory;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

public class FoxInventoryGameTests {
	private static final BlockPos FOX_POS = new BlockPos(1, 1, 1);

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
}
