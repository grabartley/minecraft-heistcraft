package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReserveSideRoomTest {

  @Test
  void stashesWoolAndSnowballs() {
    final Template t = ReserveSideRoom.build("a");
    final NbtList items = (NbtList) t.blockData().get(new Pos(2, 2, 1)).get("Items");
    assertEquals(2, items.items().size());
    assertEquals(ReserveSideRoom.stash(), t.blockData().get(new Pos(2, 2, 1)));
  }

  @ParameterizedTest
  @CsvSource({"a, stacks, 4, 2, 1", "b, survey, 7, 2, 3"})
  void eachVariantHoldsItsOwnLoreBook(
      final String variant, final String slug, final int x, final int y, final int z) {
    final Template t = ReserveSideRoom.build(variant);
    assertTrue(t.get(x, y, z).startsWith("minecraft:lectern["));
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.reserve." + slug + ".title"));
  }

  @ParameterizedTest
  @CsvSource({"a,2", "b,1"})
  void exemptsEachSealedSpaceOnce(final String variant, final int expected) {
    assertEquals(expected, ReserveSideRoom.build(variant).exemptions().size());
  }
}
