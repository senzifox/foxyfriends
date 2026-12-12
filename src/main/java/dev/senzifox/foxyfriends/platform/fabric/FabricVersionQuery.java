package dev.senzifox.foxyfriends.platform.fabric;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

public final class FabricVersionQuery {
	private FabricVersionQuery() {
	}

	public static FriendlyByteBuf write(String version) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		buf.writeUtf(version);
		return buf;
	}
}
