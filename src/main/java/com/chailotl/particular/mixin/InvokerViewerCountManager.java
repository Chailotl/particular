package com.chailotl.particular.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ContainerOpenersCounter.class)
public interface InvokerViewerCountManager {
    @Invoker
    public abstract void invokeOnOpen(Level world, BlockPos pos, BlockState state);

    @Invoker
    public abstract void invokeOnClose(Level world, BlockPos pos, BlockState state);

    @Invoker
    public abstract void invokeScheduleRecheck(Level world, BlockPos pos, BlockState state);

}
