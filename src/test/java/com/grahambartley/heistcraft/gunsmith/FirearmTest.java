package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.data.Feed;
import com.grahambartley.shared.guns.data.FireAction;
import com.grahambartley.shared.guns.data.GunSpec;
import com.grahambartley.shared.guns.data.GunStat;
import com.grahambartley.shared.guns.data.GunStats;
import com.grahambartley.shared.guns.data.Hands;
import com.grahambartley.shared.guns.data.ItemMatch;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class FirearmTest {

  private static final Path GUNS = Path.of("src/main/resources/data/heistcraft/guns");

  private static GunSpec spec(final Firearm gun) throws IOException {
    final String json = Files.readString(GUNS.resolve(gun.id() + ".json"), StandardCharsets.UTF_8);
    return GunSpec.CODEC
        .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
        .getOrThrow(message -> new AssertionError(gun.id() + ": " + message));
  }

  @Test
  @DisplayName("every shipped gun file is one of the firearms, and every firearm ships a file")
  void filesMatchFirearms() throws IOException {
    try (Stream<Path> files = Files.list(GUNS)) {
      final Set<String> shipped =
          files
              .map(path -> path.getFileName().toString().replace(".json", ""))
              .collect(Collectors.toSet());
      assertEquals(
          Stream.of(Firearm.values()).map(Firearm::id).collect(Collectors.toSet()), shipped);
    }
  }

  @ParameterizedTest
  @CsvSource({
    "SERVICE_PISTOL, ONE, SEMI, MAGAZINE, 6, 4, 24, 48, 1, 5, 2, 24, 32, 48, 600",
    "POCKET_PISTOL, ONE, SEMI, BY_HAND, 7, 6, 10, 24, 2, 6, 3, 20, 0, 40, 300",
    "REVOLVER, ONE, SEMI, BY_HAND, 10, 10, 28, 56, 0.5, 5, 6, 12, 0, 56, 800",
    "PUMP_SHOTGUN, TWO, PUMP, BY_HAND, 2.5, 16, 6, 20, 0, 4, 8, 14, 0, 64, 500",
    "SUBMACHINE_GUN, TWO, AUTOMATIC, MAGAZINE, 3, 2, 16, 32, 3, 8, 1, 36, 48, 56, 900",
    "CARBINE, TWO, BURST, MAGAZINE, 8, 8, 40, 80, 0.5, 4, 2, 40, 52, 64, 900",
    "MARKSMAN_RIFLE, TWO, BOLT, MAGAZINE, 18, 30, 96, 192, 0.1, 6, 10, 50, 64, 80, 500"
  })
  @DisplayName("each gun file carries the PRD's stats for that gun")
  void matchesThePrd(
      final Firearm gun,
      final Hands hands,
      final FireAction action,
      final Feed feed,
      final double damage,
      final double interval,
      final double trueRange,
      final double spentRange,
      final double steady,
      final double moving,
      final double recoil,
      final double reload,
      final double emptyReload,
      final double heardAt,
      final int durability)
      throws IOException {
    final GunSpec spec = spec(gun);
    final GunStats stats = spec.stats();
    assertEquals(hands, spec.hands());
    assertEquals(action, spec.action());
    assertEquals(feed, spec.feed());
    assertEquals(damage, stats.get(GunStat.DAMAGE));
    assertEquals(interval, stats.get(GunStat.FIRE_INTERVAL));
    assertEquals(trueRange, stats.get(GunStat.TRUE_RANGE));
    assertEquals(spentRange, stats.get(GunStat.SPENT_RANGE));
    assertEquals(steady, stats.get(GunStat.AIMED_SPREAD));
    assertEquals(steady, stats.get(GunStat.HIP_SPREAD));
    assertEquals(moving, stats.get(GunStat.MOVING_SPREAD));
    assertEquals(recoil, stats.get(GunStat.RECOIL));
    assertEquals(reload, stats.get(GunStat.RELOAD_TICKS));
    if (feed == Feed.MAGAZINE) {
      assertEquals(emptyReload, stats.get(GunStat.EMPTY_RELOAD_TICKS));
    }
    assertEquals(heardAt, stats.get(GunStat.HEARD_AT));
    assertEquals(durability, gun.durability());
  }

  @ParameterizedTest
  @CsvSource({"POCKET_PISTOL, 2", "REVOLVER, 6", "PUMP_SHOTGUN, 6"})
  @DisplayName("hand-fed guns hold the PRD's round count, one of them in the chamber")
  void handFedCapacity(final Firearm gun, final int rounds) throws IOException {
    assertEquals(rounds, spec(gun).stats().integer(GunStat.CAPACITY) + 1);
  }

  @ParameterizedTest
  @CsvSource({"SERVICE_PISTOL, 12", "SUBMACHINE_GUN, 30", "CARBINE, 20", "MARKSMAN_RIFLE, 5"})
  @DisplayName("magazine guns name their own magazine, sized as the PRD says")
  void magazines(final Firearm gun, final int capacity) throws IOException {
    assertEquals(capacity, gun.magazineCapacity());
    assertEquals(
        "heistcraft:" + gun.magazineId().orElseThrow(),
        spec(gun).magazines().orElseThrow().asString());
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName(
      "each gun takes its own kind of round, by tag, and only magazine guns have a magazine")
  void ammo(final Firearm gun) throws IOException {
    final GunSpec spec = spec(gun);
    assertEquals("#" + gun.rounds().tag().id(), spec.ammo().asString());
    assertEquals(spec.feed() == Feed.MAGAZINE, gun.magazineId().isPresent());
  }

  @Test
  @DisplayName("the shotgun fires 8 pellets at 6 blocks a tick in an 8 degree cone, 12 moving")
  void shotgunPellets() throws IOException {
    final GunStats stats = spec(Firearm.PUMP_SHOTGUN).stats();
    assertEquals(8, stats.get(GunStat.PELLETS));
    assertEquals(6, stats.get(GunStat.SPEED));
    assertEquals(8, stats.get(GunStat.CONE) + stats.get(GunStat.HIP_SPREAD));
    assertEquals(12, stats.get(GunStat.CONE) + stats.get(GunStat.MOVING_SPREAD));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName(
      "spread settles after 10 ticks still, stays wide 20 ticks after a hit, and recoil settles over 6")
  void settles(final Firearm gun) throws IOException {
    final GunStats stats = spec(gun).stats();
    assertEquals(10.0, stats.get(GunStat.SETTLE_TICKS));
    assertEquals(20.0, stats.get(GunStat.SHAKEN_TICKS));
    assertEquals(6.0, stats.get(GunStat.RECOIL_SETTLE_TICKS));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("a head shot deals 1.5 times damage, or 2 times from the marksman rifle")
  void headDamage(final Firearm gun) throws IOException {
    final double expected = gun == Firearm.MARKSMAN_RIFLE ? 2.0 : 1.5;
    assertEquals(expected, spec(gun).stats().get(GunStat.HEAD_DAMAGE));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every gun is mended with iron ingots")
  void mendedWithIron(final Firearm gun) throws IOException {
    assertEquals(Optional.of("minecraft:iron_ingot"), spec(gun).repair().map(ItemMatch::asString));
  }

  @Test
  @DisplayName("the carbine fires bursts of 3, 2 ticks apart")
  void carbineBurst() throws IOException {
    final GunStats stats = spec(Firearm.CARBINE).stats();
    assertEquals(3, stats.get(GunStat.BURST_SHOTS));
    assertEquals(2, stats.get(GunStat.BURST_GAP));
  }

  @Test
  @DisplayName("the revolver takes the speedloader and loads with it in 1.5 seconds")
  void revolverSpeedloader() throws IOException {
    final GunSpec spec = spec(Firearm.REVOLVER);
    assertEquals(
        Optional.of("heistcraft:speedloader"), spec.speedloader().map(ItemMatch::asString));
    assertEquals(30, spec.stats().get(GunStat.SPEEDLOADER_RELOAD_TICKS));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("shots fly at 12 blocks a tick from rifles, 8 from pistols, and fall 0.01 a tick")
  void shotSpeed(final Firearm gun) throws IOException {
    final GunStats stats = spec(gun).stats();
    final double expected =
        switch (gun) {
          case CARBINE, MARKSMAN_RIFLE -> 12;
          case PUMP_SHOTGUN -> 6;
          default -> 8;
        };
    assertEquals(expected, stats.get(GunStat.SPEED));
    assertEquals(0.01, stats.get(GunStat.GRAVITY));
    assertEquals(1.15, stats.get(GunStat.ZOOM));
  }

  @ParameterizedTest
  @CsvSource({
    "SERVICE_PISTOL, muzzle optic underbarrel magazine stock finish",
    "POCKET_PISTOL, finish",
    "REVOLVER, optic barrel finish",
    "PUMP_SHOTGUN, muzzle optic underbarrel barrel stock finish",
    "SUBMACHINE_GUN, muzzle optic underbarrel magazine stock finish",
    "CARBINE, muzzle optic underbarrel magazine barrel stock finish",
    "MARKSMAN_RIFLE, muzzle optic magazine barrel stock finish"
  })
  @DisplayName("each gun has the mod slots of the mods that fit it in the PRD table")
  void modSlotsMatchThePrd(final Firearm gun, final String slots) throws IOException {
    assertEquals(Set.of(slots.split(" ")), spec(gun).modSlots().keySet());
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every mod slot a gun lists is one the bench can show")
  void modSlotsAreKnown(final Firearm gun) throws IOException {
    assertTrue(GunModSlots.ALL.containsAll(spec(gun).modSlots().keySet()));
    assertTrue(spec(gun).modSlots().containsKey(GunModSlots.FINISH));
  }
}
