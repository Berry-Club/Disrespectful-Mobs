package dev.aaronhowser.mods.disrespectful_mobs.goal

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
import kotlin.math.atan2
import kotlin.math.cos

class FuckYouGoal(
	private val mob: Mob
) : Goal() {

	private var player: ServerPlayer? = null
	private var originalDirection = Vec3.ZERO
	private var nextCheckTime = 0L
	private var glanceTicks = 0
	private var holdTicks = 0
	private var ticksAfterFlash = 0L
	private var flashLifetime = 0
	private var returnTicks = 0

	init {
		flags = EnumSet.of(Flag.LOOK, Flag.MOVE)
	}

	override fun canUse(): Boolean {
		val level = mob.level() as? ServerLevel ?: return false
		if (level.gameTime < nextCheckTime) return false

		nextCheckTime = level.gameTime + ServerConfig.CONFIG.checkIntervalTicks.get()

		if (mob.lookControl.isLookingAtTarget || !canGlance()) return false

		val currentDirection = headDirection()
		var closestDistanceSquared = DETECTION_RANGE_SQUARED
		var closestPlayer: ServerPlayer? = null

		for (candidate in level.players()) {
			val distanceSquared = mob.distanceToSqr(candidate)
			if (distanceSquared > closestDistanceSquared) continue

			val directionToPlayer = directionTo(candidate)
			if (currentDirection.dot(directionToPlayer) >= FACING_THRESHOLD) continue
			if (!canSeeEachOther(candidate, directionToPlayer)) continue

			closestDistanceSquared = distanceSquared
			closestPlayer = candidate
		}

		player = closestPlayer
		return closestPlayer != null
	}

	override fun start() {
		originalDirection = headDirection()
		glanceTicks = 0
		holdTicks = 0
		ticksAfterFlash = 0L
		returnTicks = 0
		nextCheckTime = mob.level().gameTime + ServerConfig.CONFIG.cooldownTicks.get()
	}

	override fun canContinueToUse(): Boolean =
		returnTicks < ServerConfig.CONFIG.lookAwayTicks.get() && canGlance()

	override fun requiresUpdateEveryTick(): Boolean = true

	override fun isInterruptable(): Boolean = false

	override fun tick() {
		if (!canGlance()) return

		val watchedPlayer = player
		if (watchedPlayer != null && tickGlance(watchedPlayer)) return

		player = null

		val remainingReturnTicks = ServerConfig.CONFIG.lookAwayTicks.get() - returnTicks
		if (remainingReturnTicks <= 0) return

		turnHead(originalDirection, remainingReturnTicks)
		returnTicks++
	}

	private fun tickGlance(watchedPlayer: ServerPlayer): Boolean {
		val directionToPlayer = directionTo(watchedPlayer)
		if (mob.distanceToSqr(watchedPlayer) > DETECTION_RANGE_SQUARED) return false
		if (!canSeeEachOther(watchedPlayer, directionToPlayer)) return false

		if (ticksAfterFlash == 0L) {
			if (tickTurnTowardPlayer(directionToPlayer)) return true
			if (headDirection().dot(directionToPlayer) < FACING_THRESHOLD) return false
			if (tickHoldBeforeFlash(directionToPlayer)) return true

			flashLifetime = ServerConfig.CONFIG.particleLifetimeTicks.get()
			spawnParticle(watchedPlayer, flashLifetime)
		}

		return tickHoldAfterFlash(directionToPlayer)
	}

	private fun tickTurnTowardPlayer(directionToPlayer: Vec3): Boolean {
		val remainingTurnTicks = ServerConfig.CONFIG.lookTowardTicks.get() - glanceTicks
		if (remainingTurnTicks <= 0) return false

		turnHead(directionToPlayer, remainingTurnTicks)
		glanceTicks++
		return true
	}

	private fun tickHoldBeforeFlash(directionToPlayer: Vec3): Boolean {
		if (holdTicks >= ServerConfig.CONFIG.holdGazeTicks.get()) return false

		turnHead(directionToPlayer, 1)
		holdTicks++
		return true
	}

	private fun tickHoldAfterFlash(directionToPlayer: Vec3): Boolean {
		val totalHoldTicks = flashLifetime.toLong() + ServerConfig.CONFIG.holdAfterParticleTicks.get()
		if (ticksAfterFlash >= totalHoldTicks) return false

		turnHead(directionToPlayer, 1)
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

	private fun headDirection(): Vec3 = Vec3.directionFromRotation(mob.xRot, mob.yHeadRot)

	private fun directionTo(player: ServerPlayer): Vec3 =
		player.eyePosition
			.subtract(mob.eyePosition)
			.normalize()

	private fun turnHead(direction: Vec3, remainingTicks: Int) {
		val targetYaw = Math.toDegrees(atan2(-direction.x, direction.z)).toFloat()
		val targetPitch = Math.toDegrees(atan2(-direction.y, direction.horizontalDistance())).toFloat()

		val nextYaw = mob.yHeadRot + Mth.degreesDifference(mob.yHeadRot, targetYaw) / remainingTicks
		val nextPitch = mob.xRot + (targetPitch - mob.xRot) / remainingTicks

		val lookDirection = Vec3.directionFromRotation(nextPitch, nextYaw)
		val lookPosition = mob.eyePosition.add(lookDirection)

		mob.lookControl.setLookAt(
			lookPosition.x,
			lookPosition.y,
			lookPosition.z,
			180f, 180f
		)
	}

	private fun canSeeEachOther(player: ServerPlayer, directionToPlayer: Vec3): Boolean {
		if (player.level() !== mob.level() || !player.isAlive || player.isSpectator) return false
		if (player.isInvisible || mob.isInvisibleTo(player)) return false

		val playerDirection = player.getViewVector(1f)
		return playerDirection.dot(directionToPlayer) <= -PLAYER_VIEW_THRESHOLD && mob.sensing.hasLineOfSight(player)
	}

	private fun spawnParticle(watchedPlayer: ServerPlayer, lifetime: Int) {
		val level = mob.level() as? ServerLevel ?: return
		val size = ServerConfig.CONFIG.particleSize.get().toFloat()
		val height = mob.boundingBox.maxY + ServerConfig.CONFIG.particleHeightOffset.get()

		val options = MiddleFingerParticleOptions(lifetime, size)

		level.sendParticles(
			options,
			mob.x, height, mob.z,
			1, 0.0, 0.0, 0.0, 0.0
		)

		// The normal particle broadcast only reaches players within 32 blocks.
		if (!watchedPlayer.blockPosition().closerToCenterThan(Vec3(mob.x, height, mob.z), 32.0)) {
			level.sendParticles(
				watchedPlayer, options, true,
				mob.x, height, mob.z,
				1, 0.0, 0.0, 0.0, 0.0
			)
		}
	}

	companion object {
		private const val DETECTION_RANGE = 50.0
		private const val DETECTION_RANGE_SQUARED = DETECTION_RANGE * DETECTION_RANGE
		private val PLAYER_VIEW_THRESHOLD = cos(70.0.toRadians())
		private const val FACING_THRESHOLD = 0.966
	}

}