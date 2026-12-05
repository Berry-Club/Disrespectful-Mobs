package dev.aaronhowser.mods.disrespectful_mobs.event

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.particle.MiddleFingerParticle
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent

@EventBusSubscriber(
	modid = DisrespectfulMobs.MOD_ID,
	value = [Dist.CLIENT]
)
object ClientEvents {

	@SubscribeEvent
	fun registerParticleProviders(event: RegisterParticleProvidersEvent) {
		event.registerSpriteSet(
			ModParticleTypes.MIDDLE_FINGER.get(),
			MiddleFingerParticle::Provider
		)
	}

}