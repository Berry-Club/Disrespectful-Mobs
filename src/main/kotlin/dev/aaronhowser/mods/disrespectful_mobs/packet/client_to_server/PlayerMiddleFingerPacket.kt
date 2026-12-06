package dev.aaronhowser.mods.disrespectful_mobs.packet.client_to_server

import dev.aaronhowser.mods.aaron.packet.AaronPacket
import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.registry.ModAttachmentTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.handling.IPayloadContext

class PlayerMiddleFingerPacket(
	val held: Boolean
) : AaronPacket() {

	override fun type(): CustomPacketPayload.Type<PlayerMiddleFingerPacket> = TYPE

	override fun handleOnServer(context: IPayloadContext) {
		val player = context.player() as? ServerPlayer ?: return
		val attachment = ModAttachmentTypes.IS_FLIPPING_OFF
		val active = player.getExistingDataOrNull(attachment) == true
		val middleFingerAllowed = held && player.isAlive && !player.isSpectator

		if (active == middleFingerAllowed) return

		if (middleFingerAllowed) {
			player.setData(attachment, true)
		} else {
			player.removeData(attachment)
		}
	}

	companion object {
		val TYPE = makeType<PlayerMiddleFingerPacket>(DisrespectfulMobs.modResource("player_middle_finger"))

		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PlayerMiddleFingerPacket> =
			StreamCodec.composite(
				ByteBufCodecs.BOOL, PlayerMiddleFingerPacket::held,
				::PlayerMiddleFingerPacket
			)
	}

}