package dev.aaronhowser.mods.disrespectful_mobs.event

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import dev.aaronhowser.mods.disrespectful_mobs.goal.FuckYouGoal
import dev.aaronhowser.mods.disrespectful_mobs.packet.ModPacketHandler
import net.minecraft.world.entity.Mob
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

@EventBusSubscriber(
	modid = DisrespectfulMobs.MOD_ID
)
object CommonEvents {

	@SubscribeEvent
	fun registerPayloads(event: RegisterPayloadHandlersEvent) {
		ModPacketHandler.registerPayloads(event)
	}

	@SubscribeEvent
	fun onEntityJoinLevel(event: EntityJoinLevelEvent) {
		if (event.level.isClientSide) return
		val mob = event.entity as? Mob ?: return

		if (mob.goalSelector.availableGoals.any { it.goal is FuckYouGoal }) return

		mob.goalSelector.addGoal(Int.MAX_VALUE - 1, FuckYouGoal(mob))
	}

}