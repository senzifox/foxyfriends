package dev.senzifox.foxyfriends.species;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.config.FoxConfig;
import dev.senzifox.foxyfriends.mixin.FoxAccessor;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.animal.fox.Fox;

public final class FoxSpeciesData {
	public static final AttachmentType<FoxSpecies> SPECIES = AttachmentRegistry.create(
		FoxyFriends.id("species"),
		builder -> builder
			.persistent(FoxSpecies.CODEC)
			.syncWith(FoxSpecies.STREAM_CODEC, AttachmentSyncPredicate.all())
	);
	public static final AttachmentType<Boolean> ALBINO = AttachmentRegistry.create(
		FoxyFriends.id("albino"),
		builder -> builder
			.persistent(Codec.BOOL)
			.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
	);

	private static final float ALBINO_BIRTH_CHANCE = 0.01F;

	private FoxSpeciesData() {
	}

	public static void init() {
	}

	public static FoxSpecies get(Fox fox) {
		FoxSpecies species = fox.getAttached(SPECIES);
		return species != null ? species : FoxSpecies.of(fox.getVariant());
	}

	public static void set(Fox fox, FoxSpecies species) {
		if (species.isVanilla()) {
			fox.removeAttached(SPECIES);
		} else {
			fox.setAttached(SPECIES, species);
		}
		((FoxAccessor) fox).foxyfriends$setVariant(species.base());
	}

	public static boolean isAlbino(Fox fox) {
		return fox.getAttachedOrElse(ALBINO, false);
	}

	public static void setAlbino(Fox fox, boolean albino) {
		if (albino) {
			fox.setAttached(ALBINO, true);
		} else {
			fox.removeAttached(ALBINO);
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
