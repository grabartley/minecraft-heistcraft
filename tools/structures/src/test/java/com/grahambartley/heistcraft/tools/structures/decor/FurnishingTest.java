package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FurnishingTest {

  private final Template t = new Template("x", 7, 7, 7);

  @Test
  void decorFacesNorthUnlessTold() {
    Furnishing.decor(t, 0, 0, 0, "coin_tray");
    assertEquals("heistcraft:coin_tray[facing=north]", t.get(0, 0, 0));
  }

  @Test
  void aHangingLanternHangsFromItsChain() {
    Furnishing.hangingLantern(t, 1, 1, 1, true, 2);
    assertEquals("minecraft:soul_lantern[hanging=true]", t.get(1, 1, 1));
    assertEquals("minecraft:chain[axis=y]", t.get(1, 3, 1));
    assertNull(t.get(1, 4, 1));
  }

  @Test
  void aCoatStandIsAnArmorStandWearingLeather() {
    Furnishing.coatStand(t, 1, 0, 1);
    final Map<?, ?> stand = (Map<?, ?>) t.entities().get(0).get("nbt");
    assertEquals("minecraft:armor_stand", stand.get("id"));
    assertEquals(4, ((NbtList) stand.get("ArmorItems")).items().size());
  }

  @Test
  void aBannerCarriesItsPatterns() {
    Furnishing.banner(
        t, 0, 0, 0, "west", "black", List.of(new Furnishing.Pattern("skull", "white")));
    assertEquals("minecraft:black_wall_banner[facing=west]", t.get(0, 0, 0));
    assertEquals(
        List.of(Map.of("pattern", "minecraft:skull", "color", "white")),
        ((NbtList) t.blockData().get(new Pos(0, 0, 0)).get("patterns")).items());
  }

  @Test
  void anOreCartShowsItsOre() {
    Furnishing.oreCart(t, 0, 0, 0, "iron_ore");
    final Map<?, ?> cart = (Map<?, ?>) t.entities().get(0).get("nbt");
    assertEquals(Map.of("Name", "minecraft:iron_ore"), cart.get("DisplayState"));
  }

  @Test
  void aWallRackHasPostsShelvesAndWares() {
    Furnishing.wallRack(t, 0, 3, 0, 5, "north", Arrays.asList("barrel", "coin_tray", null));
    assertEquals("minecraft:polished_basalt[axis=y]", t.get(0, 3, 5));
    assertEquals("minecraft:polished_blackstone_slab[type=top]", t.get(1, 1, 5));
    assertEquals("minecraft:barrel", t.get(1, 0, 5));
    assertEquals("heistcraft:coin_tray[facing=north]", t.get(1, 2, 5));
    assertEquals("heistcraft:coin_tray[facing=north]", t.get(2, 0, 5));
    assertNull(t.get(2, 2, 5));
  }

  @Test
  void aWallRackAlongZUsesTheFixedX() {
    Furnishing.wallRack(t, 0, 2, 0, 4, "east", List.of("decorated_pot"), "stone", "oak_slab");
    assertEquals("minecraft:stone[axis=y]", t.get(4, 0, 0));
    assertEquals("minecraft:decorated_pot", t.get(4, 0, 1));
  }

  @Test
  void railCrateLockersAndOnlyAir() {
    Furnishing.rail(t, 0, 0, 0, 2, 0, "oak_fence");
    assertEquals("minecraft:oak_fence", t.get(2, 0, 0));
    Furnishing.crate(t, 3, 0, 3, "barrel", "lantern");
    assertEquals("minecraft:lantern", t.get(3, 1, 3));
    Furnishing.crate(t, 4, 0, 4);
    assertNull(t.get(4, 1, 4));
    t.air(0, 3, 0, 1, 3, 0);
    t.set(1, 3, 0, "stone");
    Furnishing.lockers(t, 0, 3, 0, 2, 3, 0, "south");
    assertEquals(
        "minecraft:iron_trapdoor[facing=south,half=bottom,open=true,powered=false,waterlogged=false]",
        t.get(0, 3, 0));
    assertEquals("minecraft:stone", t.get(1, 3, 0));
    assertNull(t.get(2, 3, 0));
  }

  @Test
  void aHeapIsADiamondWithACappedMiddle() {
    Furnishing.heap(t, 3, 0, 3, 2, "minecraft:gravel", "minecraft:gold_block");
    assertEquals("minecraft:gravel", t.get(5, 0, 3));
    assertNull(t.get(5, 0, 5));
    assertEquals("minecraft:gold_block", t.get(3, 1, 3));
    assertNull(t.get(4, 1, 3));
  }
}
