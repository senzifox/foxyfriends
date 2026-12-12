package dev.senzifox.foxyfriends.network;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class FoxVersionCheck {
	public static final Identifier CHANNEL = FoxyFriends.id("version");
	public static final String VERSION = LoaderPlatform.INSTANCE.modVersion();

	private FoxVersionCheck() {
	}

	public static void init() {
		LoaderPlatform.INSTANCE.requireMatchingClientVersion(CHANNEL, VERSION, FoxVersionCheck::mismatchMessage);
	}

	private static Component mismatchMessage(@Nullable String clientVersion) {
		if (clientVersion == null) {
			return Component.translatableWithFallback("multiplayer.foxyfriends.missing", "This server requires FoxyFriends %s", VERSION);
		}

		return Component.translatableWithFallback("multiplayer.foxyfriends.version_mismatch", "This server requires FoxyFriends %s, you have %s", VERSION, clientVersion);
	}
}
