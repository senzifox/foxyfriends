package dev.senzifox.foxyfriends.platform.fabric;

import dev.senzifox.foxyfriends.platform.FoxAttachment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

record FabricFoxAttachment<T>(AttachmentType<T> type) implements FoxAttachment<T> {
	@Override
	public @Nullable T get(Entity entity) {
		return entity.getAttached(type);
	}

	@Override
	public T getOrDefault(Entity entity, T fallback) {
		return entity.getAttachedOrElse(type, fallback);
	}

	@Override
	public boolean isAttachedTo(Entity entity) {
		return entity.hasAttached(type);
	}

	@Override
	public void set(Entity entity, T value) {
		entity.setAttached(type, value);
	}

	@Override
	public void remove(Entity entity) {
		entity.removeAttached(type);
	}
}
