package dev.senzifox.foxyfriends.mixin;

import com.mojang.datafixers.util.Pair;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundSetEquipmentPacket.class)
public abstract class ClientboundSetEquipmentPacketMixin {
	@Shadow
	@Final
	@Mutable
	private List<Pair<EquipmentSlot, ItemStack>> slots;

	@Inject(method = "<init>(ILjava/util/List;)V", at = @At("TAIL"))
	private void foxyfriends$hideSaddlebagsContents(int entity, List<Pair<EquipmentSlot, ItemStack>> equipment, CallbackInfo ci) {
		if (slots.stream().anyMatch(pair -> FoxSaddlebags.isSaddlebags(pair.getSecond()))) {
			slots = slots.stream()
				.map(pair -> Pair.of(pair.getFirst(), FoxSaddlebags.withoutContents(pair.getSecond())))
				.toList();
		}
	}
}
