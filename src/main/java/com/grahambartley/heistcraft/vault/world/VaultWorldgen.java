package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.roll.RolledSpotsProcessor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.chunk.placement.StructurePlacementType;
import net.minecraft.world.gen.structure.StructureType;

public final class VaultWorldgen {

  private static StructureType<VaultStructure> structureType;
  private static StructurePlacementType<VaultPlacement> placementType;
  private static StructurePieceType stepsType;
  private static StructurePieceType basinType;

  private VaultWorldgen() {}

  public static synchronized void register() {
    if (structureType != null) {
      return;
    }
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, "vault");
    structureType = Registry.register(Registries.STRUCTURE_TYPE, id, () -> VaultStructure.CODEC);
    placementType =
        Registry.register(Registries.STRUCTURE_PLACEMENT, id, () -> VaultPlacement.CODEC);
    stepsType =
        Registry.register(
            Registries.STRUCTURE_PIECE,
            Identifier.of(HeistCraft.MOD_ID, "vault_steps"),
            (StructurePieceType) VaultSteps::new);
    basinType =
        Registry.register(
            Registries.STRUCTURE_PIECE,
            Identifier.of(HeistCraft.MOD_ID, "vault_basin"),
            (StructurePieceType) VaultBasin::new);
    RolledSpotsProcessor.register();
  }

  public static StructureType<VaultStructure> structureType() {
    return structureType;
  }

  public static StructurePlacementType<VaultPlacement> placementType() {
    return placementType;
  }

  public static StructurePieceType stepsType() {
    return stepsType;
  }

  public static StructurePieceType basinType() {
    return basinType;
  }
}
