package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.config.VaultConfig;
import java.util.List;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.world.gen.structure.Structure;

public final class VaultLocate {

  private VaultLocate() {}

  public static RegistryEntryList<Structure> searchable(
      final RegistryEntryList<Structure> structures, final VaultConfig config) {
    final List<RegistryEntry<Structure>> kept =
        structures.stream().filter(entry -> canBeFound(entry.value(), config)).toList();
    return kept.size() == structures.size() ? structures : RegistryEntryList.of(kept);
  }

  static boolean canBeFound(final Structure structure, final VaultConfig config) {
    return !(structure instanceof VaultStructure vault) || vault.vault().value().generates(config);
  }
}
