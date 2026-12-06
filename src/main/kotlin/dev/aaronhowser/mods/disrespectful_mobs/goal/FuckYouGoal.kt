package dev.aaronhowser.mods.disrespectful_mobs.goal

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.chance
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toRadians
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.particle.MiddleFingerParticleOptions
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.phys.Vec3
import java.util.*
import kotlin.math.cos

class FuckYouGoal(
	private val mob: Mob
) : Goal() {

	private var player: ServerPlayer? = null
	private var nextCheckTime = 0L
	private var holdTicks = 0
	private var ticksAfterFlash = 0L
	private var flashLifetime = 0

	init {
		flags = EnumSet.of(Flag.LOOK, Flag.MOVE)
	}

	override fun canUse(): Boolean {
		val level = mob.level()
		if (level !is ServerLevel) return false

		if (level.gameTime < nextCheckTime) return false
		nextCheckTime = level.gameTime + ServerConfig.CONFIG.checkIntervalTicks.get()

		if (mob.lookControl.isLookingAtTarget || !canGlance()) return false

		var closestDistanceSquared = DETECTION_RANGE_SQUARED

		var closestPlayer: ServerPlayer? = null

		for (candidate in level.players()) {
			val distanceSquared = mob.distanceToSqr(candidate)
			if (distanceSquared > closestDistanceSquared) continue

			if (!level.random.chance(ServerConfig.CONFIG.chance.get())) continue

			val directionToPlayer = mob.eyePosition
				.vectorTo(candidate.eyePosition)
				.normalize()

			if (!canSeeEachOther(candidate, directionToPlayer)) continue

			closestDistanceSquared = distanceSquared
			closestPlayer = candidate
		}

		player = closestPlayer
		return closestPlayer != null
	}

	override fun start() {
		holdTicks = 0
		ticksAfterFlash = 0L
		nextCheckTime = mob.level().gameTime + ServerConfig.CONFIG.cooldownTicks.get()
	}

	override fun canContinueToUse(): Boolean = player != null && canGlance()

	override fun requiresUpdateEveryTick(): Boolean = true

	override fun isInterruptable(): Boolean = false

	override fun tick() {
		if (!canGlance()) return

		val watchedPlayer = player ?: return
		if (!tickGlance(watchedPlayer)) {
			player = null
			return
		}

		mob.lookControl.setLookAt(watchedPlayer.x, watchedPlayer.eyeY, watchedPlayer.z)

		val maximumBodyLag = mob.maxHeadYRot / 2f
		mob.yBodyRot = Mth.rotateIfNecessary(mob.yBodyRot, mob.yHeadRot, maximumBodyLag)
	}

	private fun tickGlance(watchedPlayer: ServerPlayer): Boolean {
		val directionToPlayer = mob.eyePosition
			.vectorTo(watchedPlayer.eyePosition)
			.normalize()

		if (mob.distanceToSqr(watchedPlayer) > DETECTION_RANGE_SQUARED) return false
		if (!canSeeEachOther(watchedPlayer, directionToPlayer)) return false

		if (ticksAfterFlash == 0L) {
			val mobDirection = Vec3.directionFromRotation(mob.xRot, mob.yHeadRot)
			if (mobDirection.dot(directionToPlayer) < MOB_VIEW_THRESHOLD) return true

			if (tickHoldBeforeFlash()) return true

			flashLifetime = ServerConfig.CONFIG.particleLifetimeTicks.get()
			spawnParticle(watchedPlayer, flashLifetime)
		}

		return tickHoldAfterFlash()
	}

	private fun tickHoldBeforeFlash(): Boolean {
		if (holdTicks >= ServerConfig.CONFIG.holdGazeTicks.get()) return false

		holdTicks++
		return true
	}

	private fun tickHoldAfterFlash(): Boolean {
		val totalHoldTicks = flashLifetime.toLong() + ServerConfig.CONFIG.holdAfterParticleTicks.get()
		if (ticksAfterFlash >= totalHoldTicks) return false

		ticksAfterFlash++
		return true
	}

	override fun stop() {
		player = null
	}

	private fun canGlance(): Boolean =
		mob.navigation.isDone &&
				!mob.moveControl.hasWanted() &&
				!mob.brain.hasMemoryValue(MemoryModuleType.WALK_TARGET) &&
				!hasOtherTarget()

	private fun hasOtherTarget(): Boolean {
		return mob.target != null ||
				mob.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) ||
				mob.brain.hasMemoryValue(MemoryModuleType.LOOK_TARGET)
	}

	private fun canSeeEachOther(player: ServerPlayer, directionToPlayer: Vec3): Boolean {
		if (player.level() !== mob.level() || !player.isAlive || player.isSpectator) return false
		if (player.isInvisible || mob.isInvisibleTo(player)) return false

		val playerDirection = player.getViewVector(1f)
		return playerDirection.dot(directionToPlayer) <= -PLAYER_VIEW_THRESHOLD
				&& mob.sensing.hasLineOfSight(player)
	}

	private fun spawnParticle(watchedPlayer: ServerPlayer, lifetime: Int) {
		val level = mob.level() as? ServerLevel ?: return

		val config = ServerConfig.CONFIG
		val particleDirection = Vec3.directionFromRotation(
			config.particlePitchDegrees.get().toFloat(),
			config.particleYawDegrees.get().toFloat()
		)
			.xRot(-mob.xRot.toRadians().toFloat())
			.yRot(-mob.yHeadRot.toRadians().toFloat())

		val particlePos = mob.eyePosition
			.add(particleDirection.scale(config.particleDistance.get()))

		val size = config.particleSize.get().toFloat()
		val options = MiddleFingerParticleOptions(lifetime, size)

		level.sendParticles(
			watchedPlayer, options, true, false,
			particlePos.x, particlePos.y, particlePos.z,
			1,
			0.0, 0.0, 0.0,
			0.0
		)
	}

	companion object {
		private const val DETECTION_RANGE = 50.0
		private const val DETECTION_RANGE_SQUARED = DETECTION_RANGE * DETECTION_RANGE
		private val PLAYER_VIEW_THRESHOLD = cos(70.0.toRadians())
		private val MOB_VIEW_THRESHOLD = cos(1.0.toRadians())
	}

}