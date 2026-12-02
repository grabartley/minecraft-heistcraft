package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.door.DoorPathing;
import com.grahambartley.heistcraft.pet.PetPassage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.PathContext;
import net.minecraft.entity.ai.pathing.PathNodeMaker;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LandPathNodeMaker.class)
public abstract class PetDoorPathMixin extends PathNodeMaker {

  @WrapOperation(
      method = "getCollidingNodeTypes",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/ai/pathing/LandPathNodeMaker;getDefaultNodeType(Lnet/minecraft/entity/ai/pathing/PathContext;III)Lnet/minecraft/entity/ai/pathing/PathNodeType;"))
  private PathNodeType heistCraft$walkAPetThroughItsFlap(
      final LandPathNodeMaker maker,
      final PathContext context,
      final int x,
      final int y,
      final int z,
      final Operation<PathNodeType> original) {
    final PathNodeType type = original.call(maker, context, x, y, z);
    if (type != PathNodeType.DOOR_WOOD_CLOSED || entity == null) {
      return type;
    }
    final BlockPos pos = new BlockPos(x, y, z);
    final BlockState state = context.getBlockState(pos);
    return PetPassage.passes(state, entity, pos)
        ? PathNodeType.WALKABLE_DOOR
        : DoorPathing.nodeFor(state, type);
  }
}
