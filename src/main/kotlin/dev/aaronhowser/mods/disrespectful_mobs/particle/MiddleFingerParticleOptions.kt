package dev.aaronhowser.mods.disrespectful_mobs.particle

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModParticleTypes
import io.netty.buffer.ByteBuf
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

class MiddleFingerParticleOptions(
	val lifetime: Int,
	val quadSize: Float
) : ParticleOptions {

	init {
		require(lifetime > 0) { "Particle lifetime must be positive" }
		require(quadSize.isFinite() && quadSize > 0f) { "Particle quad size must be finite and positive" }
	}

	override fun getType(): ParticleType<MiddleFingerParticleOptions> = ModParticleTypes.MIDDLE_FINGER.get()

	companion object {
		private const val DEFAULT_LIFETIME = 3
		private const val DEFAULT_QUAD_SIZE = 0.25f

		val CODEC: MapCodec<MiddleFingerParticleOptions> =
			RecordCodecBuilder.mapCodec { instance ->
				instance.group(
					Codec.intRange(1, Int.MAX_VALUE)
						.optionalFieldOf("lifetime", DEFAULT_LIFETIME)
						.forGetter(MiddleFingerParticleOptions::lifetime),
					Codec.floatRange(Float.MIN_VALUE, Float.MAX_VALUE)
						.optionalFieldOf("quad_size", DEFAULT_QUAD_SIZE)
						.forGetter(MiddleFingerParticleOptions::quadSize)
				).apply(instance, ::MiddleFingerParticleOptions)
			}

		val STREAM_CODEC: StreamCodec<ByteBuf, MiddleFingerParticleOptions> =
			StreamCodec.composite(
				ByteBufCodecs.VAR_INT, MiddleFingerParticleOptions::lifetime,
				ByteBufCodecs.FLOAT, MiddleFingerParticleOptions::quadSize,
				::MiddleFingerParticleOptions
			)
	}

}