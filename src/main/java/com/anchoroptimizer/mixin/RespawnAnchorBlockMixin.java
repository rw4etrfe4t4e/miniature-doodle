package com.anchoroptimizer.mixin;

import com.anchoroptimizer.AnchorThrottle;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Targets the private vanilla method
 * {@code RespawnAnchorBlock.explode(BlockState, ServerWorld, BlockPos)} (Yarn 1.21.11).
 */
@Mixin(RespawnAnchorBlock.class)
public abstract class RespawnAnchorBlockMixin {
	@Shadow
	protected abstract void explode(BlockState state, ServerWorld world, BlockPos explodedPos);

	@Inject(method = "explode", at = @At("HEAD"), cancellable = true)
	private void anchoroptimizer$throttleExplosion(BlockState state, ServerWorld world, BlockPos pos, CallbackInfo ci) {
		if (AnchorThrottle.shouldDefer(world, pos)) {
			AnchorThrottle.enqueue(world, pos, () -> this.explode(state, world, pos));
			ci.cancel();
		}
	}
}
