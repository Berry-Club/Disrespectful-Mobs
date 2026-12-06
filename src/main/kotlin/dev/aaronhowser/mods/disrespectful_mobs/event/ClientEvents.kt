package dev.aaronhowser.mods.disrespectful_mobs.event

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.client.MiddleFingerKeyMapping
import dev.aaronhowser.mods.disrespectful_mobs.client.PlayerMiddleFingerRenderer
import dev.aaronhowser.mods.disrespectful_mobs.particle.MiddleFingerParticle
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import net.minecraft.client.Minecraft
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.HumanoidArm
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent
import net.neoforged.neoforge.client.event.RenderHandEvent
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
	fun onRenderHand(event: RenderHandEvent) {
		val minecraft = Minecraft.getInstance()
		val player = minecraft.player ?: return
		val camera = minecraft.gameRenderer.mainCamera()

		if (camera.isDetached || camera.entity() !== player) return
		if (!player.isAlive || player.isSpectator) return
		if (player.getExistingDataOrNull(ModAttachmentTypes.IS_FLIPPING_OFF) != true) return

		val rightHand = if (player.mainArm == HumanoidArm.RIGHT) InteractionHand.MAIN_HAND else InteractionHand.OFF_HAND
		if (event.hand == rightHand) {
			event.isCanceled = true
		}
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