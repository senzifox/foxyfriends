package dev.senzifox.foxyfriends.wounded;

import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.advancement.FoxAdvancements;
import dev.senzifox.foxyfriends.config.FoxConfig;
import dev.senzifox.foxyfriends.mixin.FoxAccessor;
import dev.senzifox.foxyfriends.mode.FoxModes;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

public final class FoxWounds {
	public static final TagKey<Item> REVIVE_FOOD = TagKey.create(Registries.ITEM, FoxyFriends.id("fox_revive_food"));
	public static final AttachmentType<Boolean> WOUNDED = AttachmentRegistry.create(
		FoxyFriends.id("wounded"),
		builder -> builder
			.persistent(Codec.BOOL)
			.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
	);
	private static final float WOUNDED_HEALTH = 1.0F;
	private static final int WHIMPER_INTERVAL_TICKS = 60;
	private static final int RECOVERY_TICKS = 1200;

	private FoxWounds() {
	}

	public static void init() {
	}

	public static boolean isWounded(Fox fox) {
		return fox.hasAttached(WOUNDED);
	}

	public static boolean isProtectedFrom(Fox fox, DamageSource source) {
		return isWounded(fox) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
	}

	public static boolean tryWound(Fox fox, DamageSource source) {
		if (!FoxConfig.get().woundedInsteadOfDeath() || !FoxOwnership.isTame(fox) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}

		wound(fox);
		return true;
	}

	private static void wound(Fox fox) {
		fox.setAttached(WOUNDED, true);
		fox.setHealth(WOUNDED_HEALTH);
		fox.setTarget(null);
		fox.setLastHurtByMob(null);
		FoxModes.stopMoving(fox);
		FoxAccessor states = (FoxAccessor) fox;
		states.foxyfriends$clearStates();
		states.foxyfriends$setSleeping(true);
		if (fox.level() instanceof ServerLevel level) {
			announceWound(fox, level);
		}
	}

	public static void tick(Fox fox) {
		if (!isWounded(fox) || !(fox.level() instanceof ServerLevel level)) {
			return;
		}

		if (!fox.isSleeping()) {
			((FoxAccessor) fox).foxyfriends$setSleeping(true);
		}

		if (fox.tickCount % WHIMPER_INTERVAL_TICKS == 0) {
			level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, fox.getX(), fox.getY(0.6), fox.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
			fox.playSound(SoundEvents.FOX_HURT, 0.3F, 0.8F);
		}
	}

	public static @Nullable InteractionResult interact(Fox fox, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!isWounded(fox) || !stack.is(REVIVE_FOOD)) {
			return null;
		}

		if (!fox.level().isClientSide()) {
			revive(fox, stack.copyWithCount(1));
			stack.consume(1, player);
			if (player instanceof ServerPlayer serverPlayer && FoxOwnership.isOwnedBy(fox, serverPlayer)) {
				FoxAdvancements.REVIVED_FOX.trigger(serverPlayer);
			}
		}

		return InteractionResult.SUCCESS;
	}

	private static void revive(Fox fox, ItemStack eaten) {
		fox.removeAttached(WOUNDED);
		((FoxAccessor) fox).foxyfriends$setSleeping(false);
		FoodProperties food = eaten.get(DataComponents.FOOD);
		fox.setHealth(Math.min(fox.getMaxHealth(), WOUNDED_HEALTH + (food != null ? food.nutrition() : 0)));
		Consumable consumable = eaten.get(DataComponents.CONSUMABLE);
		if (consumable != null) {
			consumable.onConsumeEffects().forEach(effect -> effect.apply(fox.level(), eaten, fox));
		}

		fox.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, RECOVERY_TICKS));
		fox.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, RECOVERY_TICKS));
		fox.playSound(SoundEvents.FOX_EAT);
	}

	private static void announceWound(Fox fox, ServerLevel level) {
		EntityReference<LivingEntity> reference = FoxOwnership.getOwnerReference(fox);
		if (reference == null || !level.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)) {
			return;
		}

		ServerPlayer owner = level.getServer().getPlayerList().getPlayer(reference.getUUID());
		if (owner != null) {
			BlockPos pos = fox.blockPosition();
			Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", pos.getX(), pos.getY(), pos.getZ()));
			owner.sendSystemMessage(Component.translatable("message.foxyfriends.fox_wounded", fox.getDisplayName(), coordinates));
		}
	}
}
