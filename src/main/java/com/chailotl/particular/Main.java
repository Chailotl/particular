package com.chailotl.particular;

import com.chailotl.particular.compat.RegionsUnexplored;
import com.chailotl.particular.compat.Traverse;
import com.chailotl.particular.compat.WilderWild;
import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class Main implements ClientModInitializer
{
	public static final String MOD_ID = "particular";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final com.chailotl.particular.ParticularConfig CONFIG = com.chailotl.particular.ParticularConfig.createAndLoad();

	public static Identifier currentDimension;
	public static ConcurrentHashMap<BlockPos, Integer> cascades = new ConcurrentHashMap<>();
	private static float fireflyFrequency = 1f;
	private static long fireflyRollDay = Long.MIN_VALUE;

	private static Map<Block, LeafData> leavesData = new HashMap<>();

	@Override
	public void onInitializeClient()
	{
		LOGGER.info("I am quite particular about the effects I choose to add :3");

		// Populate leaves data
		leavesData.put(Blocks.OAK_LEAVES, new LeafData(Particles.OAK_LEAF));
		leavesData.put(Blocks.BIRCH_LEAVES, new LeafData(Particles.BIRCH_LEAF, new Color(FoliageColor.FOLIAGE_BIRCH)));
		leavesData.put(Blocks.SPRUCE_LEAVES, new LeafData(Particles.SPRUCE_LEAF, new Color(FoliageColor.FOLIAGE_EVERGREEN)));
		leavesData.put(Blocks.JUNGLE_LEAVES, new LeafData(Particles.JUNGLE_LEAF));
		leavesData.put(Blocks.ACACIA_LEAVES, new LeafData(Particles.ACACIA_LEAF));
		leavesData.put(Blocks.DARK_OAK_LEAVES, new LeafData(Particles.DARK_OAK_LEAF));
		leavesData.put(Blocks.AZALEA_LEAVES, new LeafData(Particles.AZALEA_LEAF, Color.white));
		leavesData.put(Blocks.FLOWERING_AZALEA_LEAVES, new LeafData(Particles.AZALEA_LEAF, Color.white));
		leavesData.put(Blocks.MANGROVE_LEAVES, new LeafData(Particles.MANGROVE_LEAF));
		leavesData.put(Blocks.CHERRY_LEAVES, new LeafData(null));
		leavesData.put(Blocks.PALE_OAK_LEAVES, new LeafData(null));
		// Poplars already drop vanilla's colored leaves; without an entry they would fall back to oak.
		leavesData.put(Blocks.RED_POPLAR_LEAVES, new LeafData(null));
		leavesData.put(Blocks.ORANGE_POPLAR_LEAVES, new LeafData(null));
		leavesData.put(Blocks.YELLOW_POPLAR_LEAVES, new LeafData(null));

		// Register
		Particles.register();

		// Mod compat
		if (FabricLoader.getInstance().isModLoaded("traverse"))
		{
			Traverse.addLeaves();
		}

		if (FabricLoader.getInstance().isModLoaded("regions_unexplored"))
		{
			RegionsUnexplored.addLeaves();
		}

		if (FabricLoader.getInstance().isModLoaded("wilderwild"))
		{
			WilderWild.addLeaves();
		}

		// Client events
		ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
			if (!Main.CONFIG.cascades()) { return; }

			// Changing dimensions doesn't count as unloading chunks so I need to do this test
			Identifier newDimension = world.dimension().identifier();
			if (!newDimension.equals(currentDimension))
			{
				currentDimension = newDimension;
				cascades.clear();
			}

			chunk.findBlocks(state -> state.getFluidState().isSourceOfType(Fluids.WATER), (pos, state) -> {
				updateCascade(world, pos, state.getFluidState());
			});
		});

		ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
			if (!Main.CONFIG.cascades()) { return; }

			cascades.forEach((pos, strength) -> {
				if (world.getChunk(pos).getPos().equals(chunk.getPos()))
				{
					cascades.remove(pos);
				}
			});
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			cascades.clear();
			fireflyRollDay = Long.MIN_VALUE;
			fireflyFrequency = 1f;
		});

		ClientTickEvents.START_LEVEL_TICK.register(world -> {
			RandomSource random = world.getRandom();

			// Roll the firefly frequency once per night. Tracking the day, rather than waiting for the exact
			// start tick, still rolls after a skipped tick, a time command or joining mid-night.
			long day = Math.floorDiv(world.getDefaultClockTime(), 24000L);
			if (timeOfDay(world) >= CONFIG.fireflySettings.startTime() && day != fireflyRollDay)
			{
				fireflyRollDay = day;
				fireflyFrequency = CONFIG.fireflySettings.dailyRandom().get(random.nextInt(CONFIG.fireflySettings.dailyRandom().size()));

				//LOGGER.info(fireflyFrequency + "");
			}

			// Cascades
			if (!Main.CONFIG.cascades()) { return; }

			cascades.forEach((pos, strength) -> {
				float height = world.getFluidState(pos.above()).getOwnHeight();
				double x = pos.getX();
				double y = (double) pos.getY() + random.nextDouble() * height + 1;
				double z =  pos.getZ();

				if (random.nextBoolean())
				{
					x += random.nextDouble();
					z += random.nextIntBetweenInclusive(0, 1);
				}
				else
				{
					x += random.nextIntBetweenInclusive(0, 1);
					z += random.nextDouble();
				}

				Particle cascade = Minecraft.getInstance().particleEngine.createParticle(Particles.CASCADE, x, y, z, 0, 0, 0);
				if (cascade != null)
				{
					float size = strength / 4f * height;
					cascade.scale(1f - (1f - size) / 2f);
				}
			});
		});
	}

	public static void registerLeafData(Block block, LeafData leafData)
	{
		leavesData.put(block, leafData);
	}

	public static void registerLeafData(Identifier id, LeafData leafData)
	{
		BuiltInRegistries.BLOCK.getOptional(id).ifPresent(block -> leavesData.put(block, leafData));
	}

	public static LeafData getLeafData(Block block)
	{
		return leavesData.getOrDefault(block, new Main.LeafData(Particles.OAK_LEAF));
	}

	public static class LeafData
	{
		private final ParticleOptions particle;
		private final BiFunction<Level, BlockPos, Color> colorBiFunc;

		public LeafData(ParticleOptions particle, BiFunction<Level, BlockPos, Color> colorBiFunc)
		{
			this.particle = particle;
			this.colorBiFunc = colorBiFunc;
		}

		public LeafData(ParticleOptions particle, Color color)
		{
			this(particle, (world, pos) -> color);
		}

		public LeafData(ParticleOptions particle)
		{
			this(particle, LeafData::blockTint);
		}

		// Use the same tint the leaf block renders with, so modded and vanilla tint sources both match.
		private static Color blockTint(Level world, BlockPos pos)
		{
			if (world instanceof ClientLevel client)
			{
				int tint = client.getClientLeafTintColor(pos);
				if (tint != -1) { return new Color(tint & 0xFFFFFF); }
			}
			return new Color(world instanceof BlockAndTintGetter tint ? BiomeColors.getAverageFoliageColor(tint, pos) : FoliageColor.FOLIAGE_DEFAULT);
		}

		public ParticleOptions getParticle()
		{
			return particle;
		}

		public Color getColor(Level world, BlockPos pos)
		{
			return colorBiFunc.apply(world, pos);
		}
	}

	// The clock now counts every tick since the world started, so take the time within the current day.
	public static long timeOfDay(Level world)
	{
		return world.getDefaultClockTime() % 24000L;
	}

	// 26.4 merged flowing water into Fluids.WATER, so a non-source state is the old FLOWING_WATER.
	private static boolean isFlowingWater(FluidState state)
	{
		return state.is(Fluids.WATER) && !state.isSource();
	}

	public static void updateCascade(Level world, BlockPos pos, FluidState state)
	{
		if (state.isSourceOfType(Fluids.WATER) &&
			isFlowingWater(world.getFluidState(pos.above())) &&
			world.getFluidState(pos.below()).isSourceOfType(Fluids.WATER))
		{
			int strength = 0;
			if (world.getFluidState(pos.north()).isSourceOfType(Fluids.WATER)) { ++strength; }
			if (world.getFluidState(pos.east()).isSourceOfType(Fluids.WATER)) { ++strength; }
			if (world.getFluidState(pos.south()).isSourceOfType(Fluids.WATER)) { ++strength; }
			if (world.getFluidState(pos.west()).isSourceOfType(Fluids.WATER)) { ++strength; }

			if (strength > 0)
			{
				// Check if encased
				if (!world.getBlockState(pos.above().north()).isAir() &&
					!world.getBlockState(pos.above().east()).isAir() &&
					!world.getBlockState(pos.above().south()).isAir() &&
					!world.getBlockState(pos.above().west()).isAir())
				{
					return;
				}

				// This wouldn't be needed in Rust
				pos = new BlockPos(pos.getX(), pos.getY(), pos.getZ());

				if (cascades.contains(pos))
				{
					cascades.replace(pos, strength);
				}
				else
				{
					cascades.put(pos, strength);
				}
			}
			else
			{
				cascades.remove(pos);
			}
		}
		else
		{
			cascades.remove(pos);
		}
	}

	public static void spawnBubble(ParticleOptions particle, Level world, BlockPos pos)
	{
		double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * 0.5d;
		double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
		double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * 0.5d;

		world.addParticle(particle, x, y, z, 0, 0, 0);
	}

	public static void spawnFirefly(Level world, BlockPos pos, RandomSource random)
	{
		if (random.nextDouble() > fireflyFrequency)
		{
			return;
		}

		Biome biome = world.getBiome(pos).value();
		float downfall = biome.climateSettings.downfall();
		if ((!world.isRaining() || CONFIG.fireflySettings.canSpawnInRain()) &&
			random.nextInt(30 - (int)(10 * downfall)) == 0)
		{
			long time = timeOfDay(world);
			float temp = biome.getBaseTemperature();
			if (time >= CONFIG.fireflySettings.startTime() &&
				time <= CONFIG.fireflySettings.endTime() &&
				temp >= CONFIG.fireflySettings.minTemp() &&
				temp <= CONFIG.fireflySettings.maxTemp())
			{
				world.addParticle(Particles.FIREFLY, pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, 0, 0, 0);
			}
		}
	}

	public static void spawnDoubleBubbles(ParticleOptions particle, Level world, BlockPos pos, BlockState state)
	{
		ChestType chestType = state.getValue(BlockStateProperties.CHEST_TYPE);

		int xLen = 0;
		int zLen = 0;
		int xOffset = 0;
		int zOffset = 0;

		switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING))
		{
			case NORTH ->
			{
				xLen = 1;

				if (chestType == ChestType.RIGHT)
				{
					xOffset = -1;
				}
			}
			case SOUTH ->
			{
				xLen = 1;

				if (chestType == ChestType.LEFT)
				{
					xOffset = -1;
				}
			}
			case EAST ->
			{
				zLen = 1;

				if (chestType == ChestType.RIGHT)
				{
					zOffset = -1;
				}
			}
			case WEST ->
			{
				zLen = 1;

				if (chestType == ChestType.LEFT)
				{
					zOffset = -1;
				}
			}
		}

		for (int i = 0; i < 2; ++i)
		{
			double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * (0.5d + xLen) + xOffset;
			double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
			double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * (0.5d + zLen) + zOffset;

			world.addParticle(particle, x, y, z, 0, 0, 0);
		}
	}

	public static void spawnChestBubbles(ParticleOptions particle, Level world, BlockPos pos)
	{
		for (int i = 0; i < 10; ++i)
		{
			spawnBubble(particle, world, pos);
		}
	}

	public static void spawnDoubleChestBubbles(ParticleOptions particle, Level world, BlockPos pos, BlockState state)
	{
		ChestType chestType = state.getValue(BlockStateProperties.CHEST_TYPE);

		int xLen = 0;
		int zLen = 0;
		int xOffset = 0;
		int zOffset = 0;

		switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING))
		{
			case NORTH ->
			{
				xLen = 1;

				if (chestType == ChestType.RIGHT)
				{
					xOffset = -1;
				}
			}
			case SOUTH ->
			{
				xLen = 1;

				if (chestType == ChestType.LEFT)
				{
					xOffset = -1;
				}
			}
			case EAST ->
			{
				zLen = 1;

				if (chestType == ChestType.RIGHT)
				{
					zOffset = -1;
				}
			}
			case WEST ->
			{
				zLen = 1;

				if (chestType == ChestType.LEFT)
				{
					zOffset = -1;
				}
			}
		}

		for (int i = 0; i < 20; ++i)
		{
			double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * (0.5d + xLen) + xOffset;
			double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
			double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * (0.5d + zLen) + zOffset;

			world.addParticle(particle, x, y, z, 0, 0, 0);
		}
	}
}