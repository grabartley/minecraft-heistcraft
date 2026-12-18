package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.world.VaultFeatureGuard;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.feature.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkGenerator.class)
public abstract class VaultFeatureGuardMixin {

  @WrapMethod(method = "generateFeatures")
  private void heistCraft$guardVaults(
      final StructureWorldAccess world,
      final Chunk chunk,
      final StructureAccessor structures,
      final Operation<Void> original) {
    VaultFeatureGuard.decorate(world, () -> original.call(world, chunk, structures));
  }

  @WrapOperation(
      method = "generateFeatures",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/gen/feature/PlacedFeature;generate(Lnet/minecraft/world/StructureWorldAccess;Lnet/minecraft/world/gen/chunk/ChunkGenerator;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/BlockPos;)Z"))
  private boolean heistCraft$keepOutOfVaults(
      final PlacedFeature feature,
      final StructureWorldAccess world,
      final ChunkGenerator generator,
      final Random random,
      final BlockPos origin,
      final Operation<Boolean> original,
      @Local(ordinal = 2) final int step) {
    return VaultFeatureGuard.place(
        step, () -> original.call(feature, world, generator, random, origin));
  }
}
