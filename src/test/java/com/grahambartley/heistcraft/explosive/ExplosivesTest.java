package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ExplosivesTest {

  @BeforeAll
  static void register() {
    Explosives.register();
  }

  private static Identifier id(final String name) {
    return Identifier.of("heistcraft", name);
  }

  @ParameterizedTest
  @EnumSource(Grenade.class)
  @DisplayName("every grenade is its own item that stacks to 16")
  void grenadesRegister(final Grenade grenade) {
    final Item item = Explosives.grenade(grenade);
    assertSame(item, Registries.ITEM.get(id(grenade.id())));
    assertEquals(16, item.getMaxCount());
    assertEquals(grenade, assertInstanceOf(GrenadeItem.class, item).grenade());
    assertEquals(Optional.of(grenade), Explosives.grenadeOf(item));
  }

  @Test
  @DisplayName("sticky bombs stack to 8 and the detonator does not stack")
  void stickyBombAndDetonatorRegister() {
    assertSame(Explosives.stickyBomb(), Registries.ITEM.get(id("sticky_bomb")));
    assertSame(Explosives.detonator(), Registries.ITEM.get(id("detonator")));
    assertEquals(8, Explosives.stickyBomb().getMaxCount());
    assertEquals(1, Explosives.detonator().getMaxCount());
    assertInstanceOf(StickyBombItem.class, Explosives.stickyBomb());
    assertInstanceOf(DetonatorItem.class, Explosives.detonator());
  }

  @Test
  @DisplayName("only a grenade item names a grenade")
  void grenadeOfOtherItems() {
    assertEquals(Optional.empty(), Explosives.grenadeOf(Explosives.stickyBomb()));
    assertEquals(Optional.empty(), Explosives.grenadeOf(Items.TNT));
  }

  @Test
  @DisplayName("the thrown grenade and the sticky bomb are entities under their own names")
  void entitiesRegister() {
    assertSame(Explosives.grenadeEntity(), Registries.ENTITY_TYPE.get(id("grenade")));
    assertSame(Explosives.stickyBombEntity(), Registries.ENTITY_TYPE.get(id("sticky_bomb")));
    assertTrue(Explosives.stickyBombEntity().isFireImmune());
  }

  @Test
  @DisplayName("the detonator link and the bomb's link are data components")
  void componentsRegister() {
    assertSame(
        Explosives.detonatorLink(), Registries.DATA_COMPONENT_TYPE.get(id("detonator_link")));
    assertSame(
        Explosives.linkedDetonator(), Registries.DATA_COMPONENT_TYPE.get(id("linked_detonator")));
  }

  @Test
  @DisplayName("the creative list holds every explosive once, grenades first")
  void allListsEveryItemOnce() {
    final List<Item> all = Explosives.all();
    assertEquals(6, all.size());
    assertEquals(6, new HashSet<>(all).size());
    assertSame(Explosives.grenade(Grenade.FRAG), all.get(0));
    assertSame(Explosives.detonator(), all.get(5));
  }

  @Test
  @DisplayName("registering twice changes nothing")
  void registerIsIdempotent() {
    final Item detonator = Explosives.detonator();
    Explosives.register();
    assertSame(detonator, Explosives.detonator());
  }

  @Test
  @DisplayName("shrapnel is a damage type of its own that counts as an explosion")
  void shrapnelIsAnExplosion() throws Exception {
    assertEquals(id("shrapnel"), Explosives.SHRAPNEL.getValue());
    assertTrue(
        Files.exists(Path.of("src/main/resources/data/heistcraft/damage_type/shrapnel.json")));
    assertTrue(
        Files.readString(
                Path.of("src/main/resources/data/minecraft/tags/damage_type/is_explosion.json"))
            .contains("heistcraft:shrapnel"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "frag_grenade",
        "flashbang",
        "smoke_grenade",
        "sleep_gas_grenade",
        "sticky_bomb",
        "detonator"
      })
  @DisplayName("every explosive is a 3d model whose textures all exist")
  void modelsAreThreeDimensional(final String name) throws Exception {
    final Path assets = Path.of("src/main/resources/assets/heistcraft");
    final var model =
        com.google.gson.JsonParser.parseString(
                Files.readString(assets.resolve("models/item/" + name + ".json")))
            .getAsJsonObject();
    assertTrue(model.getAsJsonArray("elements").size() > 1, name);
    for (final var texture : model.getAsJsonObject("textures").entrySet()) {
      final String id = texture.getValue().getAsString();
      if (id.startsWith("minecraft:")) {
        continue;
      }
      assertTrue(id.startsWith("heistcraft:item/arms/"), id);
      final Path png = assets.resolve("textures/" + id.substring("heistcraft:".length()) + ".png");
      assertTrue(Files.exists(png), id);
    }
  }
}
