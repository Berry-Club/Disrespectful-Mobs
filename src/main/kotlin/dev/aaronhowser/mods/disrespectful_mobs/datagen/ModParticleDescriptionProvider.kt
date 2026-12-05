package dev.aaronhowser.mods.disrespectful_mobs.datagen

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.common.data.ParticleDescriptionProvider

class ModParticleDescriptionProvider(
	output: PackOutput,
	fileHelper: ExistingFileHelper
) : ParticleDescriptionProvider(output, fileHelper) {

	override fun addDescriptions() {
		sprite(ModParticleTypes.MIDDLE_FINGER.get(), DisrespectfulMobs.modResource("middle_finger"))
	}

}