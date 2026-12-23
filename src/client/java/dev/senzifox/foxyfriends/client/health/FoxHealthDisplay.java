package dev.senzifox.foxyfriends.client.health;

import dev.senzifox.foxyfriends.client.config.FoxClientConfig;
import dev.senzifox.foxyfriends.client.mixin.HudAccessor;
import dev.senzifox.foxyfriends.client.platform.ClientLoaderPlatform;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import dev.senzifox.foxyfriends.wounded.FoxWounds;
import java.util.Comparator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.fox.Fox;
import org.jspecify.annotations.Nullable;

public final class FoxHealthDisplay {
	private static final double HURT_RANGE = 32.0;

	private static @Nullable Component lastHealthLine;

	private FoxHealthDisplay() {
	}

	public static void init() {
		ClientLoaderPlatform.INSTANCE.onClientTickEnd(FoxHealthDisplay::tick);
	}

	private static void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null || !FoxClientConfig.get().healthActionbar()) {
			return;
		}

		//? if >=26.2 {
		Hud hud = minecraft.gui.hud;
		//?} else {
		/*Gui hud = minecraft.gui;
		*///?}
		if (otherMessageShown((HudAccessor) hud)) {
			return;
		}

		Fox fox = foxToShow(minecraft, player);
		if (fox != null) {
			lastHealthLine = healthLine(fox);
			hud.setOverlayMessage(lastHealthLine, false);
		}
	}

	private static boolean otherMessageShown(HudAccessor hud) {
		return hud.foxyfriends$overlayMessageTime() > 0 && hud.foxyfriends$overlayMessage() != lastHealthLine;
	}

	private static @Nullable Fox foxToShow(Minecraft minecraft, LocalPlayer player) {
		if (minecraft.crosshairPickEntity instanceof Fox fox && FoxOwnership.isOwnedBy(fox, player)) {
			return fox;
		}

		return player.level().getEntitiesOfClass(Fox.class, player.getBoundingBox().inflate(HURT_RANGE),
				candidate -> candidate.hurtTime > 0 && FoxOwnership.isOwnedBy(candidate, player))
			.stream()
			.max(Comparator.comparingInt(candidate -> candidate.hurtTime))
			.orElse(null);
	}

	private static Component healthLine(Fox fox) {
		float health = FoxWounds.isWounded(fox) ? FoxWounds.WOUNDED_HEALTH : fox.getHealth();
		return fox.getDisplayName().copy()
			.append("  ")
			.append(Component.literal("❤ ").withStyle(ChatFormatting.RED))
			.append(Component.literal(Mth.ceil(health) + "/" + Mth.ceil(fox.getMaxHealth())));
	}
}
