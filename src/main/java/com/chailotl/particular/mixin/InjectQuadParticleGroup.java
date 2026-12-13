package com.chailotl.particular.mixin;

import com.chailotl.particular.render.FreeQuadParticleRenderState;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets quad particles also emit rectangles; see {@link FreeQuadParticleRenderState}. */
@Mixin(QuadParticleGroup.class)
public class InjectQuadParticleGroup
{
	@Redirect(
		method = "<init>",
		at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;"))
	private QuadParticleRenderState useFreeQuadState()
	{
		return new FreeQuadParticleRenderState();
	}
}
