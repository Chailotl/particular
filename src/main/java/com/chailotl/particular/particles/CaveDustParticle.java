package com.chailotl.particular.particles;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;

import com.chailotl.particular.Main;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class CaveDustParticle extends BaseAshSmokeParticle
{
	protected CaveDustParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, float scaleMultiplier, SpriteSet spriteProvider)
	{
		super(world, x, y, z, 0, 0, 0, velocityX, velocityY, velocityZ, scaleMultiplier, spriteProvider, 0, Main.CONFIG.caveDustSettings.baseMaxAge(), 0, true);

		// Tint the dust by the biome it spawns in, such as yellow in sulfur caves.
		java.awt.Color color = Main.CONFIG.caveDustSettings.colorFor(world.getBiome(BlockPos.containing(x, y, z)).unwrapKey().map(ResourceKey::identifier).orElse(null));
		rCol = color.getRed() / 255f;
		gCol = color.getGreen() / 255f;
		bCol = color.getBlue() / 255f;

		gravity = (random.nextFloat() - 0.5f) * Main.CONFIG.caveDustSettings.maxAcceleration();
	}

	@Override
	public void tick()
	{
		super.tick();

		if (random.nextInt(Main.CONFIG.caveDustSettings.accelChangeChance()) == 0)
		{
			gravity = (random.nextFloat() - 0.5f) * Main.CONFIG.caveDustSettings.maxAcceleration();
		}

		int fadeDuration = Main.CONFIG.caveDustSettings.fadeDuration();

		// A fade of 0 ticks means no fade; dividing by it would give NaN alpha.
		if (fadeDuration <= 0)
		{
			alpha = 1;
		}
		else if (age <= fadeDuration)
		{
			alpha = age / (float)fadeDuration;
		}
		else if (age > lifetime - fadeDuration)
		{
			alpha = (lifetime - age) / (float)fadeDuration;
		}
	}

	@Override
	public Layer getLayer()
	{
		return Layer.TRANSLUCENT;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType>
	{
		private final SpriteSet provider;

		public Factory(SpriteSet provider)
		{
			this.provider = provider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double x, double y, double z, double velX, double velY, double velZ, RandomSource random)
		{
			return new CaveDustParticle(clientWorld, x, y, z, 0, 0, 0, 1.0F, provider);
		}
	}
}