package dev.aaronhowser.mods.disrespectful_mobs.config

import net.neoforged.neoforge.common.ModConfigSpec

object ServerConfig {

	private val builder = ModConfigSpec.Builder()

	val checkIntervalTicks = builder
		.comment("Minimum ticks between checks for a player watching an idle mob.")
		.defineInRange("checkIntervalTicks", 5, 1, Int.MAX_VALUE)

	val cooldownTicks = builder
		.comment("Minimum ticks between the start of one glance and the start of the next for the same mob.")
		.defineInRange("cooldownTicks", 100, 0, Int.MAX_VALUE)

	val lookTowardTicks = builder
		.comment("Ticks to turn toward the player.")
		.defineInRange("lookTowardTicks", 20, 1, 1200)

	val holdGazeTicks = builder
		.comment("Ticks to look at the player before spawning the particle.")
		.defineInRange("holdGazeTicks", 20, 1, 1200)

	val holdAfterParticleTicks = builder
		.comment("Ticks to keep looking at the player after the particle disappears.")
		.defineInRange("holdAfterParticleTicks", 10, 0, 1200)

	val lookAwayTicks = builder
		.comment("Ticks allotted to turn back toward the mob's original direction.")
		.defineInRange("lookAwayTicks", 4, 1, 1200)

	val particleLifetimeTicks = builder
		.comment("Ticks before the middle-finger particle disappears.")
		.defineInRange("particleLifetimeTicks", 3, 1, Int.MAX_VALUE)

	val particleSize = builder
		.comment("Render size of the middle-finger particle.")
		.defineInRange("particleSize", 0.25, 0.01, 16.0)

	val particleHeightOffset = builder
		.comment("How far above the mob's bounding box to spawn the particle, in blocks.")
		.defineInRange("particleHeightOffset", 0.25, 0.0, 16.0)

	val detectionRange = builder
		.comment("Maximum distance in blocks between a mob and a watching player.")
		.defineInRange("detectionRange", 16.0, 1.0, 128.0)

	val playerViewAngleDegrees = builder
		.comment("Maximum angle in degrees between the player's look direction and the mob.")
		.defineInRange("playerViewAngleDegrees", 30.0, 1.0, 90.0)

	val CONFIG_SPEC: ModConfigSpec = builder.build()

}