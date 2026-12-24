package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.Feed;
import com.grahambartley.shared.guns.api.FireAction;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import com.grahambartley.shared.guns.api.Hands;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class FirearmTest {

  private static final Set<String> MOD_SLOTS =
      Set.of("muzzle", "optic", "underbarrel", "magazine", "barrel", "stock", "finish", "gilding");

  private static final Path GUNS = Path.of("src/main/resources/data/heistcraft/guns");
  private static final Path ASSETS = Path.of("src/main/resources/assets/heistcraft");
  private static final Path MODELS = Path.of("src/main/resources/assets/heistcraft/models/item");

  private static final Path TEXTURES = Path.of("src/main/resources/assets/heistcraft/textures");

  private static final String NO_SOUND = "minecraft:intentionally_empty";

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  private static JsonObject file(final Firearm gun) throws IOException {
    final String json = Files.readString(GUNS.resolve(gun.id() + ".json"), StandardCharsets.UTF_8);
    return JsonParser.parseString(json).getAsJsonObject();
  }

  private static JsonObject sounds(final Firearm gun) throws IOException {
    return file(gun).getAsJsonObject("sounds");
  }

  private static GunInfo info(final Firearm gun) throws IOException {
    return GunInfo.parse(Gunsmithing.id(gun.id()), file(gun))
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
    "TRANQUILLISER_PISTOL, ONE, SEMI, MUZZLE, 0, 4, 24, 48, 1, 5, 2, 30, 0, 0, 300",
    "LEDGER_GUN, ONE, SEMI, BY_HAND, 12, 10, 28, 56, 0.5, 5, 6, 12, 0, 56, 800",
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
    final GunInfo info = info(gun);
    final GunStats stats = info.stats();
    assertEquals(hands, info.hands());
    assertEquals(action, info.action());
    assertEquals(feed, info.feed());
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
  @CsvSource({
    "REDSTONE_JAMMER, ONE, MUZZLE, 1, 4, 5, 8, 200",
    "NET_LAUNCHER, TWO, MUZZLE, 1, 16, 4, 16, 200",
    "HARPOON_GUN, TWO, MUZZLE, 1, 16, 4, 16, 200",
    "PAINT_MARKER, ONE, MAGAZINE, 16, 4, 5, 8, 400",
    "FLARE_GUN, ONE, MUZZLE, 1, 4, 5, 32, 150",
    "GAS_LAUNCHER, TWO, MUZZLE, 1, 16, 4, 24, 200"
  })
  @DisplayName("a utility gun does no damage itself, reloads in 2 seconds and has the PRD's stats")
  void utilityGuns(
      final Firearm gun,
      final Hands hands,
      final Feed feed,
      final int holds,
      final double interval,
      final double moving,
      final double heardAt,
      final int durability)
      throws IOException {
    final GunInfo info = info(gun);
    final GunStats stats = info.stats();
    assertEquals(hands, info.hands());
    assertEquals(FireAction.SEMI, info.action());
    assertEquals(feed, info.feed());
    assertEquals(holds, stats.integer(GunStat.CAPACITY));
    assertEquals(0.0, stats.get(GunStat.DAMAGE));
    assertEquals(interval, stats.get(GunStat.FIRE_INTERVAL));
    assertEquals(moving, stats.get(GunStat.MOVING_SPREAD));
    assertEquals(40.0, stats.get(GunStat.RELOAD_TICKS));
    assertEquals(heardAt, stats.get(GunStat.HEARD_AT));
    assertEquals(durability, gun.durability());
  }

  @ParameterizedTest
  @CsvSource({
    "REDSTONE_JAMMER, 1, 3, 4, 1, 3, 6",
    "PAINT_MARKER, 1, 3, 4, 1, 3, 6",
    "FLARE_GUN, 1, 3, 4, 1, 3, 6",
    "NET_LAUNCHER, 0, 0, 6, 0.6, 4, 10",
    "HARPOON_GUN, 0, 0, 6, 0.6, 4, 10",
    "GAS_LAUNCHER, 0, 0, 6, 0.6, 4, 10"
  })
  @DisplayName("a utility gun aims like the service pistol, or the pump shotgun when two-handed")
  void utilityGunsAim(
      final Firearm gun,
      final double aimed,
      final double hip,
      final double aimTicks,
      final double aimedSpeed,
      final double sprintToFire,
      final double draw)
      throws IOException {
    final GunStats stats = info(gun).stats();
    assertEquals(aimed, stats.get(GunStat.AIMED_SPREAD));
    assertEquals(hip, stats.get(GunStat.HIP_SPREAD));
    assertEquals(aimTicks, stats.get(GunStat.AIM_TICKS));
    assertEquals(aimedSpeed, stats.get(GunStat.AIMED_SPEED));
    assertEquals(sprintToFire, stats.get(GunStat.SPRINT_TO_FIRE_TICKS));
    assertEquals(draw, stats.get(GunStat.DRAW_TICKS));
    assertEquals(1.25, stats.get(GunStat.ZOOM));
  }

  @Test
  @DisplayName("the Ledger Gun is a revolver in everything but its damage")
  void ledgerGunIsARevolver() throws IOException {
    final JsonObject revolver = file(Firearm.REVOLVER);
    revolver.getAsJsonObject("stats").addProperty("damage", 12);
    assertEquals(revolver, file(Firearm.LEDGER_GUN));
    assertEquals(
        List.of(Firearm.LEDGER_GUN), Stream.of(Firearm.values()).filter(Firearm::prize).toList());
  }

  @ParameterizedTest
  @CsvSource({"POCKET_PISTOL, 2", "REVOLVER, 6", "PUMP_SHOTGUN, 6"})
  @DisplayName("hand-fed guns hold the PRD's round count, one of them in the chamber")
  void handFedCapacity(final Firearm gun, final int rounds) throws IOException {
    assertEquals(rounds, info(gun).stats().integer(GunStat.CAPACITY) + 1);
  }

  @ParameterizedTest
  @CsvSource({"SERVICE_PISTOL, 12", "SUBMACHINE_GUN, 30", "CARBINE, 20", "MARKSMAN_RIFLE, 5"})
  @DisplayName("magazine-fed guns hold as many rounds as the PRD gives their magazine")
  void magazineCapacity(final Firearm gun, final int rounds) throws IOException {
    assertEquals(rounds, info(gun).stats().integer(GunStat.CAPACITY));
  }

  @Test
  @DisplayName("the tranquilliser pistol holds one dart, and no loud shot can come out of it")
  void oneQuietDart() throws IOException {
    final GunStats stats = info(Firearm.TRANQUILLISER_PISTOL).stats();
    assertEquals(1, stats.integer(GunStat.CAPACITY));
    assertEquals(1.0, stats.get(GunStat.SUPPRESSED));
    assertEquals(0.0, stats.get(GunStat.FLASH));
    assertEquals(0.0, stats.get(GunStat.SMOKE));
    assertEquals(0.0, stats.get(GunStat.SPARKS));
  }

  @Test
  @DisplayName("a dart makes no crack as it passes a player")
  void dartPassesUnheard() throws IOException {
    assertEquals(NO_SOUND, sounds(Firearm.TRANQUILLISER_PISTOL).get("near_miss").getAsString());
  }

  @ParameterizedTest
  @ValueSource(strings = {"stone", "wood", "metal", "ricochet", "glass", "dirt", "water"})
  @DisplayName("a dart that hits a block makes no bullet impact sound")
  void dartLandsUnheard(final String kind) throws IOException {
    final JsonObject impacts = sounds(Firearm.TRANQUILLISER_PISTOL).getAsJsonObject("impacts");
    assertEquals(NO_SOUND, impacts.get(kind).getAsString());
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("each gun takes its own kind of round, by tag")
  void ammo(final Firearm gun) throws IOException {
    assertEquals("#" + gun.rounds().tag().id(), file(gun).get("ammo").getAsString());
  }

  @Test
  @DisplayName("the shotgun fires 8 pellets at 6 blocks a tick in an 8 degree cone, 12 moving")
  void shotgunPellets() throws IOException {
    final GunStats stats = info(Firearm.PUMP_SHOTGUN).stats();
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
    final GunStats stats = info(gun).stats();
    assertEquals(10.0, stats.get(GunStat.SETTLE_TICKS));
    assertEquals(20.0, stats.get(GunStat.SHAKEN_TICKS));
    assertEquals(6.0, stats.get(GunStat.RECOIL_SETTLE_TICKS));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("a head shot deals 1.5 times damage, or 2 times from the marksman rifle")
  void headDamage(final Firearm gun) throws IOException {
    final double expected = gun == Firearm.MARKSMAN_RIFLE ? 2.0 : 1.5;
    assertEquals(expected, info(gun).stats().get(GunStat.HEAD_DAMAGE));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every gun is mended with iron ingots")
  void mendedWithIron(final Firearm gun) throws IOException {
    assertTrue(info(gun).repairedBy(new ItemStack(Items.IRON_INGOT)));
    assertFalse(info(gun).repairedBy(new ItemStack(Items.GOLD_INGOT)));
  }

  @Test
  @DisplayName("the carbine fires bursts of 3, 2 ticks apart")
  void carbineBurst() throws IOException {
    final GunStats stats = info(Firearm.CARBINE).stats();
    assertEquals(3, stats.get(GunStat.BURST_SHOTS));
    assertEquals(2, stats.get(GunStat.BURST_GAP));
  }

  @Test
  @DisplayName("the revolver takes the speedloader and loads with it in 1.5 seconds")
  void revolverSpeedloader() throws IOException {
    final GunInfo info = info(Firearm.REVOLVER);
    assertTrue(info.speedloadedBy(new ItemStack(Gunsmithing.speedloader())));
    assertEquals(30, info.stats().get(GunStat.SPEEDLOADER_RELOAD_TICKS));
  }

  @ParameterizedTest
  @EnumSource(
      value = Firearm.class,
      names = {
        "REDSTONE_JAMMER",
        "NET_LAUNCHER",
        "HARPOON_GUN",
        "PAINT_MARKER",
        "FLARE_GUN",
        "GAS_LAUNCHER"
      },
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("shots fly at 12 blocks a tick from rifles, 8 from pistols, and fall 0.01 a tick")
  void shotSpeed(final Firearm gun) throws IOException {
    final GunStats stats = info(gun).stats();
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
    "SERVICE_PISTOL, muzzle optic underbarrel magazine stock finish gilding",
    "POCKET_PISTOL, finish gilding",
    "REVOLVER, optic barrel finish gilding",
    "PUMP_SHOTGUN, muzzle optic underbarrel barrel stock finish gilding",
    "SUBMACHINE_GUN, muzzle optic underbarrel magazine stock finish gilding",
    "CARBINE, muzzle optic underbarrel magazine barrel stock finish gilding",
    "MARKSMAN_RIFLE, muzzle optic magazine barrel stock finish gilding",
    "LEDGER_GUN, optic barrel finish gilding",
    "REDSTONE_JAMMER, optic finish gilding",
    "NET_LAUNCHER, optic finish gilding",
    "HARPOON_GUN, optic finish gilding",
    "PAINT_MARKER, optic finish gilding",
    "FLARE_GUN, optic finish gilding",
    "GAS_LAUNCHER, optic finish gilding"
  })
  @DisplayName("each gun has the mod slots of the mods that fit it in the PRD table")
  void modSlotsMatchThePrd(final Firearm gun, final String slots) throws IOException {
    assertEquals(Set.of(slots.split(" ")), info(gun).modSlots());
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName(
      "every mod slot a gun lists is one the PRD names, and every gun takes a finish and a gilding")
  void modSlotsAreKnown(final Firearm gun) throws IOException {
    assertTrue(MOD_SLOTS.containsAll(info(gun).modSlots()));
    assertTrue(info(gun).modSlots().containsAll(Set.of("finish", "gilding")));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(value = Firearm.class, names = "TRANQUILLISER_PISTOL", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("the muzzle flash sits at the end of the bore on the gun's model")
  void barrel(final Firearm gun) throws IOException {
    final Optional<JsonObject> own = part(model(gun), "bore");
    final Vec3d end =
        own.isPresent()
            ? boreEnd(own.orElseThrow())
            : fittedBoreEnd(gun, barrelSlot(gun).get("standard").getAsString());
    assertClose(muzzle(gun), end);
  }

  @ParameterizedTest
  @CsvSource({
    "long_barrel_kit, REVOLVER",
    "long_barrel_kit, LEDGER_GUN",
    "long_barrel_kit, PUMP_SHOTGUN",
    "long_barrel_kit, CARBINE",
    "long_barrel_kit, MARKSMAN_RIFLE",
    "short_barrel_kit, REVOLVER",
    "short_barrel_kit, LEDGER_GUN",
    "short_barrel_kit, PUMP_SHOTGUN",
    "match_grade_barrel, CARBINE",
    "match_grade_barrel, MARKSMAN_RIFLE"
  })
  @DisplayName("a fitted barrel moves the muzzle flash to the end of its own bore")
  void fittedBarrel(final String kit, final Firearm gun) throws IOException {
    final JsonObject drawing =
        json(ASSETS.resolve("gun_mod_models/" + kit + ".json"))
            .getAsJsonObject("on_guns")
            .getAsJsonObject(Gunsmithing.id(gun.id()).toString());
    final Vec3d moved = drawing.has("moves_muzzle") ? vector(drawing, "moves_muzzle") : Vec3d.ZERO;
    assertClose(muzzle(gun).add(moved), fittedBoreEnd(gun, drawing.get("model").getAsString()));
  }

  private static void assertClose(final Vec3d expected, final Vec3d actual) {
    assertTrue(expected.distanceTo(actual) < 1.0e-4, () -> expected + " is not " + actual);
  }

  private static Vec3d muzzle(final Firearm gun) throws IOException {
    return vector(file(gun), "barrel");
  }

  private static JsonObject barrelSlot(final Firearm gun) throws IOException {
    return json(ASSETS.resolve("gun_models/" + gun.id() + ".json"))
        .getAsJsonObject("slots")
        .getAsJsonObject("barrel");
  }

  private static Vec3d fittedBoreEnd(final Firearm gun, final String model) throws IOException {
    final JsonObject fitted =
        json(ASSETS.resolve("models/" + Identifier.of(model).getPath() + ".json"));
    return boreEnd(part(fitted, "bore").orElseThrow())
        .subtract(8.0, 8.0, 8.0)
        .add(vector(barrelSlot(gun), "at"));
  }

  private static Vec3d boreEnd(final JsonObject bore) {
    final Vec3d from = vector(bore, "from");
    final Vec3d to = vector(bore, "to");
    return new Vec3d((from.x + to.x) / 2, (from.y + to.y) / 2, from.z);
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Firearm.class)
  @DisplayName("a player holds each gun with its grip in the fist and its trigger just past it")
  void gripIsInTheHand(final Firearm gun) throws IOException {
    final Box fist = new Box(-3.0, 6.0, -2.0, 1.0, 10.0, 2.0);
    final Optional<JsonObject> pistolGrip = part(gun, "grip");
    final Box grip = onTheArm(gun, pistolGrip.isPresent() ? pistolGrip : part(gun, "wrist"));
    final Box held = grip.intersection(fist);
    assertEquals(grip.getLengthX(), held.getLengthX(), 1e-6);
    assertEquals(grip.getLengthY(), held.getLengthY(), 1e-6);
    assertTrue(grip.intersects(fist) && held.getLengthZ() >= 1.0, () -> "held only at " + held);
    assertEquals(fist.maxY, onTheArm(gun, part(gun, "trigger")).minY, 0.05);
  }

  private static Box onTheArm(final Firearm gun, final Optional<JsonObject> part)
      throws IOException {
    final JsonObject held =
        model(gun).getAsJsonObject("display").getAsJsonObject("thirdperson_righthand");
    assertEquals(Vec3d.ZERO, vector(held, "rotation"));
    return corners(part.orElseThrow()).stream()
        .map(corner -> displayed(held, corner))
        .map(point -> new Vec3d(-1.0 - point.x, 10.0 - point.z, -2.0 - point.y))
        .map(point -> new Box(point, point))
        .reduce(Box::union)
        .orElseThrow();
  }

  private static List<Vec3d> corners(final JsonObject part) {
    final Vec3d from = vector(part, "from");
    final Vec3d to = vector(part, "to");
    return Stream.of(from.x, to.x)
        .flatMap(x -> Stream.of(from.y, to.y).map(y -> new Vec3d(x, y, 0.0)))
        .flatMap(xy -> Stream.of(from.z, to.z).map(z -> xy.add(0.0, 0.0, z)))
        .map(corner -> turned(part, corner))
        .toList();
  }

  private static Vec3d turned(final JsonObject part, final Vec3d point) {
    if (!part.has("rotation")) {
      return point;
    }
    final JsonObject rotation = part.getAsJsonObject("rotation");
    assertEquals("x", rotation.get("axis").getAsString());
    final double angle = Math.toRadians(rotation.get("angle").getAsDouble());
    final Vec3d origin = vector(rotation, "origin");
    final Vec3d arm = point.subtract(origin);
    return origin.add(
        arm.x,
        arm.y * Math.cos(angle) - arm.z * Math.sin(angle),
        arm.y * Math.sin(angle) + arm.z * Math.cos(angle));
  }

  private static Vec3d displayed(final JsonObject display, final Vec3d point) {
    return point
        .subtract(8.0, 8.0, 8.0)
        .multiply(vector(display, "scale"))
        .add(vector(display, "translation"));
  }

  private static Vec3d vector(final JsonObject of, final String name) {
    final JsonArray values = of.getAsJsonArray(name);
    return new Vec3d(
        values.get(0).getAsDouble(), values.get(1).getAsDouble(), values.get(2).getAsDouble());
  }

  private static Optional<JsonObject> part(final Firearm gun, final String name)
      throws IOException {
    return part(model(gun), name);
  }

  private static Optional<JsonObject> part(final JsonObject model, final String name) {
    return model.getAsJsonArray("elements").asList().stream()
        .map(JsonElement::getAsJsonObject)
        .filter(part -> name.equals(part.get("name").getAsString()))
        .findFirst();
  }

  private static JsonObject model(final Firearm gun) throws IOException {
    final String json =
        Files.readString(MODELS.resolve(gun.id() + ".json"), StandardCharsets.UTF_8);
    return JsonParser.parseString(json).getAsJsonObject();
  }

  @ParameterizedTest
  @CsvSource({"gilding_kit", "netherite_finish", "camo_finish", "engraved_finish"})
  @DisplayName("gilding and every finish swap at least one texture on every gun for a shipped one")
  void platedTextures(final String plating) throws IOException {
    final JsonObject swaps =
        json(ASSETS.resolve("gun_mod_models/" + plating + ".json")).getAsJsonObject("textures");
    for (final String swap : swaps.keySet()) {
      final Identifier texture = Identifier.of(swaps.get(swap).getAsString());
      assertTrue(
          texture.getNamespace().equals("minecraft")
              || Files.exists(TEXTURES.resolve(texture.getPath() + ".png")),
          texture.toString());
    }
    for (final Firearm gun : Firearm.values()) {
      assertTrue(
          model(gun).getAsJsonObject("textures").asMap().values().stream()
              .map(JsonElement::getAsString)
              .anyMatch(swaps::has),
          gun.id());
    }
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every slot that holds a visible mod has a place on the gun's model")
  void slotsHaveAPlace(final Firearm gun) throws IOException {
    final JsonObject places =
        json(ASSETS.resolve("gun_models/" + gun.id() + ".json")).getAsJsonObject("slots");
    assertEquals(
        info(gun).modSlots().stream()
            .filter(slot -> !Set.of("finish", "gilding").contains(slot))
            .collect(Collectors.toSet()),
        places.keySet());
    for (final String slot : places.keySet()) {
      final JsonElement standard = places.getAsJsonObject(slot).get("standard");
      if (standard != null) {
        assertTrue(
            Files.exists(
                MODELS.resolve(
                    Identifier.of(standard.getAsString()).getPath().substring("item/".length())
                        + ".json")),
            standard.getAsString());
      }
    }
  }

  private static JsonObject json(final Path file) throws IOException {
    return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
  }
}
