package dev.senzifox.foxyfriends.client.mixin;

import dev.senzifox.foxyfriends.client.render.RenderStateKey;
import dev.senzifox.foxyfriends.client.render.RenderStateValues;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements RenderStateValues {
	@Unique
	private final Map<RenderStateKey<?>, Object> foxyfriends$values = new IdentityHashMap<>();

	@Override
	public Map<RenderStateKey<?>, Object> foxyfriends$values() {
		return foxyfriends$values;
	}
}
