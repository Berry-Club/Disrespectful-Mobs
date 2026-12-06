package dev.aaronhowser.mods.disrespectful_mobs.registry

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import net.minecraft.network.codec.ByteBufCodecs
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.function.Supplier

object ModAttachmentTypes {

	val ATTACHMENT_TYPE_REGISTRY: DeferredRegister<AttachmentType<*>> =
		DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DisrespectfulMobs.MOD_ID)

	val IS_FLIPPING_OFF: DeferredHolder<AttachmentType<*>, AttachmentType<Boolean>> =
		ATTACHMENT_TYPE_REGISTRY.register(
			"is_flipping_off",
			Supplier {
				AttachmentType.builder(Supplier { false })
					.sync(ByteBufCodecs.BOOL)
					.build()
			}
		)

}