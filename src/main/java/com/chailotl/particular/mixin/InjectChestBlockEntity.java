package com.chailotl.particular.mixin;

import com.chailotl.particular.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BubbleColumnUpParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChestBlockEntity.class)
public abstract class InjectChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity
{
	@Unique
	private int ticksUntilNextSwitch = 20;
	@Unique
	private boolean isOpen = false;

	@Unique
	private static final int minClosedTime = 20 * 8;
	@Unique
	private static final int maxClosedTime = 20 * 24;
	@Unique
	private static final int minOpenTime = 20 * 2;
	@Unique
	private static final int maxOpenTime = 20 * 3;

	public InjectChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}

	@Unique
	private static boolean getSoulSand(Level world, BlockPos pos, BlockState state)
	{
		pos = pos.below();

		if (world.getBlockState(pos).getBlock() == Blocks.SOUL_SAND) { return true; }

		if (state.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.RIGHT)
		{
			BlockPos pos2 = pos.offset(state.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise(Direction.Axis.Y).getUnitVec3i());

			return world.getBlockState(pos2).getBlock() == Blocks.SOUL_SAND;
		}

		return false;
	}

	@SuppressWarnings("InvalidInjectorMethodSignature")
	@Inject(
		method = "lidAnimateTick",
		at = @At("TAIL"))
	private static void randomlyOpen(Level world, BlockPos pos, BlockState state, InjectChestBlockEntity blockEntity, CallbackInfo ci)
	{
		if (!Main.CONFIG.soulSandBubbles()) { return; }

		if (!state.getValue(BlockStateProperties.WATERLOGGED) ||
			state.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.LEFT ||
			!getSoulSand(world, pos, state))
		{
			return;
		}

		if (--blockEntity.ticksUntilNextSwitch <= 0)
		{
			ContainerOpenersCounter manager = ((AccessorChestBlockEntity) blockEntity).getOpenersCounter();
			if (blockEntity.isOpen)
			{
				blockEntity.isOpen = false;
				blockEntity.ticksUntilNextSwitch = world.getRandom().nextIntBetweenInclusive(minClosedTime, maxClosedTime);
				((AccessorChestBlockEntity) blockEntity).getChestLidController().shouldBeOpen(false);
				((InvokerViewerCountManager)manager).invokeOnClose(world, pos, blockEntity.getBlockState());
			}
			else
			{
				blockEntity.isOpen = true;
				blockEntity.ticksUntilNextSwitch = world.getRandom().nextIntBetweenInclusive(minOpenTime, maxOpenTime);
				((AccessorChestBlockEntity) blockEntity).getChestLidController().shouldBeOpen(true);
				((InvokerViewerCountManager)manager).invokeOnOpen(world, pos, blockEntity.getBlockState());
				world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.AMBIENT, 1f, 1f, true);
			}
		}

		if (blockEntity.isOpen &&
			blockEntity.ticksUntilNextSwitch > 10 &&
			blockEntity.ticksUntilNextSwitch % 2 == 0)
		{
			if (state.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.SINGLE)
			{
				Main.spawnBubble(BubbleColumnUpParticleOptions.HALF_POP, world, pos);
			}
			else
			{
				Main.spawnDoubleBubbles(BubbleColumnUpParticleOptions.HALF_POP, world, pos, state);
			}
		}
	}
}