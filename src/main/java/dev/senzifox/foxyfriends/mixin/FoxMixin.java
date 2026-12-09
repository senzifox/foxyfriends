package dev.senzifox.foxyfriends.mixin;

import dev.senzifox.foxyfriends.armor.FoxArmor;
import dev.senzifox.foxyfriends.care.FoxCare;
import dev.senzifox.foxyfriends.collar.FoxCollar;
import dev.senzifox.foxyfriends.defense.FoxOwnerHurtByTargetGoal;
import dev.senzifox.foxyfriends.defense.FoxOwnerHurtTargetGoal;
import dev.senzifox.foxyfriends.defense.FoxRetaliateGoal;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import dev.senzifox.foxyfriends.mode.FoxFollowOwnerGoal;
import dev.senzifox.foxyfriends.mode.FoxModes;
import dev.senzifox.foxyfriends.mode.FoxReturnHomeGoal;
import dev.senzifox.foxyfriends.mode.FoxSitGoal;
import dev.senzifox.foxyfriends.mode.FoxWaiting;
import dev.senzifox.foxyfriends.mouth.FoxMouth;
import dev.senzifox.foxyfriends.sleep.FoxBedNapGoal;
import dev.senzifox.foxyfriends.sleep.FoxSleepBesideOwnerGoal;
import dev.senzifox.foxyfriends.species.FoxSpeciesData;
import dev.senzifox.foxyfriends.species.FoxSpeciesSpawns;
import dev.senzifox.foxyfriends.taming.FoxBreeding;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import dev.senzifox.foxyfriends.wounded.FoxWounds;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Fox.class)
public abstract class FoxMixin extends Animal implements OwnableEntity {
	protected FoxMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	@Override
	public @Nullable EntityReference<LivingEntity> getOwnerReference() {
		return FoxOwnership.getOwnerReference((Fox) (Object) this);
	}

	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void foxyfriends$addModeGoals(CallbackInfo ci) {
		Fox fox = (Fox) (Object) this;
		goalSelector.addGoal(1, new FoxSitGoal(fox));
		goalSelector.addGoal(2, new FoxSleepBesideOwnerGoal(fox));
		goalSelector.addGoal(3, new FoxFollowOwnerGoal(fox));
		goalSelector.addGoal(6, new FoxBedNapGoal(fox));
		goalSelector.addGoal(8, new FoxReturnHomeGoal(fox));
		targetSelector.addGoal(1, new FoxOwnerHurtByTargetGoal(fox));
		targetSelector.addGoal(2, new FoxOwnerHurtTargetGoal(fox));
		targetSelector.addGoal(3, new FoxRetaliateGoal(fox));
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void foxyfriends$care(CallbackInfo ci) {
		FoxCare.tick((Fox) (Object) this);
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void foxyfriends$glowCollar(CallbackInfo ci) {
		FoxCollar.tickGlow((Fox) (Object) this);
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void foxyfriends$noticeOwnerReturn(CallbackInfo ci) {
		FoxWaiting.tick((Fox) (Object) this);
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void foxyfriends$whimperWhenWounded(CallbackInfo ci) {
		FoxWounds.tick((Fox) (Object) this);
	}

	@Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$lieStillWhenWounded(CallbackInfoReturnable<Boolean> cir) {
		if (FoxWounds.isWounded((Fox) (Object) this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "setSleeping", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$stayDownWhenWounded(boolean sleeping, CallbackInfo ci) {
		if (!sleeping && FoxWounds.isWounded((Fox) (Object) this)) {
			ci.cancel();
		}
	}

	@Inject(method = "canHoldItem", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$keepMouthItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Fox fox = (Fox) (Object) this;
		if (FoxArmor.isFoxArmor(stack) || FoxSaddlebags.isSaddlebags(stack) || FoxMouth.keepsOwnerItem(fox) || FoxWounds.isWounded(fox)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "canDispenserEquipIntoSlot", at = @At("HEAD"), cancellable = true)
	private void foxyfriends$dispenseArmorOntoTamedAdults(EquipmentSlot slot, CallbackInfoReturnable<Boolean> cir) {
		if (slot == EquipmentSlot.BODY) {
			cir.setReturnValue(FoxOwnership.isTame((Fox) (Object) this) && !isBaby());
		}
	}

	@ModifyArg(
		method = "registerGoals",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal;<init>(Lnet/minecraft/world/entity/Mob;Ljava/lang/Class;IZZLnet/minecraft/world/entity/ai/targeting/TargetingConditions$Selector;)V"
		),
		index = 5
	)
	private TargetingConditions.Selector foxyfriends$huntOnlyWhenAllowed(TargetingConditions.Selector selector) {
		Fox fox = (Fox) (Object) this;
		return (target, level) -> FoxModes.canHunt(fox) && selector.test(target, level);
	}

	@ModifyArg(
		method = "registerGoals",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/goal/AvoidEntityGoal;<init>(Lnet/minecraft/world/entity/PathfinderMob;Ljava/lang/Class;FDDLjava/util/function/Predicate;)V",
			ordinal = 0
		),
		index = 5
	)
	private Predicate<LivingEntity> foxyfriends$fleePlayersOnlyWhenWild(Predicate<LivingEntity> predicate) {
		Fox fox = (Fox) (Object) this;
		return entity -> !FoxOwnership.isTame(fox) && predicate.test(entity);
	}

	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	private void foxyfriends$pickSpeciesByBiome(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
		FoxSpeciesSpawns.pickByBiome((Fox) (Object) this, level.getBiome(blockPosition()));
	}

	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/fox/Fox;", at = @At("RETURN"))
	private void foxyfriends$inheritOwner(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Fox> cir) {
		if (cir.getReturnValue() instanceof Fox baby && partner instanceof Fox partnerFox) {
			FoxSpeciesData.inherit(baby, (Fox) (Object) this, partnerFox);
			FoxBreeding.onBorn(baby, (Fox) (Object) this, partnerFox);
		}
	}
}
