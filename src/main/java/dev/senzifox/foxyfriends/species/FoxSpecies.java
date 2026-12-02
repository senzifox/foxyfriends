package dev.senzifox.foxyfriends.species;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.animal.fox.Fox;

public enum FoxSpecies implements StringRepresentable {
	RED("red", Fox.Variant.RED, true),
	SNOW("snow", Fox.Variant.SNOW, true),
	CORSAC("corsac", Fox.Variant.RED, false),
	CHERRY("cherry", Fox.Variant.RED, false),
	BENGAL("bengal", Fox.Variant.RED, false),
	SILVER("silver", Fox.Variant.RED, false);

	public static final Codec<FoxSpecies> CODEC = StringRepresentable.fromEnum(FoxSpecies::values);
	public static final StreamCodec<ByteBuf, FoxSpecies> STREAM_CODEC = ByteBufCodecs.idMapper(index -> values()[index], FoxSpecies::ordinal);

	private final String name;
	private final Fox.Variant base;
	private final boolean vanilla;

	FoxSpecies(String name, Fox.Variant base, boolean vanilla) {
		this.name = name;
		this.base = base;
		this.vanilla = vanilla;
	}

	public static FoxSpecies of(Fox.Variant variant) {
		return variant == Fox.Variant.SNOW ? SNOW : RED;
	}

	public Fox.Variant base() {
		return base;
	}

	public boolean isVanilla() {
		return vanilla;
	}

	@Override
	public String getSerializedName() {
		return name;
	}
}
