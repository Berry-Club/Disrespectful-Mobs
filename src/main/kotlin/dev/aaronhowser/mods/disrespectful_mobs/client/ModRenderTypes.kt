package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType

object ModRenderTypes {

	private val UNLIT_TRANSLUCENT_CULL_PIPELINE: RenderPipeline =
		RenderPipelines.ENTITY_TRANSLUCENT_CULL.toBuilder()
			.withLocation(DisrespectfulMobs.modResource("pipeline/unlit_translucent_cull"))
			.withShaderDefine("NO_CARDINAL_LIGHTING")
			.withCull(true)
			.build()

	val MIDDLE_FINGER_FRONT: RenderType = middleFinger("middle_finger")
	val MIDDLE_FINGER_BACK: RenderType = middleFinger("middle_finger_pov")

	private fun middleFinger(texture: String): RenderType =
		RenderType.create(
			"${DisrespectfulMobs.MOD_ID}:$texture",
			RenderSetup.builder(UNLIT_TRANSLUCENT_CULL_PIPELINE)
				.withTexture("Sampler0", DisrespectfulMobs.modResource("textures/particle/$texture.png"))
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.sortOnUpload()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)

}