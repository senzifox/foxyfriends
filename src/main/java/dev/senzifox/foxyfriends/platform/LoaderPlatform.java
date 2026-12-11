package dev.senzifox.foxyfriends.platform;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.platform.fabric.FabricLoaderPlatform;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface LoaderPlatform {
	LoaderPlatform INSTANCE = new FabricLoaderPlatform();

	<T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory);

	void runAfterRegistration(Runnable action);

	<T> FoxAttachment<T> createAttachment(Identifier id, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec);
}
