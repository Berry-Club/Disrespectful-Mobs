package dev.aaronhowser.mods.disrespectful_mobs.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.util.RandomSource

class MiddleFingerParticle(
	level: ClientLevel,
	x: Double,
	y: Double,
	z: Double,
	sprite: TextureAtlasSprite,
	options: MiddleFingerParticleOptions
) : SingleQuadParticle(level, x, y, z, sprite) {

	init {
		lifetime = options.lifetime
		hasPhysics = false
		quadSize = options.quadSize
	}

	override fun getLayer(): Layer = Layer.TRANSLUCENT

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
			zVelocity: Double,
			random: RandomSource
		): Particle {
			return MiddleFingerParticle(level, x, y, z, sprites.get(random), options)
		}
	}

}