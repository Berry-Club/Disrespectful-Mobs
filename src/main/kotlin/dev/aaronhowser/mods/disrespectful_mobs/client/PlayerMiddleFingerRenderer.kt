package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.NeoForgeRenderTypes
import net.neoforged.neoforge.client.event.RenderLevelStageEvent

object PlayerMiddleFingerRenderer {

	private const val FIRST_PERSON_SIZE = 0.25f
	private const val FIRST_PERSON_PITCH_DEGREES = 17f
	private const val FIRST_PERSON_YAW_DEGREES = 35f
	private const val FIRST_PERSON_DISTANCE = 0.9

	private val texture = DisrespectfulMobs.modResource("textures/particle/middle_finger.png")
	private val firstPersonTexture = DisrespectfulMobs.modResource("textures/particle/middle_finger_pov.png")

	fun render(event: RenderLevelStageEvent) {
		val minecraft = Minecraft.getInstance()

		val viewer = minecraft.player ?: return
		val level = minecraft.level ?: return

		val camera = event.camera
		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(false)

		val renderType = RenderType.entityTranslucent(texture, false)
		val firstPersonRenderType = NeoForgeRenderTypes.getUnlitTranslucent(firstPersonTexture)
		val buffers = minecraft.renderBuffers().bufferSource()

		for (player in level.players()) {
			if (!player.isAlive || player.isSpectator) continue
			if (player !== viewer && player.isInvisibleTo(viewer)) continue
			if (player.getExistingDataOrNull(ModAttachmentTypes.IS_FLIPPING_OFF) != true) continue

			if (player === camera.entity && !camera.isDetached) {
				renderFirstPerson(event, level, buffers.getBuffer(firstPersonRenderType))
			} else {
				renderThirdPerson(event, level, player, partialTick, buffers.getBuffer(renderType))
			}
		}

		buffers.endBatch(renderType)
		buffers.endBatch(firstPersonRenderType)
	}

	private fun renderFirstPerson(event: RenderLevelStageEvent, level: Level, buffer: VertexConsumer) {
		val camera = event.camera
		val direction = gestureDirection(FIRST_PERSON_PITCH_DEGREES, FIRST_PERSON_YAW_DEGREES, camera.xRot, camera.yRot)
		val position = camera.position.add(direction.scale(FIRST_PERSON_DISTANCE))
		val light = LevelRenderer.getLightColor(level, BlockPos.containing(camera.position))

		renderQuad(event.poseStack, camera, position, FIRST_PERSON_SIZE, light, buffer)
	}

	private fun renderThirdPerson(
		event: RenderLevelStageEvent,
		level: Level,
		player: Player,
		partialTick: Float,
		buffer: VertexConsumer
	) {
		val config = ServerConfig.CONFIG
		val direction = gestureDirection(
			config.particlePitchDegrees.get().toFloat(),
			config.particleYawDegrees.get().toFloat(),
			player.getViewXRot(partialTick),
			player.getViewYRot(partialTick)
		)

		val position = player.getEyePosition(partialTick)
			.add(direction.scale(config.particleDistance.get()))
		val light = LevelRenderer.getLightColor(level, BlockPos.containing(position))
		val size = config.particleSize.get().toFloat()

		renderQuad(event.poseStack, event.camera, position, size, light, buffer)
	}

	private fun gestureDirection(pitchOffset: Float, yawOffset: Float, pitch: Float, yaw: Float): Vec3 {
		return Vec3.directionFromRotation(pitchOffset, yawOffset)
			.xRot(-pitch * Mth.DEG_TO_RAD)
			.yRot(-yaw * Mth.DEG_TO_RAD)
	}

	private fun renderQuad(
		poseStack: PoseStack,
		camera: Camera,
		position: Vec3,
		size: Float,
		light: Int,
		buffer: VertexConsumer
	) {
		val relativePosition = position.subtract(camera.position)

		poseStack.withPose {
			poseStack.translate(relativePosition.x, relativePosition.y, relativePosition.z)
			poseStack.mulPose(camera.rotation())
			poseStack.scale(size, size, size)

			val pose = poseStack.last()
			vertex(pose, buffer, -1f, -1f, 0f, 1f, light)
			vertex(pose, buffer, 1f, -1f, 1f, 1f, light)
			vertex(pose, buffer, 1f, 1f, 1f, 0f, light)
			vertex(pose, buffer, -1f, 1f, 0f, 0f, light)
		}
	}

	private fun vertex(pose: PoseStack.Pose, buffer: VertexConsumer, x: Float, y: Float, u: Float, v: Float, light: Int) {
		buffer.addVertex(pose, x, y, 0f)
			.setColor(-1)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(pose, 0f, 0f, 1f)
	}

}