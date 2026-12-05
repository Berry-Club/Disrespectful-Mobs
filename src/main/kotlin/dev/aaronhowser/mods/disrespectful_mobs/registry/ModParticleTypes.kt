package dev.aaronhowser.mods.disrespectful_mobs.registry

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModParticleTypes {

	val PARTICLE_TYPE_REGISTRY: DeferredRegister<ParticleType<*>> =
		DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, DisrespectfulMobs.MOD_ID)

	val MIDDLE_FINGER: DeferredHolder<ParticleType<*>, SimpleParticleType> =
		PARTICLE_TYPE_REGISTRY.register(
			"middle_finger",
			Supplier { SimpleParticleType(false) }
		)

}