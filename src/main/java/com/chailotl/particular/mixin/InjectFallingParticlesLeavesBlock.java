package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingParticlesLeavesBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla leaves now drop their own falling leaf particles. Where Particular already spawns a leaf
 * for this block, skip the vanilla one so each tree drops one kind of leaf, not two.
 * Blocks registered with LeafData(null), such as cherry, pale oak and poplars, keep vanilla's.
 */
@Mixin(FallingParticlesLeavesBlock.class)
public class InjectFallingParticlesLeavesBlock
{
	@Inject(method = "makeFallingLeavesParticles", at = @At("HEAD"), cancellable = true)
	private void skipVanillaLeaves(Level level, BlockPos pos, RandomSource random, CallbackInfo ci)
	{
		if (Main.CONFIG.fallingLeaves() && Main.getLeafData(level.getBlockState(pos).getBlock()).getParticle() != null)
		{
			ci.cancel();
		}
	}
}
