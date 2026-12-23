package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum VaultFixture implements StringIdentifiable {
  BELL("bell"),
  BELL_PULL("bell_pull"),
  LAMP("lamp"),
  SHUTTER("shutter"),
  DEPOSIT_BOX("deposit_box"),
  RESCUE_BOX("rescue_box"),
  SEALED_DOOR("sealed_door"),
  ENTRANCE("entrance"),
  ROUTE("route"),
  TURNKEY_POST("turnkey_post"),
  BELLRINGER_POST("bellringer_post"),
  CLERK_POST("clerk_post"),
  BAILIFF_POST("bailiff_post"),
  BARRACKS("barracks"),
  FLUID_SOURCE("fluid_source"),
  DROP_FLOOR("drop_floor"),
  BOSS_POST("boss_post"),
  WARDEN_POST("warden_post"),
  CAGE("cage"),
  WAY_OUT("way_out"),
  CHAIN("chain"),
  CATALYST("catalyst"),
  DROWNED_POST("drowned_post"),
  LOCKER("locker"),
  CREW_BOX("crew_box"),
  TWIN_KEYHOLE("twin_keyhole"),
  MAIN_WAY("main_way"),
  ROOF_HATCH_WAY("roof_hatch_way"),
  COAL_CELLAR_WAY("coal_cellar_way"),
  SEA_DOOR_WAY("sea_door_way"),
  VENT_WAY("vent_way");

  public static final Codec<VaultFixture> CODEC =
      StringIdentifiable.createCodec(VaultFixture::values);

  private final String id;

  VaultFixture(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }
}
