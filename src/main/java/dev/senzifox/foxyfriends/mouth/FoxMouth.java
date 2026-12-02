package dev.senzifox.foxyfriends.mouth;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class FoxMouth {
	private static final AttachmentType<Boolean> HOLDS_OWNER_ITEM = AttachmentRegistry.create(
		FoxyFriends.id("holds_owner_item"),
		builder -> builder.persistent(Codec.BOOL)
	);

	private FoxMouth() {
	}

	public static void init() {
	}

	public static void rememberOwnerItem(Fox fox) {
		if (!fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
			fox.setAttached(HOLDS_OWNER_ITEM, true);
		}
	}

	public static void forgetOwnerItem(Fox fox) {
		fox.removeAttached(HOLDS_OWNER_ITEM);
	}

	public static boolean keepsOwnerItem(Fox fox) {
		return fox.hasAttached(HOLDS_OWNER_ITEM) && !fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
	}

	public static @Nullable InteractionResult interact(Fox fox, Player player, InteractionHand hand) {
		ItemStack held = fox.getItemBySlot(EquipmentSlot.MAINHAND);
		if (hand != InteractionHand.MAIN_HAND
			|| !player.isSecondaryUseActive()
			|| !player.getItemInHand(hand).isEmpty()
			|| held.isEmpty()
			|| !FoxOwnership.isOwnedBy(fox, player)) {
			return null;
		}

		if (!fox.level().isClientSide()) {
			player.setItemInHand(hand, held);
			fox.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			fox.playSound(SoundEvents.ITEM_PICKUP);
			if (player instanceof ServerPlayer serverPlayer) {
				FoxAdvancements.MOUTH_ITEM_TAKEN.trigger(serverPlayer, held);
			}
		}

		return InteractionResult.SUCCESS;
	}
}
