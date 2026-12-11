package dev.senzifox.foxyfriends.client.inventory;

import dev.senzifox.foxyfriends.inventory.FoxInventory;
import dev.senzifox.foxyfriends.inventory.OpenFoxInventoryPayload;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

public final class FoxInventoryClient {
	private FoxInventoryClient() {
	}

	public static void init() {
		MenuScreens.register(FoxInventory.MENU.get(), FoxInventoryScreen::new);
		ClientTickEvents.START_CLIENT_TICK.register(FoxInventoryClient::tick);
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
			ClientPlayNetworking.send(new OpenFoxInventoryPayload(fox.getId()));
		}
	}

	private static @Nullable Fox targetedOwnFox(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null
			|| player.isSpectator()
			|| minecraft.gui.screen() != null
			|| minecraft.gui.overlay() != null
			|| minecraft.gameMode == null
			|| minecraft.gameMode.isServerControlledInventory()) {
			return null;
		}

		return minecraft.hitResult instanceof EntityHitResult hit
			&& hit.getEntity() instanceof Fox fox
			&& FoxOwnership.isOwnedBy(fox, player) ? fox : null;
	}
}
