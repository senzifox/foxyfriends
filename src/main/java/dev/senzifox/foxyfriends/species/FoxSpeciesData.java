package dev.senzifox.foxyfriends.species;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.mixin.FoxAccessor;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.animal.fox.Fox;

public final class FoxSpeciesData {
	public static final AttachmentType<FoxSpecies> SPECIES = AttachmentRegistry.create(
		FoxyFriends.id("species"),
		builder -> builder
			.persistent(FoxSpecies.CODEC)
			.syncWith(FoxSpecies.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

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

	public static void inherit(Fox baby, Fox parent, Fox partner) {
		Fox source = baby.getRandom().nextBoolean() ? parent : partner;
		set(baby, get(source));
	}
}
