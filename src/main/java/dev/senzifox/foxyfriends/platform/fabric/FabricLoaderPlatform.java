package dev.senzifox.foxyfriends.platform.fabric;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.platform.FoxAttachment;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class FabricLoaderPlatform implements LoaderPlatform {
	@Override
	public <T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory) {
		V value = Registry.register(registry, id, factory.get());
		return () -> value;
	}

	@Override
	public void runAfterRegistration(Runnable action) {
		action.run();
	}

	@Override
	public <T> FoxAttachment<T> createAttachment(Identifier id, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		AttachmentType<T> type = AttachmentRegistry.create(id, builder -> {
			if (codec != null) {
				builder.persistent(codec);
			}
			if (streamCodec != null) {
				builder.syncWith(streamCodec, AttachmentSyncPredicate.all());
			}
		});
		return new FabricFoxAttachment<>(type);
	}
}
