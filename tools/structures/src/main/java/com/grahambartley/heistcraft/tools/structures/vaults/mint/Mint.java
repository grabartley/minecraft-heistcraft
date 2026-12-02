package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import java.util.List;

public final class Mint implements Vault {

  static final List<String> VARIANTS = List.of("a", "b");
  static final String POOLS = NAMESPACE + "vault/mint/";
  static final String WEATHER = NAMESPACE + "vault/sooted_masonry";

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String v : VARIANTS) {
      pools.add(POOLS + "vent", MintVent.build(v), 1, WEATHER);
      pools.add(POOLS + "foundry", Foundry.build(v), 1, WEATHER);
      pools.add(POOLS + "adit", MintAdit.adit(v, 0), 1);
      pools.add(POOLS + "adit_far", MintAdit.adit(v, 1), 1);
      pools.add(POOLS + "adit_far_far", MintAdit.adit(v, 2), 1);
      pools.add(POOLS + "adit_end", MintAdit.mouth(v), 1);
      pools.add(
          POOLS + "vault_room",
          Jacket.wrap(MintVaultRoom.build(v), "deepslate_bricks"),
          1,
          WEATHER);
      pools.add(POOLS + "reservoir", MintReservoir.build(v), 1);
      pools.add(POOLS + "head", MintHead.build(v), 1, WEATHER);
    }
    return pools;
  }
}
