package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.RenderLevelStageEvent

object PlayerMiddleFingerRenderer {

	private const val FIRST_PERSON_SIZE = 0.25f
	private const val FIRST_PERSON_PITCH_DEGREES = 17f
	private const val FIRST_PERSON_YAW_DEGREES = 35f
	private const val FIRST_PERSON_DISTANCE = 0.9

	private val frontTexture = DisrespectfulMobs.modResource("textures/particle/middle_finger.png")
	private val backTexture = DisrespectfulMobs.modResource("textures/particle/middle_finger_pov.png")
	private val frontRenderType = RenderType.entityTranslucentCull(frontTexture)
	private val backRenderType = RenderType.entityTranslucentCull(backTexture)

	fun render(event: RenderLevelStageEvent) {
		val minecraft = Minecraft.getInstance()

		val viewer = minecraft.player ?: return
		val level = minecraft.level ?: return

		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(false)
		val buffers = minecraft.renderBuffers().bufferSource()

		for (player in level.players()) {
			if (!player.isAlive || player.isSpectator) continue
			if (player !== viewer && player.isInvisibleTo(viewer)) continue
			if (player.getExistingDataOrNull(ModAttachmentTypes.IS_FLIPPING_OFF) != true) continue

			if (player === event.camera.entity && !event.camera.isDetached) {
				renderFirstPerson(event, buffers)
			} else {
				renderThirdPerson(event, player, partialTick, buffers)
			}
		}

		buffers.endBatch(frontRenderType)
		buffers.endBatch(backRenderType)
	}

	private fun renderFirstPerson(event: RenderLevelStageEvent, buffers: MultiBufferSource) {
		val camera = event.camera
		val direction = gestureDirection(FIRST_PERSON_PITCH_DEGREES, FIRST_PERSON_YAW_DEGREES, camera.xRot, camera.yRot)
		val relativePosition = direction.scale(FIRST_PERSON_DISTANCE)

		renderFaces(event.poseStack, relativePosition, camera.xRot, camera.yRot, FIRST_PERSON_SIZE, buffers)
	}

	private fun renderThirdPerson(
		event: RenderLevelStageEvent,
		player: Player,
		partialTick: Float,
		buffers: MultiBufferSource
	) {
		val pitch = player.getViewXRot(partialTick)
		val yaw = player.getViewYRot(partialTick)

		val direction = gestureDirection(
			ServerConfig.CONFIG.particlePitchDegrees.get().toFloat(),
			ServerConfig.CONFIG.particleYawDegrees.get().toFloat(),
			pitch,
			yaw
		)

		val relativePosition = player.getEyePosition(partialTick)
			.add(direction.scale(ServerConfig.CONFIG.particleDistance.get()))
			.subtract(event.camera.position)

		val size = ServerConfig.CONFIG.particleSize.get().toFloat()

		renderFaces(event.poseStack, relativePosition, pitch, yaw, size, buffers)
	}

	private fun gestureDirection(pitchOffset: Float, yawOffset: Float, pitch: Float, yaw: Float): Vec3 {
		return Vec3.directionFromRotation(pitchOffset, yawOffset)
			.xRot(-pitch * Mth.DEG_TO_RAD)
			.yRot(-yaw * Mth.DEG_TO_RAD)
	}

	private fun renderFaces(
		poseStack: PoseStack,
		relativePosition: Vec3,
		pitch: Float,
		yaw: Float,
		size: Float,
		buffers: MultiBufferSource
	) {
		poseStack.withPose {
			poseStack.translate(relativePosition.x, relativePosition.y, relativePosition.z)
			poseStack.mulPose(Axis.YP.rotationDegrees(-yaw))
			poseStack.mulPose(Axis.XP.rotationDegrees(pitch))
			poseStack.scale(size, size, size)

			renderFace(poseStack.last(), buffers.getBuffer(frontRenderType))
			poseStack.mulPose(Axis.YP.rotationDegrees(180f))
			renderFace(poseStack.last(), buffers.getBuffer(backRenderType))
		}
	}

	private fun renderFace(pose: PoseStack.Pose, buffer: VertexConsumer) {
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
			.setLight(LightTexture.FULL_BRIGHT)
			.setNormal(pose, 0f, 0f, 1f)
	}

}