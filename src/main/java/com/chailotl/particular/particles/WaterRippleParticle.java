package com.chailotl.particular.particles;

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
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class WaterRippleParticle extends SingleQuadParticle
{
	protected final SpriteSet provider;

	protected WaterRippleParticle(ClientLevel world, double x, double y, double z, SpriteSet provider)
	{
		super(world, x, y, z, provider.first());
		lifetime = 7;
		alpha = 0.2f;
		quadSize = 0.25f;
		this.provider = provider;
		setSpriteFromAge(provider);
	}

	@Override
	public void tick()
	{
		xo = x;
		yo = y;
		zo = z;
		if (age++ >= lifetime)
		{
			remove();
		}
		else
		{
			setSpriteFromAge(provider);
		}
	}

	@Override
	protected SingleQuadParticle.Layer getLayer()
	{
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta)
	{
		Vec3 vec3d = camera.position();
		float f = (float)(Mth.lerp(tickDelta, xo, x) - vec3d.x());
		float g = (float)(Mth.lerp(tickDelta, yo, y) - vec3d.y());
		float h = (float)(Mth.lerp(tickDelta, zo, z) - vec3d.z());

		Quaternionf flat = ParticleQuads.flat(0);
		state.add(getLayer(), f, g, h, flat.x, flat.y, flat.z, flat.w, getQuadSize(tickDelta),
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

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velX, double velY, double velZ, RandomSource random)
		{
			return new WaterRippleParticle(world, x, y, z, provider);
		}
	}
}