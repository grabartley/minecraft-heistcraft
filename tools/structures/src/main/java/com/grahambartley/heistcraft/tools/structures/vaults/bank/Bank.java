package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import java.util.List;

public final class Bank implements Vault {

  static final List<String> VARIANTS = List.of("a", "b");
  static final String POOLS = NAMESPACE + "vault/bank/";
  static final String WEATHERED = NAMESPACE + "vault/weathered_masonry";
  static final List<BankLevel.Spec> LEVELS =
      List.of(
          new BankLevel.Spec("gold", 1, 2, 3, "vault/bank/level_iron"),
          new BankLevel.Spec("iron", 2, 3, 4, "vault/bank/level_diamond"),
          new BankLevel.Spec("diamond", 3, 5, 5, null));

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String v : VARIANTS) {
      for (final BankLevel.Spec spec : LEVELS) {
        pools.add(POOLS + "level_" + spec.metal(), BankLevel.build(spec, v), 1, WEATHERED);
        pools.add(
            POOLS + "vault_room_" + spec.metal(),
            Jacket.wrap(
                BankVaultRoom.build(spec.metal(), v, spec.doorWidth(), spec.doorHeight()),
                "stone_bricks"),
            1,
            WEATHERED);
      }
      pools.add(POOLS + "coal_cellar", CoalCellar.build(v), 1, WEATHERED);
      pools.add(POOLS + "coal_ramp", CoalRamp.build(v), 1, WEATHERED);
      pools.add(POOLS + "cistern", Cistern.build(v), 1);
    }
    for (final String biome : BankPalette.BIOMES.keySet()) {
      for (final String v : VARIANTS) {
        pools.add(POOLS + biome + "/hall", BankHall.build(biome, v), 1);
      }
    }
    return pools;
  }
}
