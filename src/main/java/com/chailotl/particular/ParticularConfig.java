package com.chailotl.particular;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

import java.awt.Color;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Replaces the owo-lib config, which has no 26.x build. The keys match the old owo model, so an
 * existing particular.json5 is read once and written back out as particular.json.
 */
public class ParticularConfig
{
	private static final Path DIR = FabricLoader.getInstance().getConfigDir();
	private static final Path FILE = DIR.resolve(Main.MOD_ID + ".json");
	private static final Path OWO_FILE = DIR.resolve(Main.MOD_ID + ".json5");

	private static final Gson GSON = new GsonBuilder()
		.setPrettyPrinting()
		.setStrictness(Strictness.LENIENT)
		.registerTypeAdapter(Identifier.class, (JsonSerializer<Identifier>) (id, type, ctx) -> new JsonPrimitive(id.toString()))
		.registerTypeAdapter(Identifier.class, (JsonDeserializer<Identifier>) (json, type, ctx) -> {
			Identifier id = Identifier.tryParse(json.getAsString());
			if (id == null) { throw new JsonParseException("Not an identifier: " + json); }
			return id;
		})
		.registerTypeAdapter(Color.class, (JsonSerializer<Color>) (color, type, ctx) -> new JsonPrimitive(String.format("#%06x", color.getRGB() & 0xFFFFFF)))
		.registerTypeAdapter(Color.class, (JsonDeserializer<Color>) (json, type, ctx) -> parseColor(json))
		.create();

	// Enabled effects
	public boolean waterSplash = true;
	public boolean cascades = true;
	public boolean waterfallSpray = true;
	public boolean fireflies = true;
	public boolean fallingLeaves = true;
	public boolean caveDust = true;
	public boolean chestBubbles = true;
	public boolean soulSandBubbles = true;
	public boolean barrelBubbles = true;
	public boolean poppingBubbles = true;
	public boolean rainRipples = true;
	public boolean waterDripRipples = true;
	public boolean cakeEatingParticles = true;
	public boolean emissiveLavaDrips = true;

	// Advanced settings
	public FireflySettings fireflySettings = new FireflySettings();
	public FallingLeavesSettings fallingLeavesSettings = new FallingLeavesSettings();
	public CaveDustSettings caveDustSettings = new CaveDustSettings();

	public static class FireflySettings
	{
		public int startTime = 12000;
		public int endTime = 23000;
		public float minTemp = 0.5f;
		public float maxTemp = 0.99f;
		public boolean canSpawnInRain = false;
		public List<Float> dailyRandom = new ArrayList<>(Arrays.asList(0f, 0f, 0f, 0.33f, 0.66f, 1f));
		public float grass = 1 / 6f;
		public float tallGrass = 1 / 12f;
		public float flowers = 1f;
		public float tallFlowers = 0.5f;

		public int startTime() { return startTime; }
		public int endTime() { return endTime; }
		public float minTemp() { return minTemp; }
		public float maxTemp() { return maxTemp; }
		public boolean canSpawnInRain() { return canSpawnInRain; }
		public List<Float> dailyRandom() { return dailyRandom; }
		public float grass() { return grass; }
		public float tallGrass() { return tallGrass; }
		public float flowers() { return flowers; }
		public float tallFlowers() { return tallFlowers; }

		void validate()
		{
			FireflySettings d = new FireflySettings();
			startTime = Math.clamp(startTime, 0, 23999);
			endTime = Math.clamp(endTime, 0, 23999);
			if (dailyRandom == null || dailyRandom.isEmpty()) { dailyRandom = d.dailyRandom; }
			dailyRandom.replaceAll(f -> f == null ? 0f : f);
			grass = Math.clamp(grass, 0f, 1f);
			tallGrass = Math.clamp(tallGrass, 0f, 1f);
			flowers = Math.clamp(flowers, 0f, 1f);
			tallFlowers = Math.clamp(tallFlowers, 0f, 1f);
		}
	}

	public static class FallingLeavesSettings
	{
		public int spawnChance = 60;
		public boolean spawnRipples = true;
		public boolean layFlatOnGround = true;
		public boolean layFlatRightAngles = false;

		public int spawnChance() { return spawnChance; }
		public boolean spawnRipples() { return spawnRipples; }
		public boolean layFlatOnGround() { return layFlatOnGround; }
		public boolean layFlatRightAngles() { return layFlatRightAngles; }

		void validate()
		{
			spawnChance = Math.max(1, spawnChance);
		}
	}

	public static class CaveDustSettings
	{
		public int spawnChance = 700;
		public int baseMaxAge = 200;
		public Color color = new Color(0x808080);
		public int fadeDuration = 20;
		public float maxAcceleration = 0.03f;
		public int accelChangeChance = 180;
		public List<Identifier> excludeBiomes = new ArrayList<>(Arrays.asList(
			Identifier.parse("minecraft:lush_caves"),
			Identifier.parse("minecraft:dripstone_caves"),
			Identifier.parse("minecraft:deep_dark")
		));
		// Dust color per biome. Biomes not listed use the color above.
		public Map<Identifier, Color> biomeColors = defaultBiomeColors();

		private static Map<Identifier, Color> defaultBiomeColors()
		{
			Map<Identifier, Color> map = new LinkedHashMap<>();
			map.put(Identifier.parse("minecraft:sulfur_caves"), new Color(0xD8CF8A));
			map.put(Identifier.parse("minecraft:ice_caves"), new Color(0xD4E4F0));
			return map;
		}

		public int spawnChance() { return spawnChance; }
		public int baseMaxAge() { return baseMaxAge; }
		public Color color() { return color; }
		public int fadeDuration() { return fadeDuration; }
		public float maxAcceleration() { return maxAcceleration; }
		public int accelChangeChance() { return accelChangeChance; }
		public List<Identifier> excludeBiomes() { return excludeBiomes; }
		public Color colorFor(Identifier biome) { return biome == null ? color : biomeColors.getOrDefault(biome, color); }

		void validate()
		{
			spawnChance = Math.max(1, spawnChance);
			baseMaxAge = Math.max(1, baseMaxAge);
			fadeDuration = Math.max(0, fadeDuration);
			accelChangeChance = Math.max(1, accelChangeChance);
			if (color == null) { color = new Color(0x808080); }
			if (excludeBiomes == null) { excludeBiomes = new ArrayList<>(); }
			excludeBiomes.removeIf(Objects::isNull);
			if (biomeColors == null) { biomeColors = defaultBiomeColors(); }
			biomeColors = new LinkedHashMap<>(biomeColors);
			biomeColors.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null);
		}
	}

	public boolean waterSplash() { return waterSplash; }
	public boolean cascades() { return cascades; }
	public boolean waterfallSpray() { return waterfallSpray; }
	public boolean fireflies() { return fireflies; }
	public boolean fallingLeaves() { return fallingLeaves; }
	public boolean caveDust() { return caveDust; }
	public boolean chestBubbles() { return chestBubbles; }
	public boolean soulSandBubbles() { return soulSandBubbles; }
	public boolean barrelBubbles() { return barrelBubbles; }
	public boolean poppingBubbles() { return poppingBubbles; }
	public boolean rainRipples() { return rainRipples; }
	public boolean waterDripRipples() { return waterDripRipples; }
	public boolean cakeEatingParticles() { return cakeEatingParticles; }
	public boolean emissiveLavaDrips() { return emissiveLavaDrips; }

	private void validate()
	{
		if (fireflySettings == null) { fireflySettings = new FireflySettings(); }
		if (fallingLeavesSettings == null) { fallingLeavesSettings = new FallingLeavesSettings(); }
		if (caveDustSettings == null) { caveDustSettings = new CaveDustSettings(); }
		fireflySettings.validate();
		fallingLeavesSettings.validate();
		caveDustSettings.validate();
	}

	public static ParticularConfig createAndLoad()
	{
		ParticularConfig config = null;
		boolean save = false;

		try
		{
			if (Files.exists(FILE))
			{
				config = read(Files.readString(FILE));
			}
			else if (Files.exists(OWO_FILE))
			{
				config = read(Files.readString(OWO_FILE));
				save = true;
				Main.LOGGER.info("Migrated {} to {}", OWO_FILE.getFileName(), FILE.getFileName());
			}
		}
		catch (IOException | RuntimeException e)
		{
			Main.LOGGER.error("Could not read the Particular config, using defaults", e);
			backUp(Files.exists(FILE) ? FILE : OWO_FILE);
			config = null;
		}

		if (config == null)
		{
			config = new ParticularConfig();
			save = true;
		}

		config.validate();
		if (save) { config.save(); }
		return config;
	}

	// Keep a broken config next to the new one, so saving the defaults does not destroy the user's edits.
	private static void backUp(Path file)
	{
		Path backup = file.resolveSibling(file.getFileName() + ".broken");
		try
		{
			Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
			Main.LOGGER.warn("Saved the unreadable config as {}", backup.getFileName());
		}
		catch (IOException e)
		{
			Main.LOGGER.error("Could not back up {}", file.getFileName(), e);
		}
	}

	static ParticularConfig read(String text)
	{
		try (Reader reader = new StringReader(text))
		{
			JsonReader json = new JsonReader(reader);
			json.setStrictness(Strictness.LENIENT);
			return GSON.fromJson(json, ParticularConfig.class);
		}
		catch (IOException e)
		{
			throw new JsonParseException(e);
		}
	}

	public void save()
	{
		validate();

		try
		{
			Files.createDirectories(DIR);
			try (Writer writer = Files.newBufferedWriter(FILE))
			{
				GSON.toJson(this, writer);
			}
		}
		catch (IOException e)
		{
			Main.LOGGER.error("Could not save the Particular config", e);
		}
	}

	// owo wrote colors as "#AARRGGBB" or "#RRGGBB" strings; also accept a plain integer.
	private static Color parseColor(JsonElement json)
	{
		if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber())
		{
			return new Color(json.getAsInt() & 0xFFFFFF);
		}

		String s = json.getAsString().trim();
		if (s.startsWith("#")) { s = s.substring(1); }
		if (s.startsWith("0x") || s.startsWith("0X")) { s = s.substring(2); }

		try
		{
			long value = Long.parseLong(s, 16);
			return new Color((int) (value & 0xFFFFFF));
		}
		catch (NumberFormatException e)
		{
			throw new JsonParseException("Not a color: " + json, e);
		}
	}
}
