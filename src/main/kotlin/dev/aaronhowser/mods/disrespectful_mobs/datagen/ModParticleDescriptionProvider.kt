package dev.aaronhowser.mods.disrespectful_mobs.datagen

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.client.data.ParticleDescriptionProvider

class ModParticleDescriptionProvider(
	output: PackOutput
) : ParticleDescriptionProvider(output) {

	override fun addDescriptions() {
		spriteSet(
			ModParticleTypes.MIDDLE_FINGER.get(),
			DisrespectfulMobs.modResource("middle_finger")
		)
	}

}