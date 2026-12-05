package dev.aaronhowser.mods.disrespectful_mobs.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.*

class MiddleFingerParticle(
	level: ClientLevel,
	x: Double,
	y: Double,
	z: Double,
	sprites: SpriteSet,
	options: MiddleFingerParticleOptions
) : TextureSheetParticle(level, x, y, z) {

	init {
		lifetime = options.lifetime
		hasPhysics = false
		quadSize = options.quadSize
		pickSprite(sprites)
	}

	override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

	class Provider(
		private val sprites: SpriteSet
	) : ParticleProvider<MiddleFingerParticleOptions> {

		override fun createParticle(
			options: MiddleFingerParticleOptions,
			level: ClientLevel,
			x: Double,
			y: Double,
			z: Double,
			xVelocity: Double,
			yVelocity: Double,
			zVelocity: Double
		): Particle {
			return MiddleFingerParticle(level, x, y, z, sprites, options)
		}
	}

}