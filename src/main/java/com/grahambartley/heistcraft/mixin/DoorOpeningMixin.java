package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.door.DoorOperationGates;
import com.grahambartley.heistcraft.door.SilentDoors;
import com.grahambartley.heistcraft.keyhole.KeyholeCredits;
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
  private void heistCraft$refuseOpeningALockedDoor(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open,
      final CallbackInfo info) {
    if (open && heistCraft$refusesToOpen(world, pos)) {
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
  private boolean heistCraft$powerALockedDoorWithoutOpeningIt(
      final World world,
      final BlockPos pos,
      final BlockState powered,
      final int flags,
      final Operation<Boolean> original) {
    if (heistCraft$wouldOpen(world, pos, powered.get(DoorBlock.OPEN))) {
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
  private void heistCraft$keepALockedDoorQuiet(
      final DoorBlock door,
      final Entity entity,
      final World world,
      final BlockPos pos,
      final boolean open,
      final Operation<Void> original) {
    if (!heistCraft$wouldOpen(world, pos, open)) {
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
  private void heistCraft$announceNoOpeningThatDidNotHappen(
      final World world,
      final Entity entity,
      final RegistryEntry<GameEvent> event,
      final BlockPos pos,
      final Operation<Void> original) {
    final boolean refused = heistCraft$wouldOpen(world, pos, event == GameEvent.BLOCK_OPEN);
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
  private void heistCraft$keepASilentDoorStill(
      final World world,
      final Entity entity,
      final RegistryEntry<GameEvent> event,
      final BlockPos pos,
      final Operation<Void> original) {
    if (!SilentDoors.isSilent((DoorBlock) (Object) this)) {
      original.call(world, entity, event, pos);
    }
  }

  private static boolean heistCraft$wouldOpen(
      final World world, final BlockPos pos, final boolean opening) {
    return opening
        && !world.getBlockState(pos).get(DoorBlock.OPEN)
        && heistCraft$refusesToOpen(world, pos);
  }

  private static boolean heistCraft$refusesToOpen(final World world, final BlockPos pos) {
    return world instanceof ServerWorld serverWorld
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos);
  }
}
