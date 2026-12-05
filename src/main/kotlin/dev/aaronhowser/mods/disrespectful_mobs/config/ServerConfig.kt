package dev.aaronhowser.mods.disrespectful_mobs.config

import dev.aaronhowser.mods.aaron.misc.AaronDsls.section
import net.neoforged.neoforge.common.ModConfigSpec
import org.apache.commons.lang3.tuple.Pair

class ServerConfig(
	private val builder: ModConfigSpec.Builder
) {

	lateinit var checkIntervalTicks: ModConfigSpec.IntValue
	lateinit var chance: ModConfigSpec.DoubleValue
	lateinit var cooldownTicks: ModConfigSpec.IntValue
	lateinit var holdGazeTicks: ModConfigSpec.IntValue
	lateinit var holdAfterParticleTicks: ModConfigSpec.IntValue

	lateinit var particleLifetimeTicks: ModConfigSpec.IntValue
	lateinit var particleSize: ModConfigSpec.DoubleValue

	lateinit var particlePitchDegrees: ModConfigSpec.DoubleValue
	lateinit var particleYawDegrees: ModConfigSpec.DoubleValue
	lateinit var particleDistance: ModConfigSpec.DoubleValue

	init {
		builder.section("glance") { glanceConfigs() }
		builder.section("particle") { particleConfigs() }
		builder.section("position") { particlePositionConfigs() }
	}

	private fun glanceConfigs() {
		checkIntervalTicks = builder
			.comment("Minimum ticks between checks for a player watching an idle mob.")
			.defineInRange("checkIntervalTicks", 5, 1, Int.MAX_VALUE)

		chance = builder
			.comment("What chance it has to actually do it, on successful check.")
			.defineInRange("chance", 0.01, 0.0, 1.0)

		cooldownTicks = builder
			.comment("Minimum ticks between the start of one glance and the start of the next for the same mob.")
			.defineInRange("cooldownTicks", 100, 0, Int.MAX_VALUE)

		holdGazeTicks = builder
			.comment("Ticks to look at the player before spawning the particle.")
			.defineInRange("holdGazeTicks", 20, 1, 1200)

		holdAfterParticleTicks = builder
			.comment("Ticks to keep looking at the player after the particle disappears.")
			.defineInRange("holdAfterParticleTicks", 30, 0, 1200)
	}

	private fun particleConfigs() {
		particleLifetimeTicks = builder
			.comment("Ticks before the middle-finger particle disappears.")
			.defineInRange("particleLifetimeTicks", 3, 1, Int.MAX_VALUE)

		particleSize = builder
			.comment("Render size of the middle-finger particle.")
			.defineInRange("particleSize", 0.25, 0.01, 16.0)
	}

	private fun particlePositionConfigs() {
		builder.push("particlePosition")

		particlePitchDegrees = builder
			.comment("Pitch offset in degrees relative to the mob's head. Positive values rotate down.")
			.defineInRange("pitchDegrees", 15.0, -180.0, 180.0)

		particleYawDegrees = builder
			.comment("Yaw offset in degrees relative to the mob's head. Positive values rotate toward the viewer's left when facing the mob.")
			.defineInRange("yawDegrees", 20.0, -180.0, 180.0)

		particleDistance = builder
			.comment("Distance in blocks from the mob's eyes.")
			.defineInRange("distance", 1.5, 0.0, Double.MAX_VALUE)

		builder.pop()
	}

	companion object {
		private val configPair: Pair<ServerConfig, ModConfigSpec> =
			ModConfigSpec.Builder().configure(::ServerConfig)

		val CONFIG: ServerConfig = configPair.left
		val CONFIG_SPEC: ModConfigSpec = configPair.right
	}

}