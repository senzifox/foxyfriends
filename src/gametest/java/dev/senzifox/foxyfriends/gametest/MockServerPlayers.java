package dev.senzifox.foxyfriends.gametest;

//? if <26.2 {
/*import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

final class MockServerPlayers {
	private MockServerPlayers() {
	}

	static Player create(GameTestHelper helper, GameType gameType) {
		//? if >=26.2 {
		return helper.makeMockServerPlayer(gameType);
		//?} else {
		/*ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player"), ClientInformation.createDefault()) {
			@Override
			public GameType gameMode() {
				return gameType;
			}
		};
		gameType.updatePlayerAbilities(player.getAbilities());
		return player;
		*///?}
	}
}
