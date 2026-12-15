package com.chailotl.particular.particles.splashes;

import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import com.chailotl.particular.render.FreeQuadParticleRenderState;
import net.minecraft.client.particle.SingleQuadParticle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import java.awt.*;

public class WaterSplashParticle extends SingleQuadParticle
{
	protected final SpriteSet provider;
	private final float width;
	private final float height;
	private final Color color;
	protected boolean colored = true;

	WaterSplashParticle(ClientLevel clientWorld, double x, double y, double z, float width, float height, SpriteSet provider)
	{
		super(clientWorld, x, y, z, provider.first());
		gravity = 0;
		lifetime = 18;
		this.width = width;
		this.height = height;
		this.provider = provider;
		setSpriteFromAge(provider);

		color = new Color(BiomeColors.getAverageWaterColor(clientWorld, BlockPos.containing(x, y, z)));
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
		// The splash is four upright walls around a square, which the square-only quad API can't express.
		if (!(state instanceof FreeQuadParticleRenderState free)) { return; }

		Vec3 vec3d = camera.position();
		float f = (float)(Mth.lerp(tickDelta, xo, x) - vec3d.x());
		float g = (float)(Mth.lerp(tickDelta, yo, y) - vec3d.y());
		float h = (float)(Mth.lerp(tickDelta, zo, z) - vec3d.z());

		Vector3f[] vector3fs = new Vector3f[]{new Vector3f(-1.0F, 0.0F, -1.0f), new Vector3f(-1.0F, 0.0F, 1.0F), new Vector3f(1.0F, 0.0F, 1.0F), new Vector3f(1.0F, 0.0F, -1.0F)};
		float ageDelta = Mth.lerp(tickDelta, age - 1, (float)age);
		float progress = ageDelta / (float)lifetime;
		float scale = width * (0.8f + 0.2f * progress);

		for (int i = 0; i < 4; ++i)
		{
			Vector3f vector3f2 = vector3fs[i];
			vector3f2.mul(scale);
			vector3f2.add(f, g, h);
		}

		// Inset by two texels of the sprite, as the old code did with the atlas width.
		float unit = 2f * (getU1() - getU0()) / sprite.contents().width();
		float l = getU0() + unit;
		float m = getU1() - unit;
		float n = getV0();
		float o = getV1();
		int light = getLightCoords(tickDelta);
		int color = colored ? this.color.getRGB() : Color.white.getRGB();
		renderSide(free, vector3fs, 0, 1, height, l, m, n, o, light, color);
		renderSide(free, vector3fs, 1, 2, height, l, m, n, o, light, color);
		renderSide(free, vector3fs, 2, 3, height, l, m, n, o, light, color);
		renderSide(free, vector3fs, 3, 0, height, l, m, n, o, light, color);
	}
	private void renderSide(FreeQuadParticleRenderState state, Vector3f[] vector3fs, int a, int b, float height, float l, float m, float n, float o, int light, int color)
	{
		Vector3f va = vector3fs[a], vb = vector3fs[b];
		state.addDoubleSidedQuad(getLayer(),
			new float[]{va.x(), va.y(), va.z(), vb.x(), vb.y(), vb.z(), vb.x(), vb.y() + height, vb.z(), va.x(), va.y() + height, va.z()},
			new float[]{l, o, m, o, m, n, l, n},
			color, light);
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
			return new WaterSplashParticle(clientWorld, x, y, z, (float) g, (float) h, provider);
		}
	}
}