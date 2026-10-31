package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.keyhole.KeyholeCredits;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DoorBlock.class)
public class DoorOpeningMixin {

  @Inject(method = "setOpen", at = @At("HEAD"), cancellable = true)
  private void moreDoors$refuseOpeningALockedDoor(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open,
      final CallbackInfo info) {
    if (open && moreDoors$refusesToOpen(world, pos)) {
      info.cancel();
    }
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"))
  private boolean moreDoors$powerALockedDoorWithoutOpeningIt(
      final World world,
      final BlockPos pos,
      final BlockState powered,
      final int flags,
      final Operation<Boolean> original) {
    if (moreDoors$wouldOpen(world, pos, powered.get(DoorBlock.OPEN))) {
      return original.call(world, pos, powered.with(DoorBlock.OPEN, false), flags);
    }
    return original.call(world, pos, powered, flags);
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/DoorBlock;playOpenCloseSound(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)V"))
  private void moreDoors$keepALockedDoorQuiet(
      final DoorBlock door,
      final Entity entity,
      final World world,
      final BlockPos pos,
      final boolean open,
      final Operation<Void> original) {
    if (!moreDoors$wouldOpen(world, pos, open)) {
      original.call(door, entity, world, pos, open);
    }
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/World;emitGameEvent(Lnet/minecraft/entity/Entity;Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/util/math/BlockPos;)V"))
  private void moreDoors$announceNoOpeningThatDidNotHappen(
      final World world,
      final Entity entity,
      final RegistryEntry<GameEvent> event,
      final BlockPos pos,
      final Operation<Void> original) {
    final boolean refused = moreDoors$wouldOpen(world, pos, event == GameEvent.BLOCK_OPEN);
    if (!refused && event == GameEvent.BLOCK_OPEN && world instanceof ServerWorld server) {
      KeyholeCredits.shared().doorOpened(server, pos);
    }
    if (!refused && !SilentDoors.isSilent((DoorBlock) (Object) this)) {
      original.call(world, entity, event, pos);
    }
  }

  @WrapOperation(
      method = "setOpen",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/World;emitGameEvent(Lnet/minecraft/entity/Entity;Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/util/math/BlockPos;)V"))
  private void moreDoors$keepASilentDoorStill(
      final World world,
      final Entity entity,
      final RegistryEntry<GameEvent> event,
      final BlockPos pos,
      final Operation<Void> original) {
    if (!SilentDoors.isSilent((DoorBlock) (Object) this)) {
      original.call(world, entity, event, pos);
    }
  }

  private static boolean moreDoors$wouldOpen(
      final World world, final BlockPos pos, final boolean opening) {
    return opening
        && !world.getBlockState(pos).get(DoorBlock.OPEN)
        && moreDoors$refusesToOpen(world, pos);
  }

  private static boolean moreDoors$refusesToOpen(final World world, final BlockPos pos) {
    return world instanceof ServerWorld serverWorld
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos);
  }
}
