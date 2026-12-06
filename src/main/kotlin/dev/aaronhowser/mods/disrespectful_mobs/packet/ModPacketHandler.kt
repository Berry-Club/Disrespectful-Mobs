package dev.aaronhowser.mods.disrespectful_mobs.packet

import dev.aaronhowser.mods.aaron.packet.AaronPacketRegistrar
import dev.aaronhowser.mods.disrespectful_mobs.packet.client_to_server.PlayerMiddleFingerPacket
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object ModPacketHandler : AaronPacketRegistrar {

	fun registerPayloads(event: RegisterPayloadHandlersEvent) {
		val registrar = event.registrar("1")

		toServer(
			registrar,
			PlayerMiddleFingerPacket.TYPE,
			PlayerMiddleFingerPacket.STREAM_CODEC
		)
	}

}