package com.chailotl.particular.particles.splashes;

import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import com.chailotl.particular.render.ParticleQuads;
import net.minecraft.util.ARGB;
import org.joml.Quaternionf;
import net.minecraft.client.particle.SingleQuadParticle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class WaterSplashRingParticle extends SingleQuadParticle
{
	protected final SpriteSet provider;
	private final float width;

	WaterSplashRingParticle(ClientLevel clientWorld, double x, double y, double z, float width, SpriteSet provider)
	{
		super(clientWorld, x, y, z, provider.first());
		gravity = 0;
		lifetime = 18;
		this.width = width;
		this.provider = provider;
		setSpriteFromAge(provider);
	}

	@Override
	protected Layer getLayer()
	{
		return Layer.TRANSLUCENT;
	}

	@Override
	public void tick()
	{
		super.tick();

		setSpriteFromAge(provider);

		if (!level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER))
		{
			this.remove();
		}
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta)
	{
		Vec3 vec3d = camera.position();
		float f = (float) (Mth.lerp(tickDelta, xo, x) - vec3d.x());
		float g = (float) (Mth.lerp(tickDelta, yo, y) - vec3d.y());
		float h = (float) (Mth.lerp(tickDelta, zo, z) - vec3d.z());

		float ageDelta = Mth.lerp(tickDelta, age - 1, (float)age);
		float progress = ageDelta / (float)lifetime;
		float scale = width * (0.8f + 0.2f * progress);

		Quaternionf flat = ParticleQuads.flat(0);
		state.add(getLayer(), f, g, h, flat.x, flat.y, flat.z, flat.w, scale,
			getU0(), getU1(), getV0(), getV1(), ARGB.colorFromFloat(alpha, rCol, gCol, bCol), getLightCoords(tickDelta));
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType>
	{
		private final SpriteSet provider;

		public Factory(SpriteSet provider)
		{
			this.provider = provider;
		}

		@Nullable
		@Override
		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double x, double y, double z, double g, double h, double i, RandomSource random)
		{
			return new WaterSplashRingParticle(clientWorld, x, y, z, (float) g, provider);
		}
	}
}