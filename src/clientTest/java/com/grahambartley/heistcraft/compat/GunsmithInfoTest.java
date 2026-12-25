package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Round;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GunsmithInfoTest {

  @ParameterizedTest
  @EnumSource(GunPart.class)
  @DisplayName("crafted parts point to the bench, rare parts say they cannot be crafted")
  void parts(final GunPart part) {
    assertEquals(
        List.of(part.crafted() ? GunsmithInfo.PART_KEY : GunsmithInfo.RARE_PART_KEY),
        GunsmithInfo.keysFor(part));
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("a weapon mod says what it does, how it is fitted, and where it comes from")
  void mods(final GunMod mod) {
    final String source =
        mod == GunMod.WORN_SUPPRESSOR
            ? "heistcraft.info.gun_mod.worn"
            : mod.crafted() ? "heistcraft.info.gun_mod.bench" : "heistcraft.info.gun_mod.rare";
    assertEquals(
        List.of("heistcraft.hint." + mod.id(), "heistcraft.info.gun_mod", source),
        GunsmithInfo.keysFor(mod));
  }

  @ParameterizedTest
  @EnumSource(
      value = Firearm.class,
      names = {
        "SERVICE_PISTOL",
        "POCKET_PISTOL",
        "REVOLVER",
        "PUMP_SHOTGUN",
        "SUBMACHINE_GUN",
        "CARBINE",
        "MARKSMAN_RIFLE"
      })
  @DisplayName("an ordinary gun says how it is built and fed")
  void guns(final Firearm gun) {
    assertEquals(
        List.of(GunsmithInfo.GUN_KEY, GunsmithInfo.GUN_FEED_KEY), GunsmithInfo.keysFor(gun));
  }

  @ParameterizedTest
  @CsvSource({
    "TRANQUILLISER_PISTOL, heistcraft.info.dart_gun",
    "REDSTONE_JAMMER, heistcraft.info.redstone_jammer",
    "NET_LAUNCHER, heistcraft.info.net_launcher",
    "HARPOON_GUN, heistcraft.info.harpoon_gun",
    "PAINT_MARKER, heistcraft.info.paint_marker",
    "FLARE_GUN, heistcraft.info.flare_gun",
    "GAS_LAUNCHER, heistcraft.info.gas_launcher"
  })
  @DisplayName("a utility gun first says what it does")
  void utilityGuns(final Firearm gun, final String key) {
    assertEquals(
        List.of(key, GunsmithInfo.GUN_KEY, GunsmithInfo.GUN_FEED_KEY), GunsmithInfo.keysFor(gun));
  }

  @Test
  @DisplayName("the Ledger Gun never claims to be built from parts")
  void ledgerGun() {
    assertEquals(
        List.of("heistcraft.info.ledger_gun", GunsmithInfo.GUN_FEED_KEY),
        GunsmithInfo.keysFor(Firearm.LEDGER_GUN));
  }

  @ParameterizedTest
  @CsvSource({
    "PISTOL, heistcraft.info.round",
    "RIFLE, heistcraft.info.round",
    "SHELL, heistcraft.info.round",
    "SLEEP_DART, heistcraft.info.round_dart",
    "JAMMER_DART, heistcraft.info.round_gadget",
    "NET, heistcraft.info.round_gadget"
  })
  @DisplayName("standard rounds, darts and gadget rounds each get their own line")
  void rounds(final Round round, final String key) {
    assertEquals(List.of(key), GunsmithInfo.keysFor(round));
  }

  @ParameterizedTest
  @CsvSource({"SILVER_PISTOL", "SILVER_RIFLE", "SILVER_SHELL"})
  @DisplayName("silver rounds add the silver line")
  void silver(final Round round) {
    assertEquals(
        List.of(GunsmithInfo.VARIANT_KEY, GunsmithInfo.SILVER_KEY), GunsmithInfo.keysFor(round));
  }

  @ParameterizedTest
  @CsvSource({
    "SUBSONIC_PISTOL, subsonic",
    "SUBSONIC_RIFLE, subsonic",
    "HOLLOW_POINT_PISTOL, hollow_point",
    "HOLLOW_POINT_RIFLE, hollow_point",
    "ARMOUR_PIERCING_RIFLE, armour_piercing",
    "RUBBER_PISTOL, rubber",
    "RUBBER_SHELL, rubber",
    "BREACHING_SHELL, breaching",
    "TRACER_RIFLE, tracer"
  })
  @DisplayName("a special round first says what it does")
  void variants(final Round round, final String effect) {
    assertEquals(
        List.of("heistcraft.info.round_variant." + effect, GunsmithInfo.VARIANT_KEY),
        GunsmithInfo.keysFor(round));
  }
}
