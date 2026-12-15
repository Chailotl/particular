package com.chailotl.particular.config;

import com.chailotl.particular.Main;
import com.chailotl.particular.ParticularConfig;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Only loaded when YACL is installed. Labels reuse the translation keys of the old owo screen.
public final class ParticularConfigScreen
{
	private static final String PREFIX = "text.config." + Main.MOD_ID + ".";

	private ParticularConfigScreen() { }

	public static Screen create(Screen parent)
	{
		ParticularConfig c = Main.CONFIG;
		ParticularConfig d = new ParticularConfig();
		ParticularConfig.FireflySettings f = c.fireflySettings, fd = d.fireflySettings;
		ParticularConfig.FallingLeavesSettings l = c.fallingLeavesSettings, ld = d.fallingLeavesSettings;
		ParticularConfig.CaveDustSettings cd = c.caveDustSettings, cdd = d.caveDustSettings;

		ConfigCategory effects = ConfigCategory.createBuilder()
			.name(Component.translatable(PREFIX + "section.enabledEffects"))
			.option(bool("waterSplash", d.waterSplash, () -> c.waterSplash, v -> c.waterSplash = v))
			.option(bool("cascades", d.cascades, () -> c.cascades, v -> c.cascades = v))
			.option(bool("waterfallSpray", d.waterfallSpray, () -> c.waterfallSpray, v -> c.waterfallSpray = v))
			.option(bool("fireflies", d.fireflies, () -> c.fireflies, v -> c.fireflies = v))
			.option(bool("fallingLeaves", d.fallingLeaves, () -> c.fallingLeaves, v -> c.fallingLeaves = v))
			.option(bool("caveDust", d.caveDust, () -> c.caveDust, v -> c.caveDust = v))
			.option(bool("chestBubbles", d.chestBubbles, () -> c.chestBubbles, v -> c.chestBubbles = v))
			.option(bool("soulSandBubbles", d.soulSandBubbles, () -> c.soulSandBubbles, v -> c.soulSandBubbles = v))
			.option(bool("barrelBubbles", d.barrelBubbles, () -> c.barrelBubbles, v -> c.barrelBubbles = v))
			.option(bool("poppingBubbles", d.poppingBubbles, () -> c.poppingBubbles, v -> c.poppingBubbles = v))
			.option(bool("rainRipples", d.rainRipples, () -> c.rainRipples, v -> c.rainRipples = v))
			.option(bool("waterDripRipples", d.waterDripRipples, () -> c.waterDripRipples, v -> c.waterDripRipples = v))
			.option(bool("cakeEatingParticles", d.cakeEatingParticles, () -> c.cakeEatingParticles, v -> c.cakeEatingParticles = v))
			.option(bool("emissiveLavaDrips", d.emissiveLavaDrips, () -> c.emissiveLavaDrips, v -> c.emissiveLavaDrips = v))
			.build();

		ConfigCategory advanced = ConfigCategory.createBuilder()
			.name(Component.translatable(PREFIX + "section.advancedSettings"))
			.group(OptionGroup.createBuilder()
				.name(Component.translatable(PREFIX + "category.fireflySettings"))
				.option(integer("fireflySettings.startTime", fd.startTime, () -> f.startTime, v -> f.startTime = v, 0, 23999))
				.option(integer("fireflySettings.endTime", fd.endTime, () -> f.endTime, v -> f.endTime = v, 0, 23999))
				.option(decimal("fireflySettings.minTemp", fd.minTemp, () -> f.minTemp, v -> f.minTemp = v))
				.option(decimal("fireflySettings.maxTemp", fd.maxTemp, () -> f.maxTemp, v -> f.maxTemp = v))
				.option(bool("fireflySettings.canSpawnInRain", fd.canSpawnInRain, () -> f.canSpawnInRain, v -> f.canSpawnInRain = v))
				.option(chance("fireflySettings.grass", fd.grass, () -> f.grass, v -> f.grass = v))
				.option(chance("fireflySettings.tallGrass", fd.tallGrass, () -> f.tallGrass, v -> f.tallGrass = v))
				.option(chance("fireflySettings.flowers", fd.flowers, () -> f.flowers, v -> f.flowers = v))
				.option(chance("fireflySettings.tallFlowers", fd.tallFlowers, () -> f.tallFlowers, v -> f.tallFlowers = v))
				.build())
			.group(ListOption.<Float>createBuilder()
				.name(Component.translatable(PREFIX + "option.fireflySettings.dailyRandom"))
				.binding(fd.dailyRandom, () -> f.dailyRandom, v -> f.dailyRandom = new ArrayList<>(v))
				.controller(o -> FloatSliderControllerBuilder.create(o).range(0f, 1f).step(0.01f))
				.initial(1f)
				.minimumNumberOfEntries(1)
				.collapsed(true)
				.build())
			.group(OptionGroup.createBuilder()
				.name(Component.translatable(PREFIX + "category.fallingLeavesSettings"))
				.option(integer("fallingLeavesSettings.spawnChance", ld.spawnChance, () -> l.spawnChance, v -> l.spawnChance = v, 1, Integer.MAX_VALUE))
				.option(bool("fallingLeavesSettings.spawnRipples", ld.spawnRipples, () -> l.spawnRipples, v -> l.spawnRipples = v))
				.option(bool("fallingLeavesSettings.layFlatOnGround", ld.layFlatOnGround, () -> l.layFlatOnGround, v -> l.layFlatOnGround = v))
				.option(bool("fallingLeavesSettings.layFlatRightAngles", ld.layFlatRightAngles, () -> l.layFlatRightAngles, v -> l.layFlatRightAngles = v))
				.build())
			.group(OptionGroup.createBuilder()
				.name(Component.translatable(PREFIX + "category.caveDustSettings"))
				.option(integer("caveDustSettings.spawnChance", cdd.spawnChance, () -> cd.spawnChance, v -> cd.spawnChance = v, 1, Integer.MAX_VALUE))
				.option(integer("caveDustSettings.baseMaxAge", cdd.baseMaxAge, () -> cd.baseMaxAge, v -> cd.baseMaxAge = v, 1, Integer.MAX_VALUE))
				.option(Option.<Color>createBuilder()
					.name(Component.translatable(PREFIX + "option.caveDustSettings.color"))
					.binding(cdd.color, () -> cd.color, v -> cd.color = v)
					.controller(o -> ColorControllerBuilder.create(o).allowAlpha(false))
					.build())
				.option(integer("caveDustSettings.fadeDuration", cdd.fadeDuration, () -> cd.fadeDuration, v -> cd.fadeDuration = v, 0, Integer.MAX_VALUE))
				.option(decimal("caveDustSettings.maxAcceleration", cdd.maxAcceleration, () -> cd.maxAcceleration, v -> cd.maxAcceleration = v))
				.option(integer("caveDustSettings.accelChangeChance", cdd.accelChangeChance, () -> cd.accelChangeChance, v -> cd.accelChangeChance = v, 1, Integer.MAX_VALUE))
				.build())
			.group(ListOption.<String>createBuilder()
				.name(Component.translatable(PREFIX + "option.caveDustSettings.excludeBiomes"))
				.binding(ids(cdd.excludeBiomes), () -> ids(cd.excludeBiomes), v -> cd.excludeBiomes = parseIds(v))
				.controller(StringControllerBuilder::create)
				.initial("minecraft:")
				.collapsed(true)
				.build())
			.build();

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable(PREFIX + "title"))
			.category(effects)
			.category(advanced)
			.save(c::save)
			.build()
			.generateScreen(parent);
	}

	private static Option<Boolean> bool(String key, boolean def, Supplier<Boolean> get, Consumer<Boolean> set)
	{
		return Option.<Boolean>createBuilder()
			.name(Component.translatable(PREFIX + "option." + key))
			.binding(def, get, set)
			.controller(o -> BooleanControllerBuilder.create(o).coloured(true))
			.build();
	}

	private static Option<Integer> integer(String key, int def, Supplier<Integer> get, Consumer<Integer> set, int min, int max)
	{
		return Option.<Integer>createBuilder()
			.name(Component.translatable(PREFIX + "option." + key))
			.binding(def, get, set)
			.controller(o -> IntegerFieldControllerBuilder.create(o).range(min, max))
			.build();
	}

	private static Option<Float> decimal(String key, float def, Supplier<Float> get, Consumer<Float> set)
	{
		return Option.<Float>createBuilder()
			.name(Component.translatable(PREFIX + "option." + key))
			.binding(def, get, set)
			.controller(FloatFieldControllerBuilder::create)
			.build();
	}

	private static Option<Float> chance(String key, float def, Supplier<Float> get, Consumer<Float> set)
	{
		return Option.<Float>createBuilder()
			.name(Component.translatable(PREFIX + "option." + key))
			.binding(def, get, set)
			.controller(o -> FloatSliderControllerBuilder.create(o).range(0f, 1f).step(0.01f))
			.build();
	}

	private static List<String> ids(List<Identifier> list)
	{
		return new ArrayList<>(list.stream().map(Identifier::toString).toList());
	}

	// Entries that are not valid identifiers are dropped instead of failing the whole save.
	private static List<Identifier> parseIds(List<String> list)
	{
		return new ArrayList<>(list.stream().map(s -> Identifier.tryParse(s.trim())).filter(Objects::nonNull).toList());
	}
}
