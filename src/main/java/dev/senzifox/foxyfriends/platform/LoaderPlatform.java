package dev.senzifox.foxyfriends.platform;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.platform.fabric.FabricLoaderPlatform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface LoaderPlatform {
	LoaderPlatform INSTANCE = new FabricLoaderPlatform();

	<T> FoxAttachment<T> createAttachment(Identifier id, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec);
}
