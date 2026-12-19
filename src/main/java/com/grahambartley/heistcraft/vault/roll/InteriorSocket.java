package com.grahambartley.heistcraft.vault.roll;

import java.util.List;
import java.util.stream.IntStream;

public record InteriorSocket(String pool, String group, List<RoomVariant> variants) {

  public InteriorSocket {
    variants = List.copyOf(variants);
  }

  public boolean holdsVaultRoom() {
    return variants.stream().anyMatch(RoomVariant::vaultRoom);
  }

  List<Integer> variantsWhere(final boolean vaultRoom) {
    return IntStream.range(0, variants.size())
        .filter(index -> variants.get(index).vaultRoom() == vaultRoom)
        .boxed()
        .toList();
  }
}
