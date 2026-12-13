package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import com.chailotl.particular.Particles;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Rain splash particles moved from WeatherEffectRenderer.tickRainParticles to ClientLevel.tickWeatherEffects in 26.4.
@Mixin(ClientLevel.class)
public class InjectWeatherRendering
{
	@ModifyExpressionValue(
		method = "tickWeatherEffects",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/core/particles/ParticleTypes;RAIN:Lnet/minecraft/core/particles/SimpleParticleType;"
		)
	)
	private SimpleParticleType modifyParticleEffect(SimpleParticleType original, @Local FluidState fluidState)
	{
		if (fluidState.is(FluidTags.WATER) && Main.CONFIG.rainRipples())
		{
			return Particles.WATER_RIPPLE;
		}
		return original;
	}
}
