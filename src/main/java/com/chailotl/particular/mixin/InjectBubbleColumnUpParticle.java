package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubbleColumnUpParticle.class)
public abstract class InjectBubbleColumnUpParticle extends SingleQuadParticle
{
	protected InjectBubbleColumnUpParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite)
	{
		super(level, x, y, z, sprite);
	}

	@Inject(
		method = "tick",
		at = @At("TAIL"))
	private void releaseBubbles(CallbackInfo ci)
	{
		if (!Main.CONFIG.poppingBubbles()) { return; }

		// Since 26.4 vanilla pops column bubbles that reach the surface (with its own pop chance and sound).
		// Only pop the ones that run out of lifetime while still under water.
		if (this.removed && level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER))
		{
			Particle bubble = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0, 0, 0);
			if (bubble != null)
			{
				((AccessorBillboardParticle) bubble).setQuadSize(this.quadSize * 2f);
			}
		}
	}
}
