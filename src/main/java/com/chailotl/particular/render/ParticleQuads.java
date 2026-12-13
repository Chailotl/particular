package com.chailotl.particular.render;

import org.joml.Quaternionf;

/** Rotations for SingleQuadParticle quads, whose corners start at (±1, ±1, 0). */
public final class ParticleQuads
{
	/**
	 * Lays the quad flat, facing up: corner (1, -1) goes to (-1, 0, -1) and (1, 1) to (-1, 0, 1),
	 * matching the corner order Particular used for its horizontal particles before 26.4.
	 * It is a half turn around the (0, 1, 1) axis.
	 */
	private static final Quaternionf FLAT = new Quaternionf(0f, (float) Math.sqrt(0.5), (float) Math.sqrt(0.5), 0f);

	private ParticleQuads() { }

	/** A flat, upward-facing quad turned by {@code yaw} radians around the vertical axis. */
	public static Quaternionf flat(float yaw)
	{
		return new Quaternionf().rotateY(yaw).mul(FLAT);
	}
}
