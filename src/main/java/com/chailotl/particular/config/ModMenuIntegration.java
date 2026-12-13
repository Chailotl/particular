package com.chailotl.particular.config;

import com.chailotl.particular.Main;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.util.NullScreenFactory;
import net.fabricmc.loader.api.FabricLoader;

public class ModMenuIntegration implements ModMenuApi
{
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory()
	{
		if (FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3"))
		{
			return ParticularConfigScreen::create;
		}

		Main.LOGGER.info("YACL is not installed, so Particular has no config screen. Edit config/particular.json instead.");
		return new NullScreenFactory<>();
	}
}
