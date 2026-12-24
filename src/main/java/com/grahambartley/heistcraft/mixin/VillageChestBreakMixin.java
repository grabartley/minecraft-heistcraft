package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.ChestHandling;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class VillageChestBreakMixin {

  @Shadow @Final protected ServerPlayerEntity player;

  @WrapMethod(method = "tryBreakBlock")
  private boolean heistCraft$noticeABrokenChest(
      final BlockPos pos, final Operation<Boolean> original) {
    return ChestHandling.handle(player, pos, () -> original.call(pos));
  }

  @WrapMethod(method = "interactBlock")
  private ActionResult heistCraft$noticeAChestCarriedOff(
      final ServerPlayerEntity user,
      final World world,
      final ItemStack stack,
      final Hand hand,
      final BlockHitResult hit,
      final Operation<ActionResult> original) {
    return ChestHandling.handle(
        user, hit.getBlockPos(), () -> original.call(user, world, stack, hand, hit));
  }
}
