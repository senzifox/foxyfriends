package dev.senzifox.foxyfriends.mode;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.platform.FoxAttachment;
import dev.senzifox.foxyfriends.platform.FoxAttachments;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.fox.Fox;

public final class FoxWaiting {
	public static final FoxAttachment<Long> LAST_OWNER_VISIT = FoxAttachments.saved(
		"last_owner_visit",
		Codec.LONG
	);

	private static final int CHECK_INTERVAL = 20;
	private static final double OWNER_RANGE = 16.0;
	private static final long LONG_ABSENCE = 24000L;

	private FoxWaiting() {
	}

	public static void init() {
	}

	public static void tick(Fox fox) {
		if (fox.tickCount % CHECK_INTERVAL != 0 || !(fox.level() instanceof ServerLevel level)) {
			return;
		}

		if (!(FoxOwnership.getOwner(fox) instanceof ServerPlayer owner) || !fox.closerThan(owner, OWNER_RANGE)) {
			return;
		}

		long now = level.getGameTime();
		Long lastVisit = LAST_OWNER_VISIT.get(fox);
		if (lastVisit != null && now - lastVisit >= LONG_ABSENCE && isWaiting(fox)) {
			FoxAdvancements.CAME_BACK_TO_FOX.trigger(owner);
		}
		LAST_OWNER_VISIT.set(fox, now);
	}

	private static boolean isWaiting(Fox fox) {
		return FoxModes.isInMode(fox, FoxMode.SIT) || FoxModes.isInMode(fox, FoxMode.WANDER);
	}
}
