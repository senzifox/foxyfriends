package dev.senzifox.foxyfriends.client.inventory;

import dev.senzifox.foxyfriends.client.platform.ClientLoaderPlatform;
import dev.senzifox.foxyfriends.inventory.FoxInventory;
import dev.senzifox.foxyfriends.inventory.OpenFoxInventoryPayload;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

public final class FoxInventoryClient {
	private FoxInventoryClient() {
	}

	public static void init() {
		ClientLoaderPlatform.INSTANCE.registerMenuScreen(FoxInventory.MENU, FoxInventoryScreen::new);
		ClientLoaderPlatform.INSTANCE.onClientTickStart(FoxInventoryClient::tick);
	}

	private static void tick(Minecraft minecraft) {
		Fox fox = targetedOwnFox(minecraft);
		if (fox == null) {
			return;
		}

		boolean pressed = false;
		while (minecraft.options.keyInventory.consumeClick()) {
			pressed = true;
		}

		if (pressed) {
			ClientLoaderPlatform.INSTANCE.sendToServer(new OpenFoxInventoryPayload(fox.getId()));
		}
	}

	private static @Nullable Fox targetedOwnFox(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null
			|| player.isSpectator()
			//? if >=26.2 {
			|| minecraft.gui.screen() != null
			|| minecraft.gui.overlay() != null
			//?} else {
			/*|| minecraft.screen != null
			|| minecraft.getOverlay() != null
			*///?}
			|| minecraft.gameMode == null
			|| minecraft.gameMode.isServerControlledInventory()) {
			return null;
		}

		return minecraft.hitResult instanceof EntityHitResult hit
			&& hit.getEntity() instanceof Fox fox
			&& FoxOwnership.isOwnedBy(fox, player) ? fox : null;
	}
}
