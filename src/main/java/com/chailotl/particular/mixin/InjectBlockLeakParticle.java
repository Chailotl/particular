package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import net.minecraft.client.particle.DripParticle;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DripParticle.class)
public class InjectBlockLeakParticle
{
	@Inject(
		method = "getLightCoords",
		at = @At("HEAD"),
		cancellable = true)
	public void getBrightness(float tint, CallbackInfoReturnable<Integer> cir)
	{
		if (!Main.CONFIG.emissiveLavaDrips()) { return; }

		if (((AccessorBlockLeakParticle) this).getType() == Fluids.LAVA)
		{
			cir.setReturnValue(15728880);
		}
	}
}