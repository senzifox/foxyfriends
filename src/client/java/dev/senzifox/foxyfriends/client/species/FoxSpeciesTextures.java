package dev.senzifox.foxyfriends.client.species;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.client.render.RenderStateKey;
import dev.senzifox.foxyfriends.species.FoxSpecies;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class FoxSpeciesTextures {
	public static final RenderStateKey<FoxSpecies> SPECIES = RenderStateKey.create("foxyfriends:species");
	public static final RenderStateKey<Boolean> ALBINO = RenderStateKey.create("foxyfriends:albino");
	private static final Map<FoxSpecies, Textures> TEXTURES = new EnumMap<>(FoxSpecies.class);
	private static final Textures ALBINO_TEXTURES = Textures.in("albino");

	static {
		for (FoxSpecies species : FoxSpecies.values()) {
			if (!species.isVanilla()) {
				TEXTURES.put(species, Textures.in(species.getSerializedName()));
			}
		}
	}

	private FoxSpeciesTextures() {
	}

	public static @Nullable Identifier get(FoxRenderState state) {
		if (Boolean.TRUE.equals(ALBINO.get(state))) {
			return ALBINO_TEXTURES.pick(state.isBaby, state.isSleeping);
		}
		FoxSpecies species = SPECIES.get(state);
		Textures textures = species == null ? null : TEXTURES.get(species);
		return textures == null ? null : textures.pick(state.isBaby, state.isSleeping);
	}

	private record Textures(Identifier adult, Identifier adultSleeping, Identifier baby, Identifier babySleeping) {
		static Textures in(String name) {
			String folder = "textures/entity/fox/" + name + "/";
			return new Textures(
				FoxyFriends.id(folder + "fox.png"),
				FoxyFriends.id(folder + "fox_sleep.png"),
				FoxyFriends.id(folder + "fox_baby.png"),
				FoxyFriends.id(folder + "fox_sleep_baby.png")
			);
		}

		Identifier pick(boolean isBaby, boolean isSleeping) {
			if (isBaby) {
				return isSleeping ? babySleeping : baby;
			}
			return isSleeping ? adultSleeping : adult;
		}
	}
}
