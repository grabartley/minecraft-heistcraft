package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.TreasuryLayout.POOL;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.TreasuryLayout.RUIN;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import com.grahambartley.heistcraft.tools.structures.world.Pools;

public final class BlackTreasury implements Vault {

  public static final int BRIDGE_GROUND = Bridge.DECK - 2;

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String v : new String[] {"a", "b"}) {
      pools.add(POOL + "bridge", Bridge.build(v), 1, RUIN);
      pools.add(POOL + "landing", Landing.build(v), 1, RUIN);
      pools.add(POOL + "vault_room", Jacket.wrap(VaultRoom.build(v), TreasuryStone::at), 1);
      pools.add(POOL + "vault_keel", VaultKeel.build(v), 1, RUIN);
      pools.add(POOL + "vault_roof", VaultRoof.build(v), 1, RUIN);
      pools.add(POOL + "skin_side", SkinSide.build(v), 1, RUIN);
      pools.add(POOL + "skin_end", SkinEnd.build(v), 1, RUIN);
      pools.add(POOL + "gatehouse", Gatehouse.build(v), 1, RUIN);
    }
    return pools;
  }
}
