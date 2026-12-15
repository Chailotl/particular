package com.chailotl.particular.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 26.4 particles can only emit square quads (center, rotation, size). Particular's splashes
 * need rectangles, so every quad particle group gets this subclass (see InjectQuadParticleGroup),
 * which also accepts free-form quads given as four camera-relative corners.
 */
public class FreeQuadParticleRenderState extends QuadParticleRenderState
{
	private static final int FLOATS_PER_QUAD = 4 * 5;

	private final Map<SingleQuadParticle.Layer, Quads> quads = new IdentityHashMap<>();
	private int quadCount;

	/** Adds a quad; corners are camera-relative and wound counter-clockwise when seen from the front. */
	public void addQuad(SingleQuadParticle.Layer layer, float[] corners, float[] uvs, int color, int lightCoords)
	{
		Quads storage = quads.computeIfAbsent(layer, ignored -> new Quads());
		for (int i = 0; i < 4; i++)
		{
			storage.floats.add(corners[i * 3]);
			storage.floats.add(corners[i * 3 + 1]);
			storage.floats.add(corners[i * 3 + 2]);
			storage.floats.add(uvs[i * 2]);
			storage.floats.add(uvs[i * 2 + 1]);
		}
		storage.ints.add(color);
		storage.ints.add(lightCoords);
		quadCount++;
	}

	/** Same as {@link #addQuad} but also adds the back face, for quads seen from both sides. */
	public void addDoubleSidedQuad(SingleQuadParticle.Layer layer, float[] corners, float[] uvs, int color, int lightCoords)
	{
		addQuad(layer, corners, uvs, color, lightCoords);
		float[] backCorners = new float[12];
		float[] backUvs = new float[8];
		for (int i = 0; i < 4; i++)
		{
			int j = 3 - i;
			System.arraycopy(corners, j * 3, backCorners, i * 3, 3);
			System.arraycopy(uvs, j * 2, backUvs, i * 2, 2);
		}
		addQuad(layer, backCorners, backUvs, color, lightCoords);
	}

	@Override
	public void buildLayer(SingleQuadParticle.Layer layer, VertexConsumer builder)
	{
		super.buildLayer(layer, builder);
		Quads storage = quads.get(layer);
		if (storage == null) { return; }
		for (int q = 0; q < storage.ints.size() / 2; q++)
		{
			int color = storage.ints.get(q * 2);
			int light = storage.ints.get(q * 2 + 1);
			for (int v = 0; v < 4; v++)
			{
				int o = q * FLOATS_PER_QUAD + v * 5;
				builder.addVertex(storage.floats.get(o), storage.floats.get(o + 1), storage.floats.get(o + 2))
					.setUv(storage.floats.get(o + 3), storage.floats.get(o + 4))
					.setColor(color)
					.setLight(light);
			}
		}
	}

	@Override
	public Set<SingleQuadParticle.Layer> layers()
	{
		if (quadCount == 0) { return super.layers(); }
		Set<SingleQuadParticle.Layer> layers = new HashSet<>(super.layers());
		quads.forEach((layer, storage) -> { if (!storage.ints.isEmpty()) layers.add(layer); });
		return layers;
	}

	@Override
	public boolean isEmpty()
	{
		return super.isEmpty() && quadCount == 0;
	}

	@Override
	public void clear()
	{
		super.clear();
		quads.values().forEach(Quads::clear);
		quadCount = 0;
	}

	@Override
	public void submit(SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
	{
		if (super.isEmpty() && quadCount > 0)
		{
			// The parent only submits when it holds square quads itself.
			submitNodeCollector.submitQuadParticleGroup(this);
		}
		else
		{
			super.submit(submitNodeCollector, camera);
		}
	}

	private static final class Quads
	{
		final FloatList floats = new FloatList();
		final List<Integer> ints = new ArrayList<>();

		void clear()
		{
			floats.size = 0;
			ints.clear();
		}
	}

	private static final class FloatList
	{
		float[] values = new float[256];
		int size;

		void add(float value)
		{
			if (size == values.length) { values = java.util.Arrays.copyOf(values, size * 2); }
			values[size++] = value;
		}

		float get(int index)
		{
			return values[index];
		}
	}
}
