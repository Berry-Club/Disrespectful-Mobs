package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.config.ServerConfig
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.RenderLevelStageEvent

object PlayerMiddleFingerRenderer {

	private val texture = DisrespectfulMobs.modResource("textures/particle/middle_finger.png")

	fun render(event: RenderLevelStageEvent) {
		val minecraft = Minecraft.getInstance()
		val viewer = minecraft.player ?: return
		val level = minecraft.level ?: return
		val camera = event.camera
		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(false)
		val poseStack = event.poseStack
		val config = ServerConfig.CONFIG
		val size = config.particleSize.get().toFloat()
		val renderType = RenderType.entityTranslucent(texture, false)
		val buffers = minecraft.renderBuffers().bufferSource()

		for (player in level.players()) {
			if (!player.isAlive || player.isSpectator) continue
			if (player !== viewer && player.isInvisibleTo(viewer)) continue
			if (player.getExistingDataOrNull(ModAttachmentTypes.IS_FLIPPING_OFF) != true) continue

			val firstPerson = player === camera.entity && !camera.isDetached
			val eyePosition = if (firstPerson) camera.position else player.getEyePosition(partialTick)
			val pitch = if (firstPerson) camera.xRot else player.getViewXRot(partialTick)
			val yaw = if (firstPerson) camera.yRot else player.getViewYRot(partialTick)

			val direction = Vec3.directionFromRotation(
				config.particlePitchDegrees.get().toFloat(),
				config.particleYawDegrees.get().toFloat()
			)
				.xRot(-pitch * Mth.DEG_TO_RAD)
				.yRot(-yaw * Mth.DEG_TO_RAD)

			val position = eyePosition.add(direction.scale(config.particleDistance.get()))
			val light = LevelRenderer.getLightColor(level, BlockPos.containing(position))
			val relativePosition = position.subtract(camera.position)

			poseStack.pushPose()
			poseStack.translate(relativePosition.x, relativePosition.y, relativePosition.z)
			poseStack.mulPose(camera.rotation())
			poseStack.scale(size, size, size)
			val pose = poseStack.last()
			val buffer = buffers.getBuffer(renderType)

			val leftTextureU = if (firstPerson) 1f else 0f
			val rightTextureU = 1f - leftTextureU

			vertex(pose, buffer, -1f, -1f, leftTextureU, 1f, light)
			vertex(pose, buffer, 1f, -1f, rightTextureU, 1f, light)
			vertex(pose, buffer, 1f, 1f, rightTextureU, 0f, light)
			vertex(pose, buffer, -1f, 1f, leftTextureU, 0f, light)
			poseStack.popPose()
		}

		buffers.endBatch(renderType)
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