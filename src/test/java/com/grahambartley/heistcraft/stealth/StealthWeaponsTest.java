package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StealthWeaponsTest {

  private static final Path DATA = Path.of("src/main/resources/data");

  @BeforeAll
  static void register() {
    Gunsmithing.register();
    StealthWeapons.register();
  }

  private static Identifier id(final String name) {
    return Identifier.of("heistcraft", name);
  }

  private static ItemStack stack(final String name) {
    return new ItemStack(Registries.ITEM.get(id(name)));
  }

  private static List<String> values(final String tag) throws IOException {
    return JsonParser.parseString(Files.readString(DATA.resolve(tag)))
        .getAsJsonObject()
        .getAsJsonArray("values")
        .asList()
        .stream()
        .map(value -> value.getAsString())
        .toList();
  }

  @ParameterizedTest
  @CsvSource({"cosh, 1, 200", "throwing_knife, 8, 0", "fibre_wire, 1, 32"})
  @DisplayName("each weapon stacks and wears as the PRD says")
  void stacksAndUses(final String name, final int stackSize, final int uses) {
    assertEquals(stackSize, stack(name).getMaxCount());
    assertEquals(uses, stack(name).getMaxDamage());
  }

  @Test
  @DisplayName("the getters hand back the registered items and the knife's entity")
  void gettersMatchTheRegistry() {
    assertSame(Registries.ITEM.get(id("cosh")), StealthWeapons.cosh());
    assertSame(Registries.ITEM.get(id("throwing_knife")), StealthWeapons.throwingKnife());
    assertSame(Registries.ITEM.get(id("fibre_wire")), StealthWeapons.fibreWire());
    assertSame(
        Registries.ITEM.get(id("tranquilliser_pistol")), StealthWeapons.tranquilliserPistol());
    assertSame(
        Registries.ENTITY_TYPE.get(id("throwing_knife")), StealthWeapons.throwingKnifeEntity());
  }

  @Test
  @DisplayName("only the weapons that care about an unaware target ask to be watched")
  void needsUnawareTarget() {
    for (final Item item : StealthWeapons.all()) {
      assertTrue(StealthWeapons.needsUnawareTarget(new ItemStack(item)), item.toString());
    }
    assertFalse(
        StealthWeapons.needsUnawareTarget(new ItemStack(StealthWeapons.tranquilliserPistol())));
    assertFalse(StealthWeapons.needsUnawareTarget(ItemStack.EMPTY));
  }

  @Test
  @DisplayName("registering twice changes nothing")
  void registerIsIdempotent() {
    final Item before = StealthWeapons.cosh();
    StealthWeapons.register();
    assertSame(before, StealthWeapons.cosh());
  }

  @ParameterizedTest
  @ValueSource(strings = {"thrown_knife", "garrotted"})
  @DisplayName("each new way to die has its damage type and its death messages")
  void damageTypes(final String name) {
    assertTrue(Files.exists(DATA.resolve("heistcraft/damage_type/" + name + ".json")));
    assertTrue(EnglishText.hasTextFor("death.attack.heistcraft." + name));
    assertTrue(EnglishText.hasTextFor("death.attack.heistcraft." + name + ".player"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "bypasses_armor",
        "bypasses_shield",
        "bypasses_enchantments",
        "bypasses_resistance",
        "bypasses_effects",
        "bypasses_cooldown",
        "bypasses_wolf_armor"
      })
  @DisplayName("nothing the target wears or drinks softens the wire")
  void theWireGoesPastArmour(final String tag) throws IOException {
    assertTrue(
        values("minecraft/tags/damage_type/" + tag + ".json").contains("heistcraft:garrotted"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"cosh", "throwing_knife", "fibre_wire", "tranquilliser_pistol"})
  @DisplayName("every stealth weapon can go on a plan and looks bad in the hand")
  void plannedAndSuspicious(final String name) throws IOException {
    assertTrue(
        values("heistcraft/tags/item/plan_gear.json").contains("heistcraft:" + name), "plan gear");
    assertTrue(
        values("heistcraft/tags/item/draws_suspicion.json").contains("heistcraft:" + name),
        "draws suspicion");
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("a disguise is spoiled by every gun but the pocket pistol")
  void gunsThatDrawSuspicion(final Firearm gun) throws IOException {
    assertEquals(
        gun != Firearm.POCKET_PISTOL,
        values("heistcraft/tags/item/draws_suspicion.json").contains("heistcraft:" + gun.id()));
  }
}
