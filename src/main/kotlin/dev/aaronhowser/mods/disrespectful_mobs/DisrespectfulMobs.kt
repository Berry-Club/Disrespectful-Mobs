package dev.aaronhowser.mods.disrespectful_mobs

import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Mod(DisrespectfulMobs.MOD_ID)
class DisrespectfulMobs(
	modContainer: ModContainer
) {

	init {

	}

	companion object {
		const val MOD_ID = "disrespectful_mobs"
		val LOGGER: Logger = LogManager.getLogger(MOD_ID)

		fun modResource(path: String): ResourceLocation =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
	}

}