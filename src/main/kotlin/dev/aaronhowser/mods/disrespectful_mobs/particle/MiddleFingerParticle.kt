package dev.aaronhowser.mods.disrespectful_mobs.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.SimpleParticleType

class MiddleFingerParticle(
	level: ClientLevel,
	x: Double,
	y: Double,
	z: Double,
	sprites: SpriteSet
) : TextureSheetParticle(level, x, y, z) {

	init {
		lifetime = 12
		hasPhysics = false
		quadSize = 0.25f
		pickSprite(sprites)
	}

	override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

	class Provider(
		private val sprites: SpriteSet
	) : ParticleProvider<SimpleParticleType> {

		override fun createParticle(
			particleType: SimpleParticleType,
			level: ClientLevel,
			x: Double,
			y: Double,
			z: Double,
			xVelocity: Double,
			yVelocity: Double,
			zVelocity: Double
		): Particle {
			return MiddleFingerParticle(level, x, y, z, sprites)
		}

	}

}