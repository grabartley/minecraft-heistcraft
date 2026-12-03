package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.world.VaultLocate;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChunkGenerator.class)
public abstract class VaultLocateMixin {

  @ModifyVariable(
      method =
          "locateStructure(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/registry/entry/RegistryEntryList;Lnet/minecraft/util/math/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;",
      at = @At("HEAD"),
      argsOnly = true)
  private RegistryEntryList<Structure> heistCraft$skipVaultsThatCannotGenerate(
      final RegistryEntryList<Structure> structures) {
    return VaultLocate.searchable(structures, ServerConfigHolder.current().vaults());
  }
}
