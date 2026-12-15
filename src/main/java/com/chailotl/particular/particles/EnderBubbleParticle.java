package com.chailotl.particular.particles;

import com.chailotl.particular.Main;
import com.chailotl.particular.Particles;
import com.chailotl.particular.mixin.AccessorBillboardParticle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;

// Same motion as vanilla's BubbleColumnUpParticle, whose constructor is private since 26.4.
public class EnderBubbleParticle extends SingleQuadParticle
{
	protected EnderBubbleParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite sprite)
	{
		super(level, x, y, z, sprite);
		gravity = -0.125F;
		friction = 0.85F;
		setSize(0.02F, 0.02F);
		quadSize = quadSize * (random.nextFloat() * 0.6F + 0.2F);
		xd = xa * 0.2F + (random.nextFloat() * 2.0F - 1.0F) * 0.02F;
		yd = ya * 0.2F + (random.nextFloat() * 2.0F - 1.0F) * 0.02F;
		zd = za * 0.2F + (random.nextFloat() * 2.0F - 1.0F) * 0.02F;
		lifetime = (int)(40.0 / (random.nextFloat() * 0.8 + 0.2));
	}

	@Override
	public void tick()
	{
		super.tick();

		if (!removed && !level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER))
		{
			remove();
		}

		if (!Main.CONFIG.poppingBubbles()) { return; }

		if (removed)
		{
			Particle bubble = Minecraft.getInstance().particleEngine.createParticle(Particles.ENDER_BUBBLE_POP, x, y, z, 0, 0, 0);
			if (bubble != null)
			{
				((AccessorBillboardParticle) bubble).setQuadSize(quadSize * 2f);
			}
		}
	}

	@Override
	protected Layer getLayer()
	{
		return Layer.OPAQUE;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType>
	{
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider)
		{
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xa, double ya, double za, RandomSource random)
		{
			return new EnderBubbleParticle(level, x, y, z, xa, ya, za, spriteProvider.get(random));
		}
	}
}
