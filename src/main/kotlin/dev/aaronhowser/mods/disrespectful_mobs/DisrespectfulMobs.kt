package dev.aaronhowser.mods.disrespectful_mobs

import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.client.gui.ConfigurationScreen
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import thedarkcolour.kotlinforforge.neoforge.forge.runWhenOn

@Mod(DisrespectfulMobs.MOD_ID)
class DisrespectfulMobs(
	modEventBus: IEventBus,
	modContainer: ModContainer
) {

	init {
		ModParticleTypes.PARTICLE_TYPE_REGISTRY.register(modEventBus)
		ModAttachmentTypes.ATTACHMENT_TYPE_REGISTRY.register(modEventBus)

		runWhenOn(Dist.CLIENT) {
			val screenFactory = IConfigScreenFactory { container, screen -> ConfigurationScreen(container, screen) }
			modContainer.registerExtensionPoint(IConfigScreenFactory::class.java, screenFactory)
		}

		modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.CONFIG_SPEC)
	}

	companion object {
		const val MOD_ID = "disrespectful_mobs"
		val LOGGER: Logger = LogManager.getLogger(MOD_ID)

		fun modResource(path: String): ResourceLocation =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
	}

}