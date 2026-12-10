package dev.senzifox.foxyfriends.platform;

import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public interface FoxAttachment<T> {
	@Nullable T get(Entity entity);

	T getOrDefault(Entity entity, T fallback);

	boolean isAttachedTo(Entity entity);

	void set(Entity entity, T value);

	void remove(Entity entity);
}
