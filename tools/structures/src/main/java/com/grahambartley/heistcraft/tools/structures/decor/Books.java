package com.grahambartley.heistcraft.tools.structures.decor;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;

import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Books {

  public static final String LORE_AUTHOR = "The Counting Order";

  private Books() {}

  public static Map<String, Object> writtenBook(
      final String title, final String author, final List<String> pageKeys) {
    final List<Map<String, Object>> pages = new ArrayList<>();
    for (final String key : pageKeys) {
      pages.add(Nbt.compound("raw", translate(key)));
    }
    final Map<String, Object> content =
        Nbt.compound(
            "title",
            Nbt.compound("raw", title),
            "author",
            author,
            "pages",
            NbtList.compounds(pages),
            "resolved",
            (byte) 1);
    return Nbt.compound(
        "id",
        MC + "written_book",
        "count",
        1,
        "components",
        Nbt.compound(MC + "written_book_content", content));
  }

  public static List<String> ledgerPages(final String place, final int... pages) {
    final List<String> keys = new ArrayList<>();
    for (final int page : pages) {
      keys.add("book.heistcraft.ledger." + place + ".page" + page);
    }
    return keys;
  }

  public static void lectern(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final Map<String, Object> book) {
    t.set(
        x,
        y,
        z,
        BlockState.of("lectern", "facing", facing, "has_book", "true", "powered", "false"),
        Nbt.compound("id", MC + "lectern", "Book", book, "Page", 0));
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> loreBook(
      final Set<String> keys,
      final String place,
      final String slug,
      final String title,
      final int pages) {
    final String root = "book.heistcraft.lore." + place + "." + slug;
    final List<String> pageKeys = new ArrayList<>();
    for (int i = 1; i <= pages; i++) {
      pageKeys.add(root + ".page" + i);
    }
    keys.addAll(pageKeys);
    keys.add(root + ".title");
    final Map<String, Object> book = writtenBook(title, LORE_AUTHOR, pageKeys);
    ((Map<String, Object>) book.get("components"))
        .put(MC + "custom_name", "{\"translate\":\"" + root + ".title\",\"italic\":false}");
    return book;
  }

  public static void loreLectern(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String place,
      final String slug,
      final String title) {
    loreLectern(t, x, y, z, facing, place, slug, title, 2);
  }

  public static void loreLectern(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String place,
      final String slug,
      final String title,
      final int pages) {
    final Set<String> keys = new LinkedHashSet<>();
    lectern(t, x, y, z, facing, loreBook(keys, place, slug, title, pages));
    t.addLoreKeys(keys);
  }

  public static void notice(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String wood,
      final String place,
      final String slug,
      final int lines) {
    final String root = "sign.heistcraft.notice." + place + "." + slug;
    final List<String> messages = new ArrayList<>();
    for (int i = 1; i <= lines; i++) {
      final String key = root + ".line" + i;
      t.addLoreKeys(List.of(key));
      messages.add(translate(key));
    }
    while (messages.size() < 4) {
      messages.add("\"\"");
    }
    final Map<String, Object> face =
        Nbt.compound(
            "messages", NbtList.strings(messages), "color", "black", "has_glowing_text", (byte) 0);
    final Map<String, Object> blank =
        Nbt.compound(
            "messages",
            NbtList.strings(List.of("\"\"", "\"\"", "\"\"", "\"\"")),
            "color",
            "black",
            "has_glowing_text",
            (byte) 0);
    t.set(
        x,
        y,
        z,
        BlockState.of(wood + "_wall_sign", "facing", facing, "waterlogged", "false"),
        Nbt.compound(
            "id", MC + "sign", "front_text", face, "back_text", blank, "is_waxed", (byte) 1));
  }

  private static String translate(final String key) {
    return "{\"translate\":\"" + key + "\"}";
  }
}
