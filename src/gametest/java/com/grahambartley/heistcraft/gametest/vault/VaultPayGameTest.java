package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.CrewTake;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.GetawayLootRoll;
import com.grahambartley.heistcraft.vault.loot.PrizeRoll;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultPayGameTest implements FabricGameTest {

  private static final int RUNS = 20_000;
  private static final int RUNS_A_TICK = 1_000;
  private static final int LIMIT = 200;
  private static final double TOLERANCE = 0.05;
  private static final ChunkPos FIXED_SITE = new ChunkPos(4_200_000, 4_200_000);
  private static final UUID FIXED_PLAYER = new UUID(410L, 410L);
  private static final List<Vault> VAULTS =
      List.of(
          new Vault(VaultTypes.WAYSTATION, Map.of(LockMetal.GOLD, 2), LockMetal.GOLD, 18, 49),
          new Vault(
              VaultTypes.CUSTOMS_HOUSE, Map.of(LockMetal.COPPER, 4), LockMetal.COPPER, 33, 73),
          new Vault(VaultTypes.MINT, Map.of(LockMetal.IRON, 5), LockMetal.IRON, 41, 149),
          new Vault(
              VaultTypes.BANK,
              Map.of(LockMetal.GOLD, 5, LockMetal.IRON, 6, LockMetal.DIAMOND, 4),
              LockMetal.DIAMOND,
              102,
              385),
          new Vault(
              VaultTypes.DEEP_RESERVE, Map.of(LockMetal.DIAMOND, 4), LockMetal.DIAMOND, 120, 395),
          new Vault(
              VaultTypes.BLACK_TREASURY,
              Map.of(LockMetal.NETHERITE, 4),
              LockMetal.NETHERITE,
              122,
              616));
  private static final Map<Item, Double> VALUES =
      Map.of(
          Items.EMERALD, 1.0,
          Items.GOLD_INGOT, 1.0,
          Items.GOLD_BLOCK, 9.0,
          Items.IRON_INGOT, 0.75,
          Items.IRON_BLOCK, 6.75,
          Items.DIAMOND, 3.0,
          Items.DIAMOND_BLOCK, 27.0,
          Items.NETHERITE_SCRAP, 12.0,
          Items.ANCIENT_DEBRIS, 12.0,
          Items.NETHERITE_INGOT, 52.0);

  private record Vault(
      RegistryKey<VaultType> type,
      Map<LockMetal, Integer> ordinary,
      LockMetal top,
      double emeralds,
      double value) {}

  private static final class Tally {
    private double emeralds;
    private double value;

    private void add(final List<ItemStack> loot) {
      for (final ItemStack stack : loot) {
        value += VALUES.getOrDefault(stack.getItem(), 0.0) * stack.getCount();
        emeralds += stack.isOf(Items.EMERALD) ? stack.getCount() : 0;
      }
    }
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = "vault-pay", tickLimit = LIMIT)
  public void eachVaultPaysALonePlayerWhatItShould(final TestContext context) {
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).inSurvival().player();
    final UUID joinedAs = player.getUuid();
    final Map<Vault, Tally> tallies = new LinkedHashMap<>();
    long tick = 1;
    for (final Vault vault : VAULTS) {
      final Tally tally = new Tally();
      tallies.put(vault, tally);
      for (int from = 0; from < RUNS; from += RUNS_A_TICK) {
        final int first = from;
        context.runAtTick(
            tick++,
            () -> {
              player.setUuid(FIXED_PLAYER);
              try {
                rob(context.getWorld(), vault, player, first, tally);
              } finally {
                player.setUuid(joinedAs);
              }
            });
      }
    }
    context.runAtTick(
        tick,
        () -> {
          double before = 0.0;
          for (final Map.Entry<Vault, Tally> entry : tallies.entrySet()) {
            final Vault vault = entry.getKey();
            final double value = entry.getValue().value / RUNS;
            near(context, vault, "emeralds", entry.getValue().emeralds / RUNS, vault.emeralds());
            near(context, vault, "total value", value, vault.value());
            context.assertTrue(
                value > before, vault.type().getValue() + " should pay more than the one before");
            before = value;
          }
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static void near(
      final TestContext context,
      final Vault vault,
      final String what,
      final double average,
      final double expected) {
    context.assertTrue(
        Math.abs(average - expected) <= expected * TOLERANCE,
        vault.type().getValue() + " averaged " + average + " " + what + ", not " + expected);
  }

  private static void rob(
      final ServerWorld world,
      final Vault vault,
      final ServerPlayerEntity player,
      final int first,
      final Tally tally) {
    VaultSite site =
        VaultSite.fresh(
            FIXED_SITE,
            vault.type(),
            new BlockBox(BlockPos.ORIGIN),
            List.of(new BlockBox(BlockPos.ORIGIN)),
            BlockPos.ORIGIN);
    for (final LockMetal metal : vault.ordinary().keySet()) {
      final BlockPos door = level(metal, 0);
      DoorLocks.store(world).attach(door, new DoorLock(UUID.randomUUID(), metal, true));
      site = site.withFixture(VaultFixture.SEALED_DOOR, door);
    }
    for (int run = first; run < first + RUNS_A_TICK; run++) {
      final VaultSite robbed = VaultLootSupport.inRun(site, vault.type(), run);
      vault
          .ordinary()
          .forEach(
              (metal, boxes) -> {
                for (int box = 1; box <= boxes; box++) {
                  tally.add(
                      open(world, robbed, level(metal, box), DepositBoxKind.ORDINARY, player));
                }
              });
      final BlockPos top = level(vault.top(), 0);
      tally.add(open(world, robbed, top, DepositBoxKind.TOP, player));
      tally.add(PrizeRoll.of(world, robbed, top, player, player.getUuid()).stacks());
      tally.add(GetawayLootRoll.roll(world, robbed, player, CrewTake.FULL_PERCENT, 0));
    }
    vault.ordinary().keySet().forEach(metal -> DoorLocks.store(world).detach(level(metal, 0)));
  }

  private static List<ItemStack> open(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    return VaultLootRoll.roll(
        world, site, box, kind, player, player.getUuid(), CrewTake.FULL_PERCENT);
  }

  private static BlockPos level(final LockMetal metal, final int box) {
    return new BlockPos(box, 100 - 10 * metal.ordinal(), 0);
  }
}
