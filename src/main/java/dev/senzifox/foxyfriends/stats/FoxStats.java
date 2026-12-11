package dev.senzifox.foxyfriends.stats;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;

public final class FoxStats {
	public static final Identifier FOXES_PATTED = FoxyFriends.id("foxes_patted");
	public static final Identifier FOXES_TAMED = FoxyFriends.id("foxes_tamed");
	public static final Identifier TAMING_ATTEMPTS = FoxyFriends.id("taming_attempts");
	public static final Identifier KITS_BORN = FoxyFriends.id("kits_born");
	public static final Identifier KITS_RAISED = FoxyFriends.id("kits_raised");
	public static final Identifier FOX_KILLS = FoxyFriends.id("fox_kills");

	private FoxStats() {
	}

	public static void init() {
		register(FOXES_PATTED);
		register(FOXES_TAMED);
		register(TAMING_ATTEMPTS);
		register(KITS_BORN);
		register(KITS_RAISED);
		register(FOX_KILLS);
	}

	private static void register(Identifier stat) {
		LoaderPlatform.INSTANCE.register(BuiltInRegistries.CUSTOM_STAT, stat, () -> stat);
		LoaderPlatform.INSTANCE.runAfterRegistration(() -> Stats.CUSTOM.get(stat, StatFormatter.DEFAULT));
	}
}
