package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.fence.Hideouts;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.shape.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.structure.pool.StructurePoolBasedGenerator$StructurePoolGenerator")
public abstract class HideoutLimitMixin {

  @Shadow @Final private List<? super PoolStructurePiece> children;

  @ModifyExpressionValue(
      method = "generatePiece",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/structure/pool/StructurePool;getElementIndicesInRandomOrder(Lnet/minecraft/util/math/random/Random;)Ljava/util/List;"))
  private List<StructurePoolElement> heistCraft$hideoutWhenRolled(
      final List<StructurePoolElement> elements) {
    return Hideouts.placeable(elements, children);
  }

  @WrapOperation(
      method = "generatePiece",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/util/shape/VoxelShapes;matchesAnywhere(Lnet/minecraft/util/shape/VoxelShape;Lnet/minecraft/util/shape/VoxelShape;Lnet/minecraft/util/function/BooleanBiFunction;)Z"))
  private boolean heistCraft$hideoutDenIgnoresTheStreetAbove(
      final VoxelShape free,
      final VoxelShape piece,
      final BooleanBiFunction function,
      final Operation<Boolean> original,
      @Local(ordinal = 1) final StructurePoolElement candidate) {
    return original.call(free, Hideouts.spaceNeeded(candidate, piece), function);
  }
}
