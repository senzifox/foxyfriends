package dev.senzifox.foxyfriends.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jspecify.annotations.Nullable;

public final class RenderStateKey<T> {
	private final String name;

	private RenderStateKey(String name) {
		this.name = name;
	}

	public static <T> RenderStateKey<T> create(String name) {
		return new RenderStateKey<>(name);
	}

	@SuppressWarnings("unchecked")
	public @Nullable T get(EntityRenderState state) {
		return (T) ((RenderStateValues) state).foxyfriends$values().get(this);
	}

	public void set(EntityRenderState state, @Nullable T value) {
		if (value == null) {
			((RenderStateValues) state).foxyfriends$values().remove(this);
		} else {
			((RenderStateValues) state).foxyfriends$values().put(this, value);
		}
	}

	@Override
	public String toString() {
		return name;
	}
}
