package com.chailotl.particular.test;

import com.chailotl.particular.Main;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

/**
 * Builds small scenes for each Particular effect, waits, then counts live particles by class and
 * takes a screenshot of each scene.
 */
public class ParticularClientTest implements FabricClientGameTest
{
	private static final String TAG = "[particular-test] ";

	@Override
	public void runTest(ClientGameTestContext context)
	{
		// Make the random effects frequent enough to see within a few seconds.
		context.runOnClient(mc -> {
			Main.CONFIG.fallingLeavesSettings.spawnChance = 3;
			Main.CONFIG.caveDustSettings.spawnChance = 2;
		});

		try (TestSingleplayerContext sp = context.worldBuilder()
			.adjustSettings(ParticularClientTest::normalWorld)
			.create())
		{
			TestServerContext server = sp.getServer();
			sp.getConnection().waitForChunksRender();
			server.runCommand("gamemode spectator @a");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("weather clear");
			server.runCommand("time set 14000");
			context.runOnClient(mc -> { if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });

			// Scene 1: a meadow of grass and flowers under an oak canopy, at night.
			int y = 140;
			// Commands only reach loaded chunks, so move there before building.
			server.runCommand("tp @p 0.5 " + (y + 3) + " 0.5");
			waitAndRender(context, sp, 20);
			server.runCommand("fillbiome -40 " + (y - 20) + " -40 40 " + (y + 30) + " 40 minecraft:plains");
			server.runCommand("fill -12 " + (y - 1) + " -12 12 " + (y - 1) + " 12 grass_block");
			server.runCommand("fill -12 " + y + " -12 12 " + y + " 12 poppy");
			server.runCommand("fill -12 " + y + " -12 -4 " + y + " 12 short_grass");
			server.runCommand("fill 2 " + (y + 6) + " -6 10 " + (y + 7) + " 2 oak_leaves[persistent=true]");
			server.runCommand("fill 2 " + (y + 6) + " 4 10 " + (y + 7) + " 10 birch_leaves[persistent=true]");
			server.runCommand("tp @p -6.5 " + (y + 3) + " 0.5 -100 10");
			waitAndRender(context, sp, 200);
			Map<String, Integer> meadow = countParticles(context);
			print("meadow", meadow);
			checkNotBlank(context.takeScreenshot("particular-meadow-night"));
			check(sum(meadow, "FireflyParticle") > 0, "fireflies spawn over grass and flowers at night");
			check(sum(meadow, "LeafParticle", "SpinningLeafParticle") > 0, "leaves fall from oak and birch leaves");

			server.runCommand("time set 6000");
			server.runCommand("tp @p 6.5 " + (y + 2) + " 9.5 160 -20");
			waitAndRender(context, sp, 100);
			checkNotBlank(context.takeScreenshot("particular-leaves-day"));

			// Scene 2: a two-deep pool fed by a waterfall, plus a waterlogged chest on soul sand.
			int px = 60;
			server.runCommand("tp @p " + px + " " + (y + 4) + " 0");
			waitAndRender(context, sp, 20);
			server.runCommand("fillbiome " + (px - 20) + " " + (y - 20) + " -20 " + (px + 20) + " " + (y + 30) + " 20 minecraft:plains");
			server.runCommand("fill " + (px - 8) + " " + (y - 3) + " -8 " + (px + 8) + " " + y + " 8 stone");
			server.runCommand("fill " + (px - 7) + " " + (y - 2) + " -7 " + (px + 7) + " " + y + " 7 water");
			server.runCommand("fill " + px + " " + (y + 1) + " -8 " + px + " " + (y + 9) + " -8 stone");
			server.runCommand("setblock " + px + " " + (y + 9) + " -7 water");
			server.runCommand("tp @p " + (px + 0.5) + " " + (y + 4) + " 6.5 180 30");
			waitAndRender(context, sp, 120);
			server.runCommand("summon minecraft:armor_stand " + (px - 3) + " " + (y + 12) + " 0");
			server.runCommand("summon minecraft:armor_stand " + (px + 3) + " " + (y + 8) + " -2");
			context.waitTicks(22);
			Map<String, Integer> pool = countParticles(context);
			print("pool", pool);
			checkNotBlank(context.takeScreenshot("particular-pool-splash"));
			check(sum(pool, "WaterSplashParticle", "WaterSplashFoamParticle", "WaterSplashRingParticle") > 0, "falling entities make a water splash");
			check(sum(pool, "WaterfallSprayParticle", "CascadeParticle") > 0, "the waterfall makes spray or cascades");

			server.runCommand("weather rain");
			waitAndRender(context, sp, 100);
			Map<String, Integer> rain = countParticles(context);
			print("rain", rain);
			checkNotBlank(context.takeScreenshot("particular-pool-rain"));
			check(sum(rain, "WaterRippleParticle") > 0, "rain on water makes ripples");
			server.runCommand("weather clear");

			// A waterlogged chest on soul sand opens by itself one second after it loads, for two to three seconds.
			server.runCommand("setblock " + (px + 4) + " " + (y - 3) + " 3 soul_sand");
			server.runCommand("setblock " + (px + 4) + " " + (y - 2) + " 3 chest[waterlogged=true]");
			server.runCommand("tp @p " + (px + 4.5) + " " + (y + 1) + " 7.5 180 50");
			context.waitTicks(50);
			Map<String, Integer> chest = countParticles(context);
			print("chest", chest);
			checkNotBlank(context.takeScreenshot("particular-chest-bubbles"));
			check(sum(chest, "BubbleColumnUpParticle") > 0, "the chest on soul sand releases bubbles");

			// Scene 3: a closed cave room below sea level.
			int cx = 120, cy = 20;
			server.runCommand("tp @p " + cx + " " + (cy + 2) + " 0");
			waitAndRender(context, sp, 20);
			server.runCommand("fill " + (cx - 8) + " " + (cy - 1) + " -8 " + (cx + 8) + " " + (cy + 7) + " 8 stone");
			server.runCommand("fill " + (cx - 7) + " " + cy + " -7 " + (cx + 7) + " " + (cy + 6) + " 7 cave_air");
			server.runCommand("fillbiome " + (cx - 8) + " " + (cy - 1) + " -8 " + (cx + 8) + " " + (cy + 7) + " 8 minecraft:plains");
			server.runCommand("tp @p " + (cx + 0.5) + " " + (cy + 2) + " 6.5 180 0");
			server.runCommand("effect give @p night_vision infinite 0 true");
			waitAndRender(context, sp, 160);
			Map<String, Integer> cave = countParticles(context);
			print("cave", cave);
			checkNotBlank(context.takeScreenshot("particular-cave-dust"));
			check(sum(cave, "CaveDustParticle") > 0, "cave dust floats in a dark cave below sea level");
		}
	}

	private static void normalWorld(WorldCreationUiState state)
	{
		state.setAllowCommands(true);
		state.setSeed("particular");
		state.setGenerateStructures(false);
		for (WorldCreationUiState.WorldTypeEntry entry : state.getNormalPresetList())
		{
			if (entry.preset() != null && entry.preset().is(WorldPresets.NORMAL))
			{
				state.setWorldType(entry);
			}
		}
	}

	private static void waitAndRender(ClientGameTestContext context, TestSingleplayerContext sp, int ticks)
	{
		context.waitTicks(10);
		sp.getConnection().waitForChunksRender();
		context.waitTicks(ticks);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Integer> countParticles(ClientGameTestContext context)
	{
		return context.computeOnClient(mc -> {
			try
			{
				Field groupsField = ParticleEngine.class.getDeclaredField("particles");
				groupsField.setAccessible(true);
				Field particlesField = ParticleGroup.class.getDeclaredField("particles");
				particlesField.setAccessible(true);
				Map<String, Integer> counts = new TreeMap<>();
				Map<?, ParticleGroup<?>> groups = (Map<?, ParticleGroup<?>>) groupsField.get(mc.particleEngine);
				for (ParticleGroup<?> group : groups.values())
				{
					for (Object particle : (Collection<?>) particlesField.get(group))
					{
						counts.merge(particle.getClass().getSimpleName(), 1, Integer::sum);
					}
				}
				return counts;
			}
			catch (ReflectiveOperationException e)
			{
				throw new RuntimeException(e);
			}
		});
	}

	private static int sum(Map<String, Integer> counts, String... names)
	{
		int total = 0;
		for (String name : names)
		{
			total += counts.getOrDefault(name, 0);
		}
		return total;
	}

	private static void print(String scene, Map<String, Integer> counts)
	{
		System.out.println(TAG + scene + " particles: " + counts);
	}

	/** Fails if a screenshot is one flat color, which would mean nothing rendered. */
	private static void checkNotBlank(Path screenshot)
	{
		try
		{
			BufferedImage image = ImageIO.read(screenshot.toFile());
			int first = image.getRGB(0, 0);
			boolean varied = false;
			for (int y = 0; y < image.getHeight() && !varied; y += 7)
			{
				for (int x = 0; x < image.getWidth(); x += 7)
				{
					if (image.getRGB(x, y) != first) { varied = true; break; }
				}
			}
			check(varied, screenshot.getFileName() + " shows a rendered scene");
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private static void check(boolean ok, String what)
	{
		if (!ok) { throw new AssertionError("Failed: " + what); }
		System.out.println(TAG + "ok: " + what);
	}
}
