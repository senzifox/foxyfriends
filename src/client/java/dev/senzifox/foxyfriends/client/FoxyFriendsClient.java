package dev.senzifox.foxyfriends.client;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.client.armor.FoxArmorLayer;
import dev.senzifox.foxyfriends.client.collar.FoxCollarLayer;
import dev.senzifox.foxyfriends.client.config.FoxClientConfig;
import dev.senzifox.foxyfriends.client.health.FoxHealthDisplay;
import dev.senzifox.foxyfriends.client.inventory.FoxInventoryClient;
import dev.senzifox.foxyfriends.client.inventory.FoxSaddlebagsLayer;
import dev.senzifox.foxyfriends.client.pat.FoxPatAnimation;
import dev.senzifox.foxyfriends.client.platform.ClientLoaderPlatform;
import dev.senzifox.foxyfriends.network.FoxVersionCheck;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.network.chat.Component;

public class FoxyFriendsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FoxClientConfig.init();
		FoxHealthDisplay.init();
		FoxPatAnimation.init();
		FoxInventoryClient.init();
		ClientLoaderPlatform.INSTANCE.addBuiltinResourcePack(FoxyFriends.id("he_fox"), Component.translatable("pack.foxyfriends.he_fox"));
		ClientLoaderPlatform.INSTANCE.answerVersionCheck(FoxVersionCheck.CHANNEL, FoxVersionCheck.VERSION);
		ClientLoaderPlatform.INSTANCE.addFoxRenderLayer(FoxCollarLayer::new);
		ClientLoaderPlatform.INSTANCE.addFoxRenderLayer(FoxArmorLayer::new);
		ClientLoaderPlatform.INSTANCE.addFoxRenderLayer(FoxSaddlebagsLayer::new);
	}
}
