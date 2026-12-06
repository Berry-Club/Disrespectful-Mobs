package dev.aaronhowser.mods.disrespectful_mobs.event

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.client.MiddleFingerKeyMapping
import dev.aaronhowser.mods.disrespectful_mobs.client.PlayerMiddleFingerRenderer
import dev.aaronhowser.mods.disrespectful_mobs.particle.MiddleFingerParticle
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent

@EventBusSubscriber(
	modid = DisrespectfulMobs.MOD_ID,
	value = [Dist.CLIENT]
)
object ClientEvents {

	private val showMiddleFinger = MiddleFingerKeyMapping()

	@SubscribeEvent
	fun registerKeyMappings(event: RegisterKeyMappingsEvent) {
		event.register(showMiddleFinger)
	}

	@SubscribeEvent
	fun afterClientTick(event: ClientTickEvent.Post) {
		showMiddleFinger.releaseWhenUnavailable()
	}

	@SubscribeEvent
	fun onLoggingOut(event: ClientPlayerNetworkEvent.LoggingOut) {
		showMiddleFinger.resetOnLogout()
	}

	@SubscribeEvent
	fun registerParticleProviders(event: RegisterParticleProvidersEvent) {
		event.registerSpriteSet(
			ModParticleTypes.MIDDLE_FINGER.get(),
			MiddleFingerParticle::Provider
		)
	}

	@SubscribeEvent
	fun extractRenderState(event: ExtractLevelRenderStateEvent) {
		PlayerMiddleFingerRenderer.extractMiddleFingers(event)
	}

	@SubscribeEvent
	fun submitCustomGeometry(event: SubmitCustomGeometryEvent) {
		PlayerMiddleFingerRenderer.submitMiddleFingers(event)
	}

}