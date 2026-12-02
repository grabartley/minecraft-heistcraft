package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PersistentProjectileEntity.class)
public class PortcullisProjectileMixin {

  @WrapOperation(
      method = "tick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/BlockState;getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/shape/VoxelShape;"))
  private VoxelShape heistCraft$flyOnThroughAPortcullis(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final Operation<VoxelShape> original) {
    return state.getBlock() instanceof PortcullisDoorBlock
        ? state.getCollisionShape(world, pos, ShapeContext.of((Entity) (Object) this))
        : original.call(state, world, pos);
  }
}
