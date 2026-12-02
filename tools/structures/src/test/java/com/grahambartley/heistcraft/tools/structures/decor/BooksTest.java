package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BooksTest {

  @Test
  void aWrittenBookTranslatesEachPage() {
    final Map<String, Object> book = Books.writtenBook("Title", "Author", List.of("k.page1"));
    final Map<?, ?> content =
        (Map<?, ?>) ((Map<?, ?>) book.get("components")).get("minecraft:written_book_content");
    assertEquals(Map.of("raw", "Title"), content.get("title"));
    assertEquals(
        List.of(Map.of("raw", "{\"translate\":\"k.page1\"}")),
        ((NbtList) content.get("pages")).items());
    assertEquals((byte) 1, content.get("resolved"));
  }

  @Test
  void ledgerPagesNameEachPage() {
    assertEquals(
        List.of("book.heistcraft.ledger.mint.page1", "book.heistcraft.ledger.mint.page3"),
        Books.ledgerPages("mint", 1, 3));
  }

  @Test
  void aLoreBookRecordsItsKeysAndIsNamed() {
    final Set<String> keys = new LinkedHashSet<>();
    final Map<String, Object> book = Books.loreBook(keys, "bank", "vow", "Vow", 2);
    assertEquals(
        Set.of(
            "book.heistcraft.lore.bank.vow.page1",
            "book.heistcraft.lore.bank.vow.page2",
            "book.heistcraft.lore.bank.vow.title"),
        keys);
    assertEquals(
        "{\"translate\":\"book.heistcraft.lore.bank.vow.title\",\"italic\":false}",
        ((Map<?, ?>) book.get("components")).get("minecraft:custom_name"));
  }

  @Test
  void aLoreLecternHoldsTheBookAndRecordsKeysOnItsTemplate() {
    final Template t = new Template("x", 1, 1, 1);
    Books.loreLectern(t, 0, 0, 0, "west", "hideout", "note", "Note");
    assertEquals("minecraft:lectern[facing=west,has_book=true,powered=false]", t.get(0, 0, 0));
    assertEquals(0, t.blockData().get(new Pos(0, 0, 0)).get("Page"));
    assertEquals(3, t.loreKeys().size());
  }

  @Test
  void aNoticePadsToFourLinesAndIsWaxed() {
    final Template t = new Template("x", 1, 1, 1);
    Books.notice(t, 0, 0, 0, "north", "spruce", "customs", "tide", 2);
    final Map<String, Object> data = t.blockData().get(new Pos(0, 0, 0));
    final Map<?, ?> front = (Map<?, ?>) data.get("front_text");
    assertEquals(
        List.of(
            "{\"translate\":\"sign.heistcraft.notice.customs.tide.line1\"}",
            "{\"translate\":\"sign.heistcraft.notice.customs.tide.line2\"}",
            "\"\"",
            "\"\""),
        ((NbtList) front.get("messages")).items());
    assertEquals((byte) 1, data.get("is_waxed"));
    assertEquals("minecraft:spruce_wall_sign[facing=north,waterlogged=false]", t.get(0, 0, 0));
    assertEquals(2, t.loreKeys().size());
  }
}
