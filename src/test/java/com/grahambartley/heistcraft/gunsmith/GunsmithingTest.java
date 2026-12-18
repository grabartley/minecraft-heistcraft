package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.item.GunItem;
import com.grahambartley.shared.guns.item.MagazineItem;
import java.util.HashSet;
import java.util.List;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingTest {

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @Test
  @DisplayName("the bench registers as a block and an item under heistcraft:gunsmith_bench")
  void benchRegisters() {
    assertSame(Gunsmithing.bench(), Registries.BLOCK.get(Gunsmithing.BENCH_ID));
    assertSame(Gunsmithing.benchItem(), Registries.ITEM.get(Gunsmithing.BENCH_ID));
    assertSame(Gunsmithing.bench(), ((BlockItem) Gunsmithing.benchItem()).getBlock());
  }

  @Test
  @DisplayName("registering twice changes nothing")
  void registerIsIdempotent() {
    final Item bench = Gunsmithing.benchItem();
    Gunsmithing.register();
    assertSame(bench, Gunsmithing.benchItem());
  }

  @ParameterizedTest
  @EnumSource(GunPart.class)
  @DisplayName("every gun part is an item under its own name")
  void partsRegister(final GunPart part) {
    assertSame(Gunsmithing.part(part), Registries.ITEM.get(Gunsmithing.id(part.id())));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every gun is a shared-library gun item that wears out after its durability")
  void gunsRegister(final Firearm gun) {
    final Item item = Gunsmithing.gun(gun);
    assertSame(item, Registries.ITEM.get(Gunsmithing.id(gun.id())));
    final GunItem gunItem = assertInstanceOf(GunItem.class, item);
    assertEquals(Gunsmithing.id(gun.id()), gunItem.gun());
    assertEquals(
        gun.durability(),
        item.getComponents().get(net.minecraft.component.DataComponentTypes.MAX_DAMAGE));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("only magazine-fed guns get a magazine, sized to the gun")
  void magazinesRegister(final Firearm gun) {
    assertEquals(gun.magazineId().isPresent(), Gunsmithing.magazine(gun).isPresent());
    gun.magazineId()
        .ifPresent(
            name -> {
              final Item item = Gunsmithing.magazine(gun).orElseThrow();
              assertSame(item, Registries.ITEM.get(Gunsmithing.id(name)));
              final MagazineItem magazine = assertInstanceOf(MagazineItem.class, item);
              assertEquals(gun.magazineCapacity(), magazine.capacity());
            });
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("every round stacks to 64")
  void roundsRegister(final Round round) {
    final Item item = Gunsmithing.round(round);
    assertSame(item, Registries.ITEM.get(Gunsmithing.id(round.id())));
    assertEquals(Gunsmithing.ROUND_STACK, item.getMaxCount());
  }

  @Test
  @DisplayName("the speedloader stacks to 16")
  void speedloaderRegisters() {
    assertSame(
        Gunsmithing.speedloader(),
        Registries.ITEM.get(Gunsmithing.id(Gunsmithing.SPEEDLOADER_NAME)));
    assertEquals(Gunsmithing.SPEEDLOADER_STACK, Gunsmithing.speedloader().getMaxCount());
  }

  @Test
  @DisplayName("the creative list holds the bench first and every item once")
  void allListsEveryItemOnce() {
    final List<Item> all = Gunsmithing.all();
    final int magazines =
        (int)
            List.of(Firearm.values()).stream().filter(gun -> gun.magazineId().isPresent()).count();
    final int expected =
        1
            + GunPart.values().length
            + Firearm.values().length
            + magazines
            + 1
            + Round.values().length;
    assertSame(Gunsmithing.benchItem(), all.get(0));
    assertEquals(expected, all.size());
    assertEquals(expected, new HashSet<>(all).size());
    assertTrue(all.contains(Gunsmithing.speedloader()));
  }

  @Test
  @DisplayName("the recipe type and serializer register under heistcraft:gunsmithing")
  void recipeTypeRegisters() {
    assertSame(Gunsmithing.recipeType(), Registries.RECIPE_TYPE.get(Gunsmithing.RECIPE_ID));
    assertSame(
        Gunsmithing.recipeSerializer(), Registries.RECIPE_SERIALIZER.get(Gunsmithing.RECIPE_ID));
    assertEquals(Gunsmithing.RECIPE_ID.toString(), Gunsmithing.recipeType().toString());
  }
}
