package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import net.minecraft.client.renderer.RenderStateShard.CULL
import net.minecraft.client.renderer.RenderStateShard.LIGHTMAP
import net.minecraft.client.renderer.RenderStateShard.OVERLAY
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard
import net.minecraft.client.renderer.RenderStateShard.TRANSLUCENT_TRANSPARENCY
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.client.ClientHooks.ClientEvents
import net.neoforged.neoforge.client.NeoForgeRenderTypes

object ModRenderTypes {

	private const val BUFFER_SIZE = 256

	val MIDDLE_FINGER_FRONT: RenderType =
		unlitTranslucentCull(DisrespectfulMobs.modResource("textures/particle/middle_finger.png"))

	val MIDDLE_FINGER_BACK: RenderType =
		unlitTranslucentCull(DisrespectfulMobs.modResource("textures/particle/middle_finger_pov.png"))

	/**
	 * Recreates [NeoForgeRenderTypes.getUnlitTranslucent] with back-face culling
	 */
	private fun unlitTranslucentCull(texture: ResourceLocation): RenderType =
		RenderType.create(
			"${DisrespectfulMobs.MOD_ID}:unlit_translucent_cull",
			DefaultVertexFormat.NEW_ENTITY,
			VertexFormat.Mode.QUADS,
			BUFFER_SIZE,
			true,
			true,
			RenderType.CompositeState.builder()
				.setShaderState(ShaderStateShard(ClientEvents::getEntityTranslucentUnlitShader))
				.setTextureState(TextureStateShard(texture, false, false))
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setCullState(CULL)
				.setLightmapState(LIGHTMAP)
				.setOverlayState(OVERLAY)
				.createCompositeState(true)
		)

}