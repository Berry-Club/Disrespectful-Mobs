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

	private var wasFlippingOff = false

	override fun setDown(down: Boolean) {
		super.setDown(down)

		val minecraft = Minecraft.getInstance()
		val player = minecraft.player

		val isFlippingOff = down && isDown() &&
				player != null && player.isAlive && !player.isSpectator &&
				minecraft.gui.screen() == null && minecraft.gui.overlay() == null &&
				minecraft.isWindowActive

		if (isFlippingOff == wasFlippingOff) return

		if (player != null && minecraft.connection != null) {
			PlayerMiddleFingerPacket(isFlippingOff).messageServer()
			wasFlippingOff = isFlippingOff
		} else {
			wasFlippingOff = false
		}
	}

	fun releaseWhenUnavailable() {
		if (!wasFlippingOff) return

		val minecraft = Minecraft.getInstance()
		val player = minecraft.player

		val shouldRelease = player == null || !player.isAlive || player.isSpectator ||
				minecraft.gui.screen() != null || minecraft.gui.overlay() != null || !minecraft.isWindowActive || !isDown()

		if (shouldRelease) {
			setDown(false)
		}
	}

	fun resetOnLogout() {
		super.setDown(false)
		wasFlippingOff = false
	}

}