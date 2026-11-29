package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenFoxInventoryPayload(int entityId) implements CustomPacketPayload {
	public static final Type<OpenFoxInventoryPayload> TYPE = new Type<>(FoxyFriends.id("open_fox_inventory"));
	public static final StreamCodec<ByteBuf, OpenFoxInventoryPayload> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(OpenFoxInventoryPayload::new, OpenFoxInventoryPayload::entityId);

	@Override
	public Type<OpenFoxInventoryPayload> type() {
		return TYPE;
	}
}
