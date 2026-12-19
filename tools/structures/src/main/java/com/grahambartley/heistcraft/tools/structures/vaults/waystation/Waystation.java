package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import com.grahambartley.heistcraft.tools.structures.world.RoomSocket;
import java.util.List;

public final class Waystation implements Vault {

  static final String WEATHER = NAMESPACE + "vault/weathered_masonry";
  static final String WORN_ROAD = NAMESPACE + "vault/worn_road";
  static final String TERRAIN = "terrain_matching";
  static final List<String> VARIANTS = List.of("a", "b");

  @Override
  public Pools build() {
    final Pools pools = new Pools();
    for (final String variant : VARIANTS) {
      pools.add(Road.POOL, Road.straight(variant), 3, WORN_ROAD, TERRAIN);
    }
    pools.add(Road.POOL, Road.end(), 2, WORN_ROAD, TERRAIN);
    for (final String variant : VARIANTS) {
      pools.add(NAMESPACE + "vault/waystation/cellar", Cellar.build(variant), 1, WEATHER);
    }
    for (final String variant : VARIANTS) {
      pools.add(NAMESPACE + "vault/waystation/vault_stair", VaultStair.build(variant), 1, WEATHER);
    }
    for (final String variant : VARIANTS) {
      pools.add(NAMESPACE + "vault/waystation/vault_hall", VaultHall.build(variant), 1, WEATHER);
    }
    for (final RoomSocket socket : List.of(VaultHall.END, VaultHall.SIDE)) {
      for (final String variant : VARIANTS) {
        final String path = socket.path("vault_room_" + variant);
        pools.add(socket.pool(), WaystationRooms.jacketedVault(path, variant), 1, WEATHER);
      }
      for (final String room : WaystationRooms.ROOMS) {
        pools.add(socket.pool(), WaystationRooms.build(socket.path(room), room), 1, WEATHER);
      }
    }
    for (final String biome : WaystationPalette.BIOMES.keySet()) {
      for (final String variant : VARIANTS) {
        pools.add(
            NAMESPACE + "vault/waystation/" + biome + "/cabin",
            Cabin.build(biome, variant),
            1,
            WEATHER);
      }
    }
    return pools;
  }
}
