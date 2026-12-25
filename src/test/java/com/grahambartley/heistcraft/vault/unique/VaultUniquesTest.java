package com.grahambartley.heistcraft.vault.unique;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultUniquesTest {

  private static final int PRIZES = 20_000;
  private static final long SEED = 415L;
  private static final double ONE_POINT = 1.0;

  private static final Identifier FIRST = Identifier.of("heistcraft", "first");
  private static final Identifier SECOND = Identifier.of("heistcraft", "second");
  private static final Identifier THIRD = Identifier.of("heistcraft", "third");

  private static VaultUniques shipped(final String vault) {
    return ShippedVaultTypes.of(VaultTypes.key(vault)).uniques().orElseThrow();
  }

  private static VaultUniques three(final int chance, final Optional<UniqueSetting> setting) {
    return new VaultUniques(
        chance,
        List.of(
            new VaultUniques.Find(FIRST, UniqueRarity.COMMON, setting),
            new VaultUniques.Find(SECOND, UniqueRarity.UNCOMMON, Optional.empty()),
            new VaultUniques.Find(THIRD, UniqueRarity.RARE, Optional.empty())));
  }

  private static Map<Identifier, Integer> found(
      final VaultUniques uniques, final VaultConfig config, final List<Identifier> missing) {
    final Random random = Random.create(SEED);
    final Map<Identifier, Integer> found = new HashMap<>();
    for (int prize = 0; prize < PRIZES; prize++) {
      uniques
          .roll(random, 0, config, item -> !missing.contains(item))
          .ifPresent(item -> found.merge(item, 1, Integer::sum));
    }
    return found;
  }

  private static double percent(final int part, final int whole) {
    return 100.0 * part / whole;
  }

  private static int total(final Map<Identifier, Integer> found) {
    return found.values().stream().mapToInt(Integer::intValue).sum();
  }

  @ParameterizedTest
  @CsvSource({
    "waystation, 20, toll_keepers_cap, road_wardens_cosh, pocket_watch",
    "customs_house, 20, harbour_masters_coat, smugglers_case, boarding_hook",
    "mint, 20, engravers_loupe, recut_die, gilding_kit",
    "bank, 25, bankers_waistcoat, diamond_drill_bit, cashiers_pistol",
    "deep_reserve, 30, reserve_mask, padded_haul_bag, drill_muffler",
    "black_treasury, 50, skeleton_key, whisper_pick, vault_crown"
  })
  @DisplayName("each vault gives its chance over 20,000 prizes, and 60, 30 and 10 of its uniques")
  void chanceAndSplit(
      final String vault,
      final int chance,
      final String common,
      final String uncommon,
      final String rare) {
    final VaultUniques uniques = shipped(vault);
    assertEquals(
        chance, percent(total(found(uniques, VaultConfig.DEFAULT, List.of())), PRIZES), ONE_POINT);
    final Map<Identifier, Integer> certain =
        found(new VaultUniques(100, uniques.finds()), VaultConfig.DEFAULT, List.of());
    assertEquals(PRIZES, total(certain));
    assertEquals(60, share(certain, common), ONE_POINT);
    assertEquals(30, share(certain, uncommon), ONE_POINT);
    assertEquals(10, share(certain, rare), ONE_POINT);
  }

  private static double share(final Map<Identifier, Integer> found, final String item) {
    return percent(found.get(Identifier.of("heistcraft", item)), PRIZES);
  }

  @Test
  @DisplayName("a unique whose item does not exist gives its share to the other two")
  void missingItemGivesItsShare() {
    final Map<Identifier, Integer> found =
        found(three(100, Optional.empty()), VaultConfig.DEFAULT, List.of(FIRST));
    assertEquals(PRIZES, total(found));
    assertEquals(75, percent(found.get(SECOND), PRIZES), ONE_POINT);
    assertEquals(25, percent(found.get(THIRD), PRIZES), ONE_POINT);
  }

  @Test
  @DisplayName("a unique its setting rules out gives its share to the other two")
  void ruledOutItemGivesItsShare() {
    final Map<Identifier, Integer> found =
        found(
            three(100, Optional.of(UniqueSetting.SKELETON_KEY)),
            with(VaultConfig.SKELETON_KEY_ENABLED, false).vaults(),
            List.of());
    assertEquals(PRIZES, total(found));
    assertEquals(75, percent(found.get(SECOND), PRIZES), ONE_POINT);
    assertEquals(25, percent(found.get(THIRD), PRIZES), ONE_POINT);
  }

  @Test
  @DisplayName("a vault with none of its uniques in the game gives none")
  void noneExist() {
    assertEquals(
        Map.of(),
        found(three(100, Optional.empty()), VaultConfig.DEFAULT, List.of(FIRST, SECOND, THIRD)));
  }

  @Test
  @DisplayName("extra points are added to the vault's chance")
  void extraPoints() {
    final VaultUniques uniques = three(20, Optional.empty());
    final Random random = Random.create(SEED);
    int found = 0;
    for (int prize = 0; prize < PRIZES; prize++) {
      if (uniques.roll(random, 20, VaultConfig.DEFAULT, item -> true).isPresent()) {
        found++;
      }
    }
    assertEquals(40, percent(found, PRIZES), ONE_POINT);
  }
}
