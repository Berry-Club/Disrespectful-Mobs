package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isNotTrue
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.Identifier
import net.minecraft.util.LightCoordsUtil
import net.minecraft.util.Mth
import net.minecraft.util.context.ContextKey
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent

object PlayerMiddleFingerRenderer {

	private val texture: Identifier = DisrespectfulMobs.modResource("textures/particle/middle_finger.png")
	private val middleFingersKey = ContextKey<List<MiddleFinger>>(DisrespectfulMobs.modResource("player_middle_fingers"))

	fun extractMiddleFingers(event: ExtractLevelRenderStateEvent) {
		val viewer = Minecraft.getInstance().player ?: return
		val camera = event.camera

		val middleFingers = mutableListOf<MiddleFinger>()
		val partialTick = event.renderState.worldPartialTicks

		for (player in event.level.players()) {
			if (!player.isAlive || player.isSpectator) continue
			if (player !== viewer && player.isInvisibleTo(viewer)) continue
			if (player.getExistingDataOrNull(ModAttachmentTypes.IS_FLIPPING_OFF).isNotTrue()) continue

			val isFirstPerson = player === camera.entity() && !camera.isDetached

			val eyePos = if (isFirstPerson) camera.position() else player.getEyePosition(partialTick)
			val pitch = if (isFirstPerson) camera.xRot() else player.getXRot(partialTick)
			val yaw = if (isFirstPerson) camera.yRot() else player.getViewYRot(partialTick)

			val direction = Vec3.directionFromRotation(
				ServerConfig.CONFIG.particlePitchDegrees.get().toFloat(),
				ServerConfig.CONFIG.particleYawDegrees.get().toFloat()
			)
				.xRot(-pitch * Mth.DEG_TO_RAD)
				.yRot(-yaw * Mth.DEG_TO_RAD)

			val position = eyePos.add(direction.scale(ServerConfig.CONFIG.particleDistance.get()))
			val light = LightCoordsUtil.getLightCoords(event.level, BlockPos.containing(position))

			middleFingers += MiddleFinger(
				position,
				ServerConfig.CONFIG.particleSize.get().toFloat(),
				light
			)
		}

		event.renderState.setRenderData(middleFingersKey, middleFingers)
	}

	fun submitMiddleFingers(event: SubmitCustomGeometryEvent) {
		val middleFingers = event.levelRenderState.getRenderData(middleFingersKey) ?: return

		val camera = event.levelRenderState.cameraRenderState
		val poseStack = event.poseStack

		val renderType = RenderTypes.entityTranslucent(texture, false)

		for (middleFinger in middleFingers) {
			val position = middleFinger.position.subtract(camera.pos)

			poseStack.withPose {
				poseStack.translate(position.x, position.y, position.z)
				poseStack.rotate(camera.orientation)
				poseStack.scale(middleFinger.size, middleFinger.size, middleFinger.size)
				event.submitNodeCollector.submitCustomGeometry(poseStack, renderType, middleFinger::draw)
			}
		}
	}

	private class MiddleFinger(
		val position: Vec3,
		val size: Float,
		val light: Int
	) {
		fun draw(pose: PoseStack.Pose, buffer: VertexConsumer) {
			vertex(pose, buffer, -1f, -1f, 0f, 1f)
			vertex(pose, buffer, 1f, -1f, 1f, 1f)
			vertex(pose, buffer, 1f, 1f, 1f, 0f)
			vertex(pose, buffer, -1f, 1f, 0f, 0f)
		}

		private fun vertex(pose: PoseStack.Pose, buffer: VertexConsumer, x: Float, y: Float, u: Float, v: Float) {
			buffer.addVertex(pose, x, y, 0f)
				.setColor(-1)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, 0f, 0f, 1f)
		}
	}

}