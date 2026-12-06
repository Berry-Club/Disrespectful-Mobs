package dev.aaronhowser.mods.disrespectful_mobs.client

import com.mojang.blaze3d.platform.InputConstants
import dev.aaronhowser.mods.disrespectful_mobs.packet.client_to_server.PlayerMiddleFingerPacket
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.neoforged.neoforge.client.settings.KeyConflictContext

class MiddleFingerKeyMapping : KeyMapping(
	"key.disrespectful_mobs.show_middle_finger",
	KeyConflictContext.IN_GAME,
	InputConstants.Type.KEYBOARD,
	InputConstants.UNKNOWN.value,
	Category.MISC
) {

	private var middleFingerRequested = false

	override fun setDown(down: Boolean) {
		super.setDown(down)

		val minecraft = Minecraft.getInstance()
		val player = minecraft.player
		val middleFingerActive = down && isDown() &&
				player != null && player.isAlive && !player.isSpectator &&
				minecraft.gui.screen() == null && minecraft.gui.overlay() == null &&
				minecraft.isWindowActive

		if (middleFingerActive == middleFingerRequested) return

		if (player != null && minecraft.connection != null) {
			PlayerMiddleFingerPacket(middleFingerActive).messageServer()
			middleFingerRequested = middleFingerActive
		} else {
			middleFingerRequested = false
		}
	}

	fun releaseWhenUnavailable() {
		if (!middleFingerRequested) return

		val minecraft = Minecraft.getInstance()
		val player = minecraft.player

		if (player == null || !player.isAlive || player.isSpectator ||
			minecraft.gui.overlay() != null || !minecraft.isWindowActive || !isDown()
		) {
			setDown(false)
		}
	}

	fun resetOnLogout() {
		super.setDown(false)
		middleFingerRequested = false
	}

}