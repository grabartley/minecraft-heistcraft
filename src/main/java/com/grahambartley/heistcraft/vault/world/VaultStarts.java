package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Map;
import java.util.Optional;
import net.minecraft.structure.StructureStart;
import net.minecraft.world.chunk.Chunk;

final class VaultStarts {

  private VaultStarts() {}

  static Optional<StructureStart> in(final Chunk home, final VaultSite site) {
    return home.getStructureStarts().entrySet().stream()
        .filter(entry -> entry.getKey() instanceof VaultStructure)
        .map(Map.Entry::getValue)
        .filter(start -> start.hasChildren() && start.getPos().toLong() == site.key())
        .findFirst();
  }
}
