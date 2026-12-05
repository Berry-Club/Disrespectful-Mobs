package dev.aaronhowser.mods.disrespectful_mobs.datagen

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.datagen.language.ModLanguageProvider
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent

@EventBusSubscriber(modid = DisrespectfulMobs.MOD_ID)
object ModDataGen {

	@SubscribeEvent
	fun onGatherData(event: GatherDataEvent) {
		val generator = event.generator
		val output = generator.packOutput
		val existingFileHelper = event.existingFileHelper

		generator.addProvider(
			event.includeClient(),
			ModParticleDescriptionProvider(output, existingFileHelper)
		)
		generator.addProvider(
			event.includeClient(),
			ModLanguageProvider(output)
		)
	}

}