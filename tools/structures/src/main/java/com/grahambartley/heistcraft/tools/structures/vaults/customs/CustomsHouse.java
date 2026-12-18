package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import java.util.List;

public final class CustomsHouse implements Vault {

  public static final int HALL_FLOOR = Stairwell.PLINTH + 2;

  static final List<String> VARIANTS = List.of("a", "b");
  static final String POOLS = NAMESPACE + "vault/customs_house/";
  static final String TIDE = NAMESPACE + "vault/tidewashed";

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String v : VARIANTS) {
      pools.add(POOLS + "pier", Pier.build(v), 1, NAMESPACE + "vault/salt_worn_timber");
      pools.add(POOLS + "stairwell", Stairwell.finished(v), 1, TIDE);
      pools.add(POOLS + "tunnel", CustomsTunnel.build(v), 1, TIDE);
      pools.add(
          POOLS + "vault_room", Jacket.wrap(CustomsVaultRoom.build(v), "stone_bricks"), 1, TIDE);
    }
    for (final String group : CustomsPalette.GROUPS.keySet()) {
      for (final String v : VARIANTS) {
        pools.add(POOLS + group + "/hall", CustomsHall.build(group, v), 1, TIDE);
      }
    }
    return pools;
  }
}
