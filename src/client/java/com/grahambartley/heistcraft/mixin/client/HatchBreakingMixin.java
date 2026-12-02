package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.render.HatchBreaking;
import com.grahambartley.heistcraft.hatch.HatchBlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.SortedSet;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldRenderer.class)
public abstract class HatchBreakingMixin {

  @Shadow private ClientWorld world;

  @WrapOperation(
      method = "render",
      at =
          @At(
              value = "INVOKE",
              target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;get(J)Ljava/lang/Object;"))
  private Object heistCraft$crackAHatchFromAnyCell(
      final Long2ObjectMap<SortedSet<BlockBreakingInfo>> progress,
      final long entityPos,
      final Operation<Object> original) {
    if (!progress.isEmpty()
        && world.getBlockEntity(BlockPos.fromLong(entityPos)) instanceof HatchBlockEntity hatch
        && hatch.structure().isPresent()) {
      return HatchBreaking.deepestAmong(hatch.structure().get().reservedPositions(), progress)
          .orElse(null);
    }
    return original.call(progress, entityPos);
  }
}
