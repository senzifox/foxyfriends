package dev.senzifox.foxyfriends.mouth;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.platform.FoxAttachment;
import dev.senzifox.foxyfriends.platform.FoxAttachments;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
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
	private static final FoxAttachment<Boolean> HOLDS_OWNER_ITEM = FoxAttachments.saved(
		"holds_owner_item",
		Codec.BOOL
	);

	private FoxMouth() {
	}

	public static void init() {
	}

	public static void rememberOwnerItem(Fox fox) {
		if (!fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
			HOLDS_OWNER_ITEM.set(fox, true);
		}
	}

	public static void forgetOwnerItem(Fox fox) {
		HOLDS_OWNER_ITEM.remove(fox);
	}

	public static boolean keepsOwnerItem(Fox fox) {
		return HOLDS_OWNER_ITEM.isAttachedTo(fox) && !fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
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
