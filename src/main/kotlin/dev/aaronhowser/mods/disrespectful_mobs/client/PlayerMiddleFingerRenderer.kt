package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isNotTrue
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.LightCoordsUtil
import net.minecraft.util.Mth
import net.minecraft.util.context.ContextKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent

object PlayerMiddleFingerRenderer {

	private const val FIRST_PERSON_SIZE = 0.25f
	private const val FIRST_PERSON_PITCH_DEGREES = 17f
	private const val FIRST_PERSON_YAW_DEGREES = 35f
	private const val FIRST_PERSON_DISTANCE = 0.9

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

			val middleFinger = if (player === camera.entity() && !camera.isDetached) {
				extractFirstPerson(camera)
			} else {
				extractThirdPerson(player, partialTick)
			}
			middleFingers.add(middleFinger)
		}

		event.renderState.setRenderData(middleFingersKey, middleFingers)
	}

	private fun extractFirstPerson(camera: Camera): MiddleFinger {
		val pitch = camera.xRot()
		val yaw = camera.yRot()
		val direction = gestureDirection(FIRST_PERSON_PITCH_DEGREES, FIRST_PERSON_YAW_DEGREES, pitch, yaw)
		val position = camera.position().add(direction.scale(FIRST_PERSON_DISTANCE))

		return MiddleFinger(position, FIRST_PERSON_SIZE, pitch, yaw)
	}

	private fun extractThirdPerson(player: Player, partialTick: Float): MiddleFinger {
		val config = ServerConfig.CONFIG
		val pitch = player.getXRot(partialTick)
		val yaw = player.getViewYRot(partialTick)
		val direction = gestureDirection(
			config.particlePitchDegrees.get().toFloat(),
			config.particleYawDegrees.get().toFloat(),
			pitch,
			yaw
		)
		val position = player.getEyePosition(partialTick)
			.add(direction.scale(config.particleDistance.get()))

		return MiddleFinger(position, config.particleSize.get().toFloat(), pitch, yaw)
	}

	private fun gestureDirection(pitchOffset: Float, yawOffset: Float, pitch: Float, yaw: Float): Vec3 {
		return Vec3.directionFromRotation(pitchOffset, yawOffset)
			.xRot(-pitch * Mth.DEG_TO_RAD)
			.yRot(-yaw * Mth.DEG_TO_RAD)
	}

	fun submitMiddleFingers(event: SubmitCustomGeometryEvent) {
		val middleFingers = event.levelRenderState.getRenderData(middleFingersKey) ?: return

		val camera = event.levelRenderState.cameraRenderState
		val poseStack = event.poseStack
		val collector = event.submitNodeCollector

		for (middleFinger in middleFingers) {
			val position = middleFinger.position.subtract(camera.pos)

			poseStack.withPose {
				poseStack.translate(position.x, position.y, position.z)
				poseStack.rotateDegrees(Axis.YP, -middleFinger.yaw)
				poseStack.rotateDegrees(Axis.XP, middleFinger.pitch)
				poseStack.scale(middleFinger.size, middleFinger.size, middleFinger.size)

				collector.submitCustomGeometry(poseStack, ModRenderTypes.MIDDLE_FINGER_FRONT, ::drawFace)
				poseStack.rotateDegrees(Axis.YP, 180f)
				collector.submitCustomGeometry(poseStack, ModRenderTypes.MIDDLE_FINGER_BACK, ::drawFace)
			}
		}
	}

	private class MiddleFinger(val position: Vec3, val size: Float, val pitch: Float, val yaw: Float)

	private fun drawFace(pose: PoseStack.Pose, buffer: VertexConsumer) {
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
			.setLight(LightCoordsUtil.FULL_BRIGHT)
			.setNormal(pose, 0f, 0f, 1f)
	}

}