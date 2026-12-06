package dev.aaronhowser.mods.disrespectful_mobs.datagen.language

import dev.aaronhowser.mods.disrespectful_mobs.DisrespectfulMobs
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.LanguageProvider

class ModLanguageProvider(
	output: PackOutput
) : LanguageProvider(output, DisrespectfulMobs.MOD_ID, "en_us") {

	override fun addTranslations() {
		ModConfigLang.add(this)
		add("key.disrespectful_mobs.show_middle_finger", "Show Middle Finger")
	}

}