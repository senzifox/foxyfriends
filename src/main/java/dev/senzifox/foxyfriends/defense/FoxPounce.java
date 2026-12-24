package dev.senzifox.foxyfriends.defense;

import dev.senzifox.foxyfriends.mixin.FoxAccessor;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.phys.Vec3;

public final class FoxPounce {
	private static final double TICKS_UNTIL_SMASH = 19.0;
	private static final double BLOCKS_PER_LEAP_SPEED = 5.96;
	private static final double MAX_LEAP_SPEED = 1.0;

	private FoxPounce() {
	}

	public static boolean canPounceOnEnemy(Fox fox) {
		return holdsMace(fox) && ((FoxAccessor) fox).foxyfriends$isDefending();
	}

	public static void leapAhead(Fox fox, LivingEntity target) {
		Vec3 stride = new Vec3(target.getX() - target.xo, 0.0, target.getZ() - target.zo);
		Vec3 distance = target.position().add(stride.scale(TICKS_UNTIL_SMASH)).subtract(fox.position()).horizontal();
		Vec3 leap = distance.scale(1.0 / BLOCKS_PER_LEAP_SPEED);
		if (leap.length() > MAX_LEAP_SPEED) {
			leap = leap.normalize().scale(MAX_LEAP_SPEED);
		}

		fox.setDeltaMovement(leap.x, fox.getDeltaMovement().y, leap.z);
	}

	public static void finishSmash(Fox fox) {
		if (holdsMace(fox) && MaceItem.canSmashAttack(fox)) {
			fox.resetFallDistance();
		}
	}

	public static boolean isSparedFromKnockback(Entity attacker, LivingEntity nearby) {
		return attacker instanceof Fox fox
			&& FoxOwnership.isTame(fox)
			&& (FoxOwnership.isOwnedBy(fox, nearby) || FoxTargets.isPet(nearby));
	}

	private static boolean holdsMace(Fox fox) {
		return FoxOwnership.isTame(fox) && fox.getMainHandItem().getItem() instanceof MaceItem;
	}
}
