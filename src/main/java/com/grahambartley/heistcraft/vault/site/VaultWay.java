package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;

public enum VaultWay implements StringIdentifiable {
  MAIN("main", VaultFixture.MAIN_WAY),
  ROOF_HATCH("roof_hatch", VaultFixture.ROOF_HATCH_WAY),
  COAL_CELLAR("coal_cellar", VaultFixture.COAL_CELLAR_WAY),
  SEA_DOOR("sea_door", VaultFixture.SEA_DOOR_WAY),
  VENT("vent", VaultFixture.VENT_WAY);

  public static final int REACH = 4;
  public static final double SIGHT_HEIGHT = 1.5;

  public static final Codec<VaultWay> CODEC = StringIdentifiable.createCodec(VaultWay::values);

  private final String id;
  private final VaultFixture marker;

  VaultWay(final String id, final VaultFixture marker) {
    this.id = id;
    this.marker = marker;
  }

  public static List<VaultWay> into(final VaultSite site) {
    return Arrays.stream(values()).filter(way -> !way.marks(site).isEmpty()).toList();
  }

  public VaultFixture marker() {
    return marker;
  }

  public List<BlockPos> marks(final VaultSite site) {
    final List<BlockPos> marked = site.fixtures(marker);
    return this == MAIN
        ? Stream.concat(Stream.of(site.entrance()), marked.stream()).toList()
        : marked;
  }

  @Override
  public String asString() {
    return id;
  }
}
