package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultTablesTest {

  private static final Path DATA = Path.of("src/main/resources/data");
  private static final Path TABLES = DATA.resolve("heistcraft/loot_table");

  private static Path file(final RegistryKey<LootTable> table) {
    final Identifier id = table.getValue();
    return DATA.resolve(id.getNamespace() + "/loot_table/" + id.getPath() + ".json");
  }

  private static JsonArray pools(final Path file) throws IOException {
    return JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonArray("pools");
  }

  private static JsonObject pool(final Path file, final int index) throws IOException {
    return pools(file).get(index).getAsJsonObject();
  }

  private static JsonObject entry(final JsonObject pool, final int index) {
    return pool.getAsJsonArray("entries").get(index).getAsJsonObject();
  }

  private static String range(final JsonElement number) {
    if (number.isJsonPrimitive()) {
      return number.getAsInt() + "-" + number.getAsInt();
    }
    final JsonObject provider = number.getAsJsonObject();
    if (provider.has("min")) {
      return provider.get("min").getAsInt() + "-" + provider.get("max").getAsInt();
    }
    return range(provider.get(provider.has("rolls") ? "rolls" : "value"));
  }

  private static void assertProviders(
      final JsonElement number, final String outer, final String inner) {
    final JsonObject provider = number.getAsJsonObject();
    assertEquals(outer, provider.get("type").getAsString());
    assertEquals(
        inner,
        provider
            .getAsJsonObject(provider.has("rolls") ? "rolls" : "value")
            .get("type")
            .getAsString());
  }

  private static String count(final JsonObject entry) {
    if (entry.has("functions")) {
      for (final JsonElement function : entry.getAsJsonArray("functions")) {
        if (function.getAsJsonObject().has("count")) {
          return range(function.getAsJsonObject().get("count"));
        }
      }
    }
    return "1-1";
  }

  private static String listed(final JsonObject pool) {
    final List<String> found = new ArrayList<>();
    for (int index = 0; index < pool.getAsJsonArray("entries").size(); index++) {
      final JsonObject entry = entry(pool, index);
      found.add(
          entry.get("weight").getAsInt()
              + " "
              + Identifier.of(entry.get("name").getAsString()).getPath()
              + " "
              + count(entry));
    }
    return String.join(", ", found);
  }

  @Test
  @DisplayName("a vault's tables are named after the vault, in the vault's own namespace")
  void tablesAreNamedAfterTheVault() {
    assertEquals(
        Identifier.of("heistcraft", "gameplay/vault_prize/customs_house"),
        VaultTables.prizeFor(VaultTypes.CUSTOMS_HOUSE).getValue());
    assertEquals(
        Identifier.of("heistcraft", "gameplay/vault_bonus/customs_house"),
        VaultTables.bonusFor(VaultTypes.CUSTOMS_HOUSE).getValue());
    assertEquals(
        Identifier.of("another", "gameplay/vault_getaway/cellar"),
        VaultTables.getawayFor(
                RegistryKey.of(VaultTypes.REGISTRY, Identifier.of("another", "cellar")))
            .getValue());
  }

  @Test
  @DisplayName("every shipped vault has a prize, a bonus and a getaway table")
  void everyVaultHasItsTables() {
    for (final RegistryKey<VaultType> type : ShippedVaultTypes.all().keySet()) {
      for (final RegistryKey<LootTable> table :
          List.of(
              VaultTables.prizeFor(type),
              VaultTables.bonusFor(type),
              VaultTables.getawayFor(type))) {
        assertTrue(Files.exists(file(table)), table.getValue().toString());
      }
    }
  }

  @Test
  @DisplayName("no two vaults share a prize table")
  void prizesDiffer() throws IOException {
    final Map<String, RegistryKey<VaultType>> seen = new HashMap<>();
    for (final RegistryKey<VaultType> type : ShippedVaultTypes.all().keySet()) {
      final RegistryKey<VaultType> twin =
          seen.put(Files.readString(file(VaultTables.prizeFor(type))), type);
      assertNull(twin, type.getValue() + " has the same prize as " + twin);
    }
  }

  @Test
  @DisplayName("no prize table gives a unique, since the vault's own data does")
  void prizesHoldNoUnique() throws IOException {
    for (final Map.Entry<RegistryKey<VaultType>, VaultType> vault :
        ShippedVaultTypes.all().entrySet()) {
      final String table = Files.readString(file(VaultTables.prizeFor(vault.getKey())));
      vault
          .getValue()
          .uniques()
          .orElseThrow()
          .finds()
          .forEach(find -> assertFalse(table.contains(find.item().toString()), table));
    }
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "waystation|80 emerald 3-6, 20 golden_apple 1-1",
        "customs_house|80 emerald 4-8, 20 trident 1-1",
        "mint|60 diamond 2-4, 40 book 1-1",
        "deep_reserve|70 diamond 3-6, 30 netherite_scrap 1-1",
        "black_treasury|75 netherite_scrap 1-3, 25 netherite_ingot 1-1"
      })
  @DisplayName("each bonus pool rolls once or twice for what the PRD lists")
  void bonusPools(final String vault, final String expected) throws IOException {
    final Path table = file(VaultTables.bonusFor(VaultTypes.key(vault)));
    assertEquals(1, pools(table).size());
    assertProviders(pool(table, 0).get("rolls"), "heistcraft:vault_rolls", "minecraft:uniform");
    assertEquals("1-2", range(pool(table, 0).get("rolls")));
    assertEquals(expected, listed(pool(table, 0)));
  }

  @Test
  @DisplayName("the Bank's bonus pool is the Deep Reserve's, and the Mint's book is enchanted")
  void sharedAndEnchantedBonuses() throws IOException {
    final JsonObject bank = pool(file(VaultTables.bonusFor(VaultTypes.BANK)), 0);
    assertEquals("1-1", range(bank.get("rolls")));
    assertEquals(
        VaultTables.bonusFor(VaultTypes.DEEP_RESERVE).getValue().toString(),
        entry(bank, 0).get("value").getAsString());
    assertTrue(
        entry(pool(file(VaultTables.bonusFor(VaultTypes.MINT)), 0), 1)
            .toString()
            .contains("minecraft:enchant_randomly"));
  }

  @ParameterizedTest
  @CsvSource({
    "waystation,4-8,1-1",
    "customs_house,6-10,1-1",
    "mint,8-14,1-2",
    "bank,12-20,1-2",
    "deep_reserve,36-48,2-2",
    "black_treasury,68-84,2-3"
  })
  @DisplayName("each getaway pays the emeralds and extra rolls the PRD lists")
  void getaways(final String vault, final String emeralds, final String extra) throws IOException {
    final Path table = file(VaultTables.getawayFor(VaultTypes.key(vault)));
    assertEquals(2, pools(table).size());
    final JsonObject coin = pool(table, 0);
    assertEquals("1-1", range(coin.get("rolls")));
    assertEquals("minecraft:emerald", entry(coin, 0).get("name").getAsString());
    assertEquals(emeralds, count(entry(coin, 0)));
    assertProviders(
        entry(coin, 0).getAsJsonArray("functions").get(0).getAsJsonObject().get("count"),
        "heistcraft:crew_share",
        "minecraft:uniform");
    final JsonObject more = pool(table, 1);
    assertProviders(more.get("rolls"), "heistcraft:crew_share", "heistcraft:getaway_rolls");
    assertEquals(extra, range(more.get("rolls")));
    assertEquals(
        "heistcraft:gameplay/vault_getaway_extra", entry(more, 0).get("value").getAsString());
  }

  @Test
  @DisplayName("a getaway's extra roll gives one of the eight things the PRD lists")
  void extraRoll() throws IOException {
    assertEquals(
        "30 emerald 6-14, 18 gold_ingot 4-9, 16 experience_bottle 4-8, 12 diamond 1-3,"
            + " 10 ender_pearl 2-4, 8 golden_apple 1-2, 4 netherite_scrap 1-1,"
            + " 2 enchanted_golden_apple 1-1",
        listed(pool(TABLES.resolve("gameplay/vault_getaway_extra.json"), 0)));
  }

  @ParameterizedTest
  @CsvSource({"gold,3-5", "copper,3-6", "iron,4-6", "diamond,4-7", "netherite,5-8"})
  @DisplayName("each metal's box rolls its own number of times, unless the vault sets another")
  void boxRolls(final String metal, final String rolls) throws IOException {
    final JsonElement provider =
        pool(TABLES.resolve("chests/vault_" + metal + ".json"), 0).get("rolls");
    assertProviders(provider, "heistcraft:vault_rolls", "heistcraft:box_rolls");
    assertEquals(rolls, range(provider));
  }

  @ParameterizedTest
  @ValueSource(strings = {"chests", "gameplay", "entities"})
  @DisplayName("no loot table gives emerald blocks")
  void noEmeraldBlocks(final String folder) throws IOException {
    for (final Path table : tablesIn(folder)) {
      assertFalse(Files.readString(table).contains("emerald_block"), table.toString());
    }
  }

  @Test
  @DisplayName("every emerald a guard drops carries the stolen mark")
  void guardsDropStolenEmeralds() throws IOException {
    int found = 0;
    for (final Path table : tablesIn("entities")) {
      for (final JsonElement pool : pools(table)) {
        for (final JsonElement entry : pool.getAsJsonObject().getAsJsonArray("entries")) {
          if (entry.toString().contains("minecraft:emerald")) {
            found++;
            assertTrue(
                entry.toString().contains("\"heistcraft:stolen\":{}"),
                table + " drops an unmarked emerald");
          }
        }
      }
    }
    assertEquals(4, found);
  }

  private static List<Path> tablesIn(final String folder) throws IOException {
    try (Stream<Path> files = Files.walk(TABLES.resolve(folder))) {
      final List<Path> found = files.filter(Files::isRegularFile).toList();
      assertFalse(found.isEmpty());
      return found;
    }
  }
}
