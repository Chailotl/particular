package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import com.chailotl.particular.Particles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public class InjectBlock
{
	@Unique
	private static boolean isValidBiome(Holder<Biome> biome)
	{
		var key = biome.unwrapKey();
		return key.map(biomeRegistryKey -> !Main.CONFIG.caveDustSettings.excludeBiomes().contains(biomeRegistryKey.identifier())).orElse(true);
	}

	@Inject(at = @At("TAIL"), method = "animateTick")
	public void spawnParticles(BlockState state, Level world, BlockPos pos, RandomSource random, CallbackInfo ci)
	{
		Block block = state.getBlock();

		if (Main.CONFIG.fireflies())
		{
			// Fireflies
			double val = random.nextDouble();
			if ((block == Blocks.GRASS_BLOCK && val < Main.CONFIG.fireflySettings.grass()) ||
				(block == Blocks.TALL_GRASS && val < Main.CONFIG.fireflySettings.tallGrass()) ||
				((block instanceof FlowerBlock || block instanceof FlowerBedBlock) && val < Main.CONFIG.fireflySettings.flowers()) ||
				(block instanceof TallFlowerBlock && val < Main.CONFIG.fireflySettings.tallFlowers()))
			{
				Main.spawnFirefly(world, pos, random);
				return;
			}
		}

		if (Main.CONFIG.caveDust())
		{
			// Cave dust
			if (block == Blocks.AIR || block == Blocks.CAVE_AIR)
			{
				if (random.nextInt(Main.CONFIG.caveDustSettings.spawnChance()) == 0 && pos.getY() < world.getSeaLevel() && isValidBiome(world.getBiome(pos)))
				{
					float lightChance = 1f - Math.min(8, world.getBrightness(LightLayer.SKY, pos)) / 8f;
					float depthChance = Math.min(1f, (world.getSeaLevel() - pos.getY()) / 96f);

					if (random.nextFloat() < lightChance * depthChance)
					{
						double x = (double)pos.getX() + random.nextDouble();
						double y = (double)pos.getY() + random.nextDouble();
						double z = (double)pos.getZ() + random.nextDouble();
						world.addParticle(Particles.CAVE_DUST, x, y, z, 0.0, 0.0, 0.0);
					}
				}
			}
		}
	}
}