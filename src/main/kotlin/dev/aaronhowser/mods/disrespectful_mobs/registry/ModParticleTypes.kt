package dev.aaronhowser.mods.disrespectful_mobs.registry

import com.mojang.serialization.MapCodec
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.particle.MiddleFingerParticleOptions
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModParticleTypes {

	val PARTICLE_TYPE_REGISTRY: DeferredRegister<ParticleType<*>> =
		DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, DisrespectfulMobs.MOD_ID)

	val MIDDLE_FINGER: DeferredHolder<ParticleType<*>, out ParticleType<MiddleFingerParticleOptions>> =
		register(
			"middle_finger",
			false,
			{ MiddleFingerParticleOptions.CODEC },
			{ MiddleFingerParticleOptions.STREAM_CODEC }
		)

	fun <T : ParticleOptions> register(
		name: String,
		overridesLimiter: Boolean,
		codecGetter: (ParticleType<T>) -> MapCodec<T>,
		streamCodecGetter: (ParticleType<T>) -> StreamCodec<in RegistryFriendlyByteBuf, T>
	): DeferredHolder<ParticleType<*>, out ParticleType<T>> {
		return PARTICLE_TYPE_REGISTRY.register(name, Supplier {
			object : ParticleType<T>(overridesLimiter) {
				override fun codec(): MapCodec<T> = codecGetter(this)
				override fun streamCodec(): StreamCodec<in RegistryFriendlyByteBuf, T> = streamCodecGetter(this)
			}
		})
	}

}