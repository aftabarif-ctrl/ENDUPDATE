package dev.voidguillotine;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** End boss: a giant wither skeleton wielding the Guillotine, with three telegraphed attacks. */
public class VoidExecutionerEntity extends WitherSkeleton {
	private static final int WINDUP = 25;
	private static final DustParticleOptions WARNING = new DustParticleOptions(0xC040FF, 1.8F);

	private final ServerBossEvent bossBar;
	private Vec3 home;
	private Vec3 aim = Vec3.ZERO;
	private int attack;      // 0 = slam, 1 = cleave, 2 = blink
	private int windup;
	private int nextAttack = 60;

	public VoidExecutionerEntity(EntityType<? extends VoidExecutionerEntity> type, Level level) {
		super(type, level);
		this.bossBar = new ServerBossEvent(this.getUUID(), Component.translatable("entity.voidguillotine.void_executioner"),
				BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
		this.xpReward = 500;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder attributes() {
		return AbstractSkeleton.createAttributes()
				.add(Attributes.MAX_HEALTH, 400.0)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.ARMOR, 10.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.MOVEMENT_SPEED, 0.28)
				.add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.SCALE, 2.0);
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) return;

		if (home == null) home = position();
		if (getY() < home.y - 30) teleportTo(home.x, home.y + 1, home.z); // fell off the island

		if (!getMainHandItem().is(ModContent.GUILLOTINE)) {
			setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModContent.GUILLOTINE));
			setDropChance(EquipmentSlot.MAINHAND, 0.0F); // the loot table drops a clean copy
		}

		bossBar.setProgress(getHealth() / getMaxHealth());
		level.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 2.0, getZ(), 4, 0.6, 1.2, 0.6, 0.4);

		LivingEntity target = getTarget();
		if (windup > 0) {
			getNavigation().stop();
			telegraph(level);
			if (--windup == 0) strike(level, target);
		} else if (target != null && target.isAlive() && --nextAttack <= 0) {
			attack = random.nextInt(3);
			aim = target.position().subtract(position()).multiply(1, 0, 1).normalize();
			windup = WINDUP;
			nextAttack = getHealth() < getMaxHealth() / 2 ? 55 : 100;
			level.playSound(null, getX(), getY(), getZ(), ModContent.HUM, getSoundSource(), 2.0F, 1.6F);
		}
	}

	/** Purple markers show where the hit will land, so it can be dodged. */
	private void telegraph(ServerLevel level) {
		if (windup % 3 != 0) return;
		if (attack == 0) {
			for (int i = 0; i < 32; i++) {
				double a = i * Math.PI / 16;
				level.sendParticles(WARNING, getX() + Math.cos(a) * 7, getY() + 0.2, getZ() + Math.sin(a) * 7, 1, 0, 0, 0, 0);
			}
		} else if (attack == 1) {
			for (int d = 1; d <= 16; d++) {
				level.sendParticles(WARNING, getX() + aim.x * d, getY() + 0.2, getZ() + aim.z * d, 2, 0.5, 0, 0.5, 0);
			}
		} else {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2, getZ(), 30, 0.5, 1, 0.5, 0.1);
		}
	}

	private void strike(ServerLevel level, LivingEntity target) {
		if (attack == 2) {
			if (target == null || !target.isAlive()) return;
			Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
			// Only blink onto solid ground.
			if (!level.getBlockState(net.minecraft.core.BlockPos.containing(behind.x, behind.y - 1, behind.z)).isAir()) {
				teleportTo(behind.x, behind.y, behind.z);
			}
			level.playSound(null, getX(), getY(), getZ(), ModContent.THROW, getSoundSource(), 2.0F, 0.6F);
			return;
		}

		for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(17.0),
				p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
			Vec3 offset = player.position().subtract(position());
			boolean inside;
			if (attack == 0) {
				inside = offset.horizontalDistance() <= 7.0 && Math.abs(offset.y) < 3.0;
			} else {
				double along = offset.x * aim.x + offset.z * aim.z;
				double side = Math.abs(offset.x * aim.z - offset.z * aim.x);
				inside = along > 0 && along <= 16.0 && side <= 1.8 && Math.abs(offset.y) < 4.0;
			}
			if (inside && player.hurtServer(level, level.damageSources().mobAttack(this), attack == 0 ? 12.0F : 16.0F) && attack == 0) {
				player.setDeltaMovement(player.getDeltaMovement().add(0, 0.9, 0));
				player.syncVelocity = true;
			}
		}

		level.playSound(null, getX(), getY(), getZ(), ModContent.IMPACT, getSoundSource(), 2.5F, 0.6F);
		if (attack == 0) {
			level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 14, 3.5, 0.2, 3.5, 0);
		} else {
			for (int d = 2; d <= 16; d += 2) {
				level.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + aim.x * d, getY() + 1.0, getZ() + aim.z * d, 2, 0.6, 0.3, 0.6, 0);
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		bossBar.removeAllPlayers();
		super.remove(reason);
	}
}
