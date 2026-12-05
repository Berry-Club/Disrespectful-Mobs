package dev.aaronhowser.mods.disrespectful_mobs.datagen.language

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import net.neoforged.neoforge.common.ModConfigSpec

object ModConfigLang {

	fun add(provider: ModLanguageProvider) {
		fun addConfig(name: String, value: String) {
			provider.add("${DisrespectfulMobs.MOD_ID}.configuration.$name", value)
		}

		fun addConfig(config: ModConfigSpec.ConfigValue<*>, value: String) {
			addConfig(config.path.last(), value)
		}

		val config = ServerConfig.CONFIG

		addConfig("glance", "Glance")
		addConfig(config.checkIntervalTicks, "Check Interval (ticks)")
		addConfig(config.chance, "Chance")
		addConfig(config.cooldownTicks, "Glance Cooldown (ticks)")
		addConfig(config.holdGazeTicks, "Hold Gaze Before Particle (ticks)")
		addConfig(config.holdAfterParticleTicks, "Hold Gaze After Particle (ticks)")

		addConfig("particle", "Particle")
		addConfig(config.particleLifetimeTicks, "Particle Lifetime (ticks)")
		addConfig(config.particleSize, "Particle Size")

		addConfig("position", "Position")
		addConfig("particlePosition", "Particle Position")
		addConfig(config.particlePitchDegrees, "Pitch Offset (degrees)")
		addConfig(config.particleYawDegrees, "Yaw Offset (degrees)")
		addConfig(config.particleDistance, "Distance from Eyes (blocks)")
	}

}