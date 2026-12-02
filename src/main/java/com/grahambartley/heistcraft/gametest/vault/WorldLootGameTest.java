package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.KnockTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gametest.lock.MinigameTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.loot.WorldLoot;
import com.grahambartley.heistcraft.loot.WorldLootChest;
import com.grahambartley.heistcraft.loot.WorldLootChests;
import com.grahambartley.heistcraft.loot.WorldLootEntry;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class WorldLootGameTest implements FabricGameTest {

  private static final String BATCH = "world-loot";
  private static final int ROLLS = 2000;
  private static final long[] SEEDS = new Random(1L).longs(ROLLS).toArray();
  private static final int TICK_LIMIT = 100;
  private static final RegistryKey<LootTable> DUNGEON = LootTables.SIMPLE_DUNGEON_CHEST;
  private static final List<RegistryKey<LootTable>> OTHER_CHESTS =
      List.of(LootTables.VILLAGE_WEAPONSMITH_CHEST, LootTables.END_CITY_TREASURE_CHEST);

  private static LootContextParameterSet chestRoll(final TestContext context) {
    return new LootContextParameterSet.Builder(context.getWorld())
        .add(LootContextParameters.ORIGIN, Vec3d.ZERO)
        .build(LootContextTypes.CHEST);
  }

  private static List<ItemStack> roll(
      final TestContext context, final LootTable table, final long seed) {
    return table.generateLoot(chestRoll(context), seed);
  }

  private static LootTable table(final TestContext context, final RegistryKey<LootTable> key) {
    return context.getWorld().getServer().getReloadableRegistries().getLootTable(key);
  }

  private static List<List<ItemStack>> rollEachSeed(
      final TestContext context, final LootTable table) {
    return Arrays.stream(SEEDS).mapToObj(seed -> roll(context, table, seed)).toList();
  }

  private static List<ItemStack> rollMany(final TestContext context, final LootTable table) {
    return rollEachSeed(context, table).stream().flatMap(List::stream).toList();
  }

  private static Set<Item> itemsFrom(final TestContext context, final RegistryKey<LootTable> key) {
    final Set<Item> items = new HashSet<>();
    rollMany(context, table(context, key)).forEach(stack -> items.add(stack.getItem()));
    return items;
  }

  private static long count(final TestContext context, final Item item) {
    return rollMany(context, table(context, DUNGEON)).stream()
        .filter(stack -> stack.isOf(item))
        .count();
  }

  private static Set<Item> modItems() {
    return Set.copyOf(LockItems.all());
  }

  private static <T> T withLoot(final UnaryOperator<LootConfig> change, final Supplier<T> body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withLoot(change.apply(original.loot())));
      return body.get();
    } finally {
      service.update(original);
    }
  }

  @CustomTestProvider
  public Collection<TestFunction> everyListedChestRollsItsItems() {
    return WorldLootChests.all().stream()
        .map(
            chest ->
                new TestFunction(
                    BATCH,
                    "worldlootgametest.rolls."
                        + chest.table().getValue().getPath().replace('/', '.'),
                    FabricGameTest.EMPTY_STRUCTURE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> rollsItsItems(context, chest)))
        .toList();
  }

  private void rollsItsItems(final TestContext context, final WorldLootChest chest) {
    final Set<Item> rolled = itemsFrom(context, chest.table());
    for (final WorldLootEntry entry : chest.entries()) {
      context.assertTrue(
          rolled.contains(entry.item().get()),
          chest.table().getValue() + " never rolled " + entry.item().get());
    }
    context.assertFalse(
        rolled.contains(LockItems.lock(LockMetal.NETHERITE)), "Netherite is never loot");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void otherChestsRollNothingOfOurs(TestContext context) {
    for (final RegistryKey<LootTable> chest : OTHER_CHESTS) {
      final Set<Item> rolled = itemsFrom(context, chest);
      rolled.retainAll(modItems());
      context.assertTrue(rolled.isEmpty(), chest.getValue() + " rolled " + rolled);
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void turningWorldLootOffTakesEffectOnTheNextRoll(TestContext context) {
    final Set<Item> rolled =
        withLoot(loot -> loot.withWorldLootEnabled(false), () -> itemsFrom(context, DUNGEON));

    rolled.retainAll(modItems());
    context.assertTrue(rolled.isEmpty(), "With the option off nothing of ours rolls: " + rolled);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWeightOfZeroRollsNothing(TestContext context) {
    final Set<Item> rolled =
        withLoot(loot -> loot.withWorldLootWeight(0), () -> itemsFrom(context, DUNGEON));

    rolled.retainAll(modItems());
    context.assertTrue(rolled.isEmpty(), "A weight of 0 should roll nothing: " + rolled);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHigherWeightRollsMore(TestContext context) {
    final Item pick = LockItems.lockpick();
    final long usual = count(context, pick);
    final long boosted =
        withLoot(loot -> loot.withWorldLootWeight(300), () -> count(context, pick));

    context.assertTrue(boosted > usual * 2, usual + " at 100% but " + boosted + " at 300%");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void turningLocksOffKeepsPicksAtTheirOwnRate(TestContext context) {
    final Item lock = LockItems.lock(LockMetal.GOLD);
    final Item pick = LockItems.lockpick();
    final long picks = count(context, pick);

    context.assertEquals(
        0L,
        withLoot(loot -> loot.withLockLootEnabled(false), () -> count(context, lock)),
        "Locks are off");
    context.assertEquals(
        picks,
        withLoot(loot -> loot.withLockLootEnabled(false), () -> count(context, pick)),
        "Turning locks off should not make picks commoner");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void turningPicksOffKeepsLocksAtTheirOwnRate(TestContext context) {
    final Item lock = LockItems.lock(LockMetal.GOLD);
    final Item pick = LockItems.lockpick();
    final long locks = count(context, lock);

    context.assertEquals(
        0L,
        withLoot(loot -> loot.withPickLootEnabled(false), () -> count(context, pick)),
        "Picks are off");
    context.assertEquals(
        locks,
        withLoot(loot -> loot.withPickLootEnabled(false), () -> count(context, lock)),
        "Turning picks off should not make locks commoner");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void addedLootNeverReplacesWhatTheChestHolds(TestContext context) {
    final LootTable dungeon = table(context, DUNGEON);
    final List<List<ItemStack>> without =
        withLoot(loot -> loot.withWorldLootEnabled(false), () -> rollEachSeed(context, dungeon));
    final List<List<ItemStack>> with = rollEachSeed(context, dungeon);

    for (int seed = 0; seed < ROLLS; seed++) {
      final List<ItemStack> vanilla = without.get(seed);
      context.assertTrue(
          ItemStack.stacksEqual(vanilla, with.get(seed).subList(0, vanilla.size())),
          "Seed " + seed + " lost something the chest would have held");
    }
    context.complete();
  }

  @CustomTestProvider
  public Collection<TestFunction> anotherModsPoolSurvivesInEitherOrder() {
    return List.of(true, false).stream()
        .map(
            oursFirst ->
                new TestFunction(
                    BATCH,
                    "worldlootgametest.anothermod." + (oursFirst ? "after" : "before"),
                    FabricGameTest.EMPTY_STRUCTURE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> bothPoolsSurvive(context, oursFirst)))
        .toList();
  }

  private void bothPoolsSurvive(final TestContext context, final boolean oursFirst) {
    final LootTable.Builder builder = LootTable.builder().type(LootContextTypes.CHEST);
    if (oursFirst) {
      WorldLoot.modify(DUNGEON, builder);
    }
    builder.pool(LootPool.builder().with(ItemEntry.builder(Items.EMERALD)));
    if (!oursFirst) {
      WorldLoot.modify(DUNGEON, builder);
    }

    final List<ItemStack> rolled = rollMany(context, builder.build());

    context.assertEquals(
        (long) ROLLS,
        rolled.stream().filter(stack -> stack.isOf(Items.EMERALD)).count(),
        "The other mod's pool should roll every time");
    context.assertTrue(
        rolled.stream().anyMatch(stack -> stack.isOf(LockItems.lockpick())),
        "Our pool should still roll");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLootedLockFitsGivesItsKeyAndLocksTheDoor(TestContext context) {
    final ItemStack looted =
        rollMany(context, table(context, LootTables.WOODLAND_MANSION_CHEST)).stream()
            .filter(stack -> stack.isOf(LockItems.lock(LockMetal.DIAMOND)))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("A mansion should roll a diamond lock"));
    context.assertTrue(LockIdentity.of(looted).isEmpty(), "A looted lock has no id yet");

    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final ServerPlayerEntity player =
        AdvancementTestSupport.survivorAt(context, KnockTestSupport.BESIDE_THE_DOOR);
    player.setStackInHand(Hand.MAIN_HAND, looted.copy());

    MinigameTestSupport.use(context, player);
    final DoorLock fitted = MinigameTestSupport.lockOn(context).orElseThrow();
    context.assertEquals(
        1, LockTestSupport.keysMatching(player, fitted.id()), "Fitting should hand over its key");
    context.assertTrue(player.getMainHandStack().isEmpty(), "The lock should leave the hand");

    LockTestSupport.holdKeyFor(player, fitted.id());
    MinigameTestSupport.use(context, player);
    context.assertTrue(
        MinigameTestSupport.lockOn(context).orElseThrow().locked(), "Its key should lock the door");
    ConnectedTestPlayer.finish(context, player);
  }
}
