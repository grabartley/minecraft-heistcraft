package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunModInfo;
import com.grahambartley.shared.guns.api.GunStat;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunModTest {

  private static final Path DATA = Path.of("src/main/resources/data/heistcraft");
  private static final Path ASSETS = Path.of("src/main/resources/assets/heistcraft");
  private static final double CLOSE = 1.0e-6;

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("only the mods the PRD sells or hides are not made at the bench")
  void crafted(final GunMod mod) {
    final Set<GunMod> bought =
        Set.of(
            GunMod.SUPPRESSOR,
            GunMod.HEAVY_SUPPRESSOR,
            GunMod.WORN_SUPPRESSOR,
            GunMod.SCOPE_4X,
            GunMod.SCOPE_8X,
            GunMod.SCULK_LENS,
            GunMod.DRUM_MAGAZINE,
            GunMod.QUICK_RELEASE_MAGAZINE,
            GunMod.MATCH_GRADE_BARREL,
            GunMod.MARKSMAN_STOCK);
    assertEquals(!bought.contains(mod), mod.crafted());
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("a mod's id names it, and no other id does")
  void isId(final GunMod mod) {
    assertTrue(GunMod.isId(mod.id()));
    assertFalse(GunMod.isId(mod.id() + "_"));
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("only suppressors wear out, after 150 and 300 shots, and no mod stacks")
  void durability(final GunMod mod) {
    final Integer shots = Map.of(GunMod.SUPPRESSOR, 150, GunMod.HEAVY_SUPPRESSOR, 300).get(mod);
    final Item item = Gunsmithing.mod(mod);
    assertEquals(shots, item.getComponents().get(DataComponentTypes.MAX_DAMAGE));
    assertEquals(1, item.getMaxCount());
  }

  @ParameterizedTest
  @CsvSource({
    "SUPPRESSOR, muzzle, SERVICE_PISTOL SUBMACHINE_GUN CARBINE MARKSMAN_RIFLE",
    "WORN_SUPPRESSOR, muzzle, SERVICE_PISTOL SUBMACHINE_GUN CARBINE MARKSMAN_RIFLE",
    "HEAVY_SUPPRESSOR, muzzle, CARBINE MARKSMAN_RIFLE",
    "COMPENSATOR, muzzle, SERVICE_PISTOL PUMP_SHOTGUN SUBMACHINE_GUN CARBINE",
    "FLASH_HIDER, muzzle, CARBINE MARKSMAN_RIFLE",
    "CHOKE, muzzle, PUMP_SHOTGUN",
    "RED_DOT, optic, SERVICE_PISTOL REVOLVER LEDGER_GUN PUMP_SHOTGUN SUBMACHINE_GUN CARBINE MARKSMAN_RIFLE TRANQUILLISER_PISTOL REDSTONE_JAMMER NET_LAUNCHER HARPOON_GUN PAINT_MARKER FLARE_GUN GAS_LAUNCHER",
    "SCOPE_4X, optic, REVOLVER LEDGER_GUN CARBINE MARKSMAN_RIFLE",
    "SCOPE_8X, optic, MARKSMAN_RIFLE",
    "SCULK_LENS, optic, CARBINE MARKSMAN_RIFLE",
    "LASER_SIGHT, underbarrel, SERVICE_PISTOL PUMP_SHOTGUN SUBMACHINE_GUN CARBINE",
    "FLASHLIGHT, underbarrel, SERVICE_PISTOL PUMP_SHOTGUN SUBMACHINE_GUN CARBINE",
    "WEAPON_GRIP, underbarrel, PUMP_SHOTGUN SUBMACHINE_GUN CARBINE",
    "BAYONET, underbarrel, PUMP_SHOTGUN CARBINE",
    "EXTENDED_MAGAZINE, magazine, SERVICE_PISTOL SUBMACHINE_GUN CARBINE MARKSMAN_RIFLE",
    "DRUM_MAGAZINE, magazine, SUBMACHINE_GUN CARBINE",
    "QUICK_RELEASE_MAGAZINE, magazine, SERVICE_PISTOL SUBMACHINE_GUN CARBINE",
    "LONG_BARREL_KIT, barrel, REVOLVER LEDGER_GUN PUMP_SHOTGUN CARBINE MARKSMAN_RIFLE",
    "SHORT_BARREL_KIT, barrel, REVOLVER LEDGER_GUN PUMP_SHOTGUN",
    "MATCH_GRADE_BARREL, barrel, CARBINE MARKSMAN_RIFLE",
    "FOLDING_STOCK, stock, SERVICE_PISTOL PUMP_SHOTGUN SUBMACHINE_GUN",
    "PADDED_STOCK, stock, PUMP_SHOTGUN CARBINE MARKSMAN_RIFLE",
    "MARKSMAN_STOCK, stock, CARBINE MARKSMAN_RIFLE"
  })
  @DisplayName("each mod fits the guns in the PRD's table and no others")
  void fits(final GunMod mod, final String slot, final String guns) throws IOException {
    assertEquals(
        Arrays.stream(guns.split(" ")).map(Firearm::valueOf).collect(Collectors.toSet()),
        takers(mod));
    assertEquals(slot, mod(mod).slot());
    assertTrue(mod(mod).describes(new ItemStack(Gunsmithing.mod(mod))));
  }

  @ParameterizedTest
  @EnumSource(
      value = GunMod.class,
      names = {"NETHERITE_FINISH", "CAMO_FINISH", "ENGRAVED_FINISH"})
  @DisplayName("every gun takes every finish, which changes no stat")
  void finishes(final GunMod finish) throws IOException {
    assertEquals("finish", mod(finish).slot());
    assertEquals(Set.of(Firearm.values()), takers(finish));
    assertChanges(finish, Firearm.CARBINE, "");
  }

  @ParameterizedTest
  @CsvSource({
    "SUPPRESSOR, SERVICE_PISTOL, heard_at=8 damage=5.7 suppressed=1",
    "SUPPRESSOR, CARBINE, heard_at=8 damage=7.6 suppressed=1",
    "SUPPRESSOR, MARKSMAN_RIFLE, heard_at=12 damage=17.1 suppressed=1",
    "HEAVY_SUPPRESSOR, CARBINE, heard_at=4 damage=7.2 suppressed=1",
    "HEAVY_SUPPRESSOR, MARKSMAN_RIFLE, heard_at=6 damage=16.2 suppressed=1",
    "WORN_SUPPRESSOR, CARBINE, ''",
    "COMPENSATOR, SERVICE_PISTOL, recoil=1.2 heard_at=56",
    "FLASH_HIDER, CARBINE, flash=0",
    "CHOKE, PUMP_SHOTGUN, cone=4.8 moving_spread=2.4",
    "RED_DOT, REVOLVER, aimed_spread=0.35",
    "SCOPE_4X, REVOLVER, zoom=4",
    "SCOPE_8X, MARKSMAN_RIFLE, zoom=8",
    "SCULK_LENS, CARBINE, zoom=2",
    "LASER_SIGHT, SUBMACHINE_GUN, hip_spread=1.8 moving_spread=4.8",
    "FLASHLIGHT, CARBINE, ''",
    "WEAPON_GRIP, PUMP_SHOTGUN, recoil=6",
    "BAYONET, CARBINE, bash_damage=6",
    "EXTENDED_MAGAZINE, SERVICE_PISTOL, capacity=18",
    "EXTENDED_MAGAZINE, SUBMACHINE_GUN, capacity=45",
    "EXTENDED_MAGAZINE, CARBINE, capacity=30",
    "EXTENDED_MAGAZINE, MARKSMAN_RIFLE, capacity=8",
    "DRUM_MAGAZINE, SUBMACHINE_GUN, capacity=60 reload_ticks=54 empty_reload_ticks=72 holder_speed=0.9",
    "QUICK_RELEASE_MAGAZINE, CARBINE, reload_ticks=28 empty_reload_ticks=36.4",
    "LONG_BARREL_KIT, CARBINE, true_range=52 spent_range=104 heard_at=72",
    "SHORT_BARREL_KIT, REVOLVER, true_range=19.6 spent_range=39.2",
    "MATCH_GRADE_BARREL, CARBINE, aimed_spread=0.25",
    "FOLDING_STOCK, SUBMACHINE_GUN, ''",
    "PADDED_STOCK, CARBINE, recoil=1.4",
    "MARKSMAN_STOCK, CARBINE, aimed_spread=0.35 zoom=1.65"
  })
  @DisplayName("each mod makes the PRD's changes to its gun and no others")
  void changes(final GunMod mod, final Firearm gun, final String changes) throws IOException {
    assertChanges(mod, gun, changes);
  }

  @Test
  @DisplayName("mods on different slots multiply together")
  void slotsMultiply() throws IOException {
    final GunInfo gun =
        gun(Firearm.CARBINE)
            .with(
                List.of(
                    mod(GunMod.COMPENSATOR),
                    mod(GunMod.WEAPON_GRIP),
                    mod(GunMod.PADDED_STOCK),
                    mod(GunMod.RED_DOT),
                    mod(GunMod.MATCH_GRADE_BARREL)));
    assertEquals(2 * 0.6 * 0.75 * 0.7, gun.stats().get(GunStat.RECOIL), CLOSE);
    assertEquals(0.5 * 0.7 * 0.5, gun.stats().get(GunStat.AIMED_SPREAD), CLOSE);
  }

  @ParameterizedTest
  @CsvSource({
    "LASER_SIGHT, laser, '{\"range\":64,\"seen_from\":16}'",
    "FLASHLIGHT, light, '{\"level\":12,\"range\":16}'",
    "SCULK_LENS, outline, '{\"range\":16}'"
  })
  @DisplayName("the laser, the flashlight and the sculk lens carry the PRD's effect")
  void effects(final GunMod mod, final String effect, final String numbers) throws IOException {
    final JsonObject effects =
        json(DATA.resolve("gun_mods/" + mod.id() + ".json")).getAsJsonObject("effects");
    assertEquals(Set.of(effect), effects.keySet());
    assertEquals(JsonParser.parseString(numbers), effects.get(effect));
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("both suppressors wear out into a worn suppressor, and nothing else does")
  void wornInto(final GunMod mod) throws IOException {
    final boolean wears = mod == GunMod.SUPPRESSOR || mod == GunMod.HEAVY_SUPPRESSOR;
    assertEquals(
        wears ? Optional.of(Gunsmithing.mod(GunMod.WORN_SUPPRESSOR)) : Optional.empty(),
        mod(mod).wornInto());
  }

  @Test
  @DisplayName("the folding stock and the short barrel are the mods that conceal a gun")
  void concealing() throws IOException {
    final JsonObject tag = json(DATA.resolve("tags/item/conceals_gun.json"));
    assertEquals(
        Set.of(GunMod.FOLDING_STOCK, GunMod.SHORT_BARREL_KIT),
        tag.getAsJsonArray("values").asList().stream()
            .map(JsonElement::getAsString)
            .map(
                name ->
                    Stream.of(GunMod.values())
                        .filter(mod -> Gunsmithing.id(mod.id()).toString().equals(name))
                        .findFirst()
                        .orElseThrow())
            .collect(Collectors.toSet()));
  }

  @ParameterizedTest
  @EnumSource(
      value = GunMod.class,
      mode = EnumSource.Mode.EXCLUDE,
      names = {"NETHERITE_FINISH", "CAMO_FINISH", "ENGRAVED_FINISH"})
  @DisplayName("every mod with a shape is drawn on the guns it fits, with models that ship")
  void drawn(final GunMod mod) throws IOException {
    final JsonObject drawing = json(ASSETS.resolve("gun_mod_models/" + mod.id() + ".json"));
    final JsonObject onGuns =
        drawing.has("on_guns") ? drawing.getAsJsonObject("on_guns") : new JsonObject();
    for (final Firearm gun : takers(mod)) {
      final JsonObject own = onGuns.getAsJsonObject(Gunsmithing.id(gun.id()).toString());
      final JsonObject used = own == null ? drawing : own;
      final String model = Identifier.of(used.get("model").getAsString()).getPath();
      assertTrue(Files.exists(ASSETS.resolve("models/" + model + ".json")), gun + " " + model);
    }
  }

  @ParameterizedTest
  @EnumSource(
      value = GunMod.class,
      names = {"NETHERITE_FINISH", "CAMO_FINISH", "ENGRAVED_FINISH"})
  @DisplayName("the Gilding Kit decides every texture a finish changes, so gold covers any finish")
  void gildingCoversTheFinish(final GunMod finish) throws IOException {
    final Set<String> left = new HashSet<>(swaps(finish.id()));
    left.removeAll(swaps("gilding_kit"));
    assertEquals(Set.of(), left);
  }

  private static Set<String> swaps(final String mod) throws IOException {
    return json(ASSETS.resolve("gun_mod_models/" + mod + ".json"))
        .getAsJsonObject("textures")
        .keySet();
  }

  private static void assertChanges(final GunMod mod, final Firearm gun, final String changes)
      throws IOException {
    final Map<String, Double> changed =
        Arrays.stream(changes.split(" "))
            .filter(change -> !change.isEmpty())
            .map(change -> change.split("="))
            .collect(Collectors.toMap(change -> change[0], change -> Double.valueOf(change[1])));
    final GunInfo plain = gun(gun);
    final GunInfo fitted = plain.with(List.of(mod(mod)));
    for (final GunStat stat : GunStat.values()) {
      assertEquals(
          changed.getOrDefault(stat.name().toLowerCase(), plain.stats().get(stat)),
          fitted.stats().get(stat),
          CLOSE,
          stat.name());
    }
  }

  private static Set<Firearm> takers(final GunMod mod) throws IOException {
    final ItemStack stack = new ItemStack(Gunsmithing.mod(mod));
    final Set<Firearm> takers = new HashSet<>();
    for (final Firearm gun : Firearm.values()) {
      final GunInfo info = gun(gun);
      if (info.modSlots().stream().anyMatch(slot -> info.takes(stack, slot))) {
        takers.add(gun);
      }
    }
    return takers;
  }

  private static GunInfo gun(final Firearm gun) throws IOException {
    return GunInfo.parse(Gunsmithing.id(gun.id()), json(DATA.resolve("guns/" + gun.id() + ".json")))
        .getOrThrow(AssertionError::new);
  }

  private static GunModInfo mod(final GunMod mod) throws IOException {
    return GunModInfo.parse(json(DATA.resolve("gun_mods/" + mod.id() + ".json")))
        .getOrThrow(AssertionError::new);
  }

  private static JsonObject json(final Path file) throws IOException {
    return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
  }
}
