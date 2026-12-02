package dev.senzifox.foxyfriends.species;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.config.FoxConfig;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public final class FoxSpeciesSpawns {
	public static final TagKey<Biome> SPAWNS_CORSAC_FOXES = tag("spawns_corsac_foxes");
	public static final TagKey<Biome> SPAWNS_CHERRY_FOXES = tag("spawns_cherry_foxes");
	public static final TagKey<Biome> SPAWNS_BENGAL_FOXES = tag("spawns_bengal_foxes");
	public static final TagKey<Biome> SPAWNS_SILVER_FOXES = tag("spawns_silver_foxes");

	private static final int DESERT_WEIGHT = 1;
	private static final int SAVANNA_WEIGHT = 2;
	private static final int CHERRY_GROVE_WEIGHT = 2;
	private static final int SPARSE_JUNGLE_WEIGHT = 2;
	private static final int MIN_GROUP = 1;
	private static final int MAX_GROUP = 2;
	private static final float SILVER_CHANCE = 0.05F;
	private static final float ALBINO_CHANCE = 0.005F;

	private FoxSpeciesSpawns() {
	}

	public static void init() {
		BiomeModifications.create(FoxyFriends.id("corsac_foxes"))
			.add(ModificationPhase.ADDITIONS, whenEnabled(BiomeSelectors.includeByKey(Biomes.DESERT)), context -> addFoxes(context, DESERT_WEIGHT))
			.add(ModificationPhase.ADDITIONS, whenEnabled(BiomeSelectors.tag(BiomeTags.IS_SAVANNA)), context -> addFoxes(context, SAVANNA_WEIGHT));
		BiomeModifications.create(FoxyFriends.id("cherry_foxes"))
			.add(ModificationPhase.ADDITIONS, whenEnabled(BiomeSelectors.includeByKey(Biomes.CHERRY_GROVE)), context -> addFoxes(context, CHERRY_GROVE_WEIGHT));
		BiomeModifications.create(FoxyFriends.id("bengal_foxes"))
			.add(ModificationPhase.ADDITIONS, whenEnabled(BiomeSelectors.includeByKey(Biomes.SPARSE_JUNGLE)), context -> addFoxes(context, SPARSE_JUNGLE_WEIGHT));
	}

	public static void pickByBiome(Fox fox, Holder<Biome> biome) {
		if (!FoxConfig.get().newSpecies()) {
			return;
		}
		if (biome.is(SPAWNS_CORSAC_FOXES)) {
			FoxSpeciesData.set(fox, FoxSpecies.CORSAC);
		} else if (biome.is(SPAWNS_CHERRY_FOXES)) {
			FoxSpeciesData.set(fox, FoxSpecies.CHERRY);
		} else if (biome.is(SPAWNS_BENGAL_FOXES)) {
			FoxSpeciesData.set(fox, FoxSpecies.BENGAL);
		} else if (biome.is(SPAWNS_SILVER_FOXES) && fox.getRandom().nextFloat() < SILVER_CHANCE) {
			FoxSpeciesData.set(fox, FoxSpecies.SILVER);
		}
		if (fox.getRandom().nextFloat() < ALBINO_CHANCE) {
			FoxSpeciesData.setAlbino(fox, true);
		}
	}

	private static TagKey<Biome> tag(String name) {
		return TagKey.create(Registries.BIOME, FoxyFriends.id(name));
	}

	private static Predicate<BiomeSelectionContext> whenEnabled(Predicate<BiomeSelectionContext> selector) {
		return context -> FoxConfig.get().newSpecies() && selector.test(context);
	}

	private static void addFoxes(BiomeModificationContext context, int weight) {
		context.getMobSpawnSettings().addSpawn(EntityTypes.FOX, weight, MIN_GROUP, MAX_GROUP);
	}
}
