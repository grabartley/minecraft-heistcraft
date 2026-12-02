package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import java.util.List;

public final class DeepReserve implements Vault {

  static final List<String> VARIANTS = List.of("a", "b");
  static final String POOLS = NAMESPACE + "vault/deep_reserve/";
  static final String WEATHERED = NAMESPACE + "vault/weathered_masonry";
  static final String CREEP = NAMESPACE + "vault/sculk_creep";

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String v : VARIANTS) {
      pools.add(
          POOLS + "shaft_upper",
          ReserveShaft.build("upper", "vault/deep_reserve/shaft_mid", v),
          1,
          WEATHERED);
      pools.add(
          POOLS + "shaft_mid",
          ReserveShaft.build("mid", "vault/deep_reserve/shaft_lower", v),
          1,
          WEATHERED);
      pools.add(
          POOLS + "shaft_lower",
          ReserveShaft.build("lower", "vault/deep_reserve/gallery", v),
          1,
          CREEP);
      pools.add(POOLS + "gallery", ReserveGallery.build(v), 1, CREEP);
      pools.add(POOLS + "side_room", ReserveSideRoom.build(v), 1);
      pools.add(
          POOLS + "vault_room",
          Jacket.wrap(ReserveVaultRoom.build(v), "deepslate_bricks"),
          1,
          WEATHERED);
      pools.add(POOLS + "head", ReserveHead.build(v), 1);
    }
    return pools;
  }
}
