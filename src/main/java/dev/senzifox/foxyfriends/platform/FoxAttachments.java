package dev.senzifox.foxyfriends.platform;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.FoxyFriends;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class FoxAttachments {
	private FoxAttachments() {
	}

	public static <T> FoxAttachment<T> unsaved(String path) {
		return LoaderPlatform.INSTANCE.createAttachment(FoxyFriends.id(path), null, null);
	}

	public static <T> FoxAttachment<T> saved(String path, Codec<T> codec) {
		return LoaderPlatform.INSTANCE.createAttachment(FoxyFriends.id(path), codec, null);
	}

	public static <T> FoxAttachment<T> synced(String path, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		return LoaderPlatform.INSTANCE.createAttachment(FoxyFriends.id(path), codec, streamCodec);
	}
}
