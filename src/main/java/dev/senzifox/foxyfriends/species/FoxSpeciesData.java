package dev.senzifox.foxyfriends.species;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.config.FoxConfig;
import dev.senzifox.foxyfriends.mixin.FoxAccessor;
import dev.senzifox.foxyfriends.platform.FoxAttachment;
import dev.senzifox.foxyfriends.platform.FoxAttachments;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.animal.fox.Fox;

public final class FoxSpeciesData {
	public static final FoxAttachment<FoxSpecies> SPECIES = FoxAttachments.synced(
		"species",
		FoxSpecies.CODEC,
		FoxSpecies.STREAM_CODEC
	);
	public static final FoxAttachment<Boolean> ALBINO = FoxAttachments.synced(
		"albino",
		Codec.BOOL,
		ByteBufCodecs.BOOL
	);

	private static final float ALBINO_BIRTH_CHANCE = 0.01F;

	private FoxSpeciesData() {
	}

	public static void init() {
	}

	public static FoxSpecies get(Fox fox) {
		FoxSpecies species = SPECIES.get(fox);
		return species != null ? species : FoxSpecies.of(fox.getVariant());
	}

	public static void set(Fox fox, FoxSpecies species) {
		if (species.isVanilla()) {
			SPECIES.remove(fox);
		} else {
			SPECIES.set(fox, species);
		}
		((FoxAccessor) fox).foxyfriends$setVariant(species.base());
	}

	public static boolean isAlbino(Fox fox) {
		return ALBINO.getOrDefault(fox, false);
	}

	public static void setAlbino(Fox fox, boolean albino) {
		if (albino) {
			ALBINO.set(fox, true);
		} else {
			ALBINO.remove(fox);
		}
	}

	public static void inherit(Fox baby, Fox parent, Fox partner) {
		Fox source = baby.getRandom().nextBoolean() ? parent : partner;
		set(baby, get(source));
		boolean bornAlbino = isAlbino(parent) && isAlbino(partner)
			|| FoxConfig.get().newSpecies() && baby.getRandom().nextFloat() < ALBINO_BIRTH_CHANCE;
		setAlbino(baby, bornAlbino);
	}
}
