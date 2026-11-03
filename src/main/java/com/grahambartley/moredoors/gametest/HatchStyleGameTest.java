package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.VaultSwing;
import com.grahambartley.moredoors.config.BuiltInLockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.hatch.HatchBlock;
import com.grahambartley.moredoors.hatch.HatchDefinition;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.hatch.RegisteredHatch;
import com.grahambartley.moredoors.hatch.VaultHatchBlock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.KeyItem;
import com.grahambartley.moredoors.lock.LockFitting;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class HatchStyleGameTest implements FabricGameTest {

  private static final String TEMPLATE = HatchTestSupport.TEMPLATE;
  private static final String BATCH = "hatch-styles";
  private static final int SIZE = 3;
  private static final String VAULT = "vault_hatch";
  private static final int VAULT_TICKS = AnimatedLeafDoor.SWING_TICKS;
  private static final int VAULT_SWING =
      VaultSwing.ticksFor(BuiltInLockConfig.DEFAULT_VAULT_DOOR_SECONDS);
  private static final int TICK_LIMIT = 300;

  private static DoorStructure placed(
      final TestContext context, final PlayerEntity player, final RegisteredHatch hatch) {
    HatchTestSupport.floorWithHole(context, SIZE, SIZE);
    HatchTestSupport.place(
        context,
        player,
        new ItemStack(hatch.item()),
        HatchTestSupport.firstCell(),
        Direction.NORTH);
    return HatchTestSupport.structureAt(context, HatchTestSupport.firstCell());
  }

  private static DoorStructure placed(final TestContext context, final RegisteredHatch hatch) {
    return placed(context, DoorTestSupport.survivalPlayer(context), hatch);
  }

  private static TestFunction test(
      final String name,
      final HatchDefinition hatch,
      final BiConsumer<TestContext, RegisteredHatch> body) {
    return new TestFunction(
        BATCH + "-" + name,
        "hatchstylegametest." + name + "_" + hatch.name(),
        TEMPLATE,
        TICK_LIMIT,
        0L,
        true,
        context -> body.accept(context, HatchTestSupport.hatch(hatch.name())));
  }

  @CustomTestProvider
  public Collection<TestFunction> everyStyle() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final HatchDefinition hatch : ModHatches.DEFINITIONS) {
      tests.add(test("opens", hatch, HatchStyleGameTest::opensByItsStatedMeans));
      tests.add(test("locks", hatch, HatchStyleGameTest::takesItsLock));
      tests.add(test("redstone", hatch, HatchStyleGameTest::redstoneOpensIt));
    }
    return tests;
  }

  private static void opensByItsStatedMeans(
      final TestContext context, final RegisteredHatch hatch) {
    final DoorStructure structure = placed(context, hatch);
    final BlockPos first = DoorTestSupport.relative(context, structure.origin());
    context.useBlock(first, DoorTestSupport.survivalPlayer(context));
    final boolean byHand = hatch.block().getBlockSetType().canOpenByHand();
    context.assertTrue(
        HatchTestSupport.isOpen(context, structure) == byHand,
        hatch.name() + " should open by hand: " + byHand);
    if (!byHand) {
      context.complete();
      return;
    }
    context.waitAndRun(
        HatchTestSupport.settleTicks(hatch.block()),
        () -> {
          HatchTestSupport.assertRestingAs(context, structure, true);
          context.complete();
        });
  }

  private static void redstoneOpensIt(final TestContext context, final RegisteredHatch hatch) {
    final DoorStructure structure = placed(context, hatch);
    context.setBlockState(HatchTestSupport.firstCell().west(), Blocks.REDSTONE_BLOCK);
    context.waitAndRun(
        HatchTestSupport.settleTicks(hatch.block()),
        () -> {
          HatchTestSupport.assertRestingAs(context, structure, true);
          context.complete();
        });
  }

  private static void takesItsLock(final TestContext context, final RegisteredHatch hatch) {
    final DoorStructure structure = placed(context, hatch);
    final boolean builtIn = hatch.definition().builtInLock().isPresent();
    context.assertTrue(
        LockFitting.of(
                context.getWorld().getBlockState(structure.origin()), ServerConfigHolder.current())
            == (builtIn ? LockFitting.BUILT_IN : LockFitting.TAKES_A_LOCK),
        "Only the vault hatch brings its own lock");
    LockTestSupport.fit(context, DoorTestSupport.relative(context, structure.origin()), true);
    context.assertFalse(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A locked hatch should stay shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFittedLockComesBackWithTheHatchWhenItBreaks(final TestContext context) {
    final RegisteredHatch oak = HatchTestSupport.hatch("oak_hatch");
    final DoorStructure structure = placed(context, oak);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, structure.origin()), false);
    context.getWorld().breakBlock(structure.posAt(2, 2), true);
    context.assertEquals(
        1, HatchTestSupport.droppedItems(context, new ItemStack(oak.item())), "One hatch back");
    context.assertEquals(
        1,
        HatchTestSupport.droppedItems(context, new ItemStack(LockItems.lock(LockMetal.IRON))),
        "One lock back");
    context.complete();
  }

  private static RegisteredHatch vault() {
    return HatchTestSupport.hatch(VAULT);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVaultHatchTakesItsSetTime(final TestContext context) {
    final DoorStructure structure = placed(context, vault());
    DoorStructureToggle.setOpen(context.getWorld(), structure, true, null);
    context.waitAndRun(
        VAULT_SWING - 2,
        () -> {
          context.assertTrue(
              HatchTestSupport.isMoving(context, structure), "It should still be moving");
          context.waitAndRun(
              4L,
              () -> {
                HatchTestSupport.assertRestingAs(context, structure, true);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVaultHatchWillNotStartWithSomeoneStandingOnIt(final TestContext context) {
    final DoorStructure structure = placed(context, vault());
    final ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, HatchTestSupport.CENTRE.up());
    zombie.setAiDisabled(true);
    final VaultHatchBlock block = (VaultHatchBlock) vault().block();
    context.assertTrue(
        block.refusalToHeadFor(context.getWorld(), structure, true).orElseThrow()
            == RefusalReason.SOMEONE_IN_THE_WAY,
        "A vault hatch should refuse to start");
    context.assertFalse(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A vault hatch should not move");
    context.assertFalse(HatchTestSupport.isMoving(context, structure), "It should stay still");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOakHatchOpensUnderSomeoneStandingOnIt(final TestContext context) {
    final RegisteredHatch oak = HatchTestSupport.hatch("oak_hatch");
    final DoorStructure structure = placed(context, oak);
    final ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, HatchTestSupport.CENTRE.up());
    zombie.setAiDisabled(true);
    context.assertTrue(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A plain hatch opens under whoever stands on it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anIronHatchClosesOnceWhoeverBlockedItLeaves(final TestContext context) {
    final RegisteredHatch iron = HatchTestSupport.hatch("iron_hatch");
    final DoorStructure structure = placed(context, iron);
    final BlockPos rim = HatchTestSupport.firstCell().west();
    context.setBlockState(rim, Blocks.REDSTONE_BLOCK);
    context.waitAndRun(
        HatchTestSupport.settleTicks(iron.block()),
        () -> {
          final ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, new BlockPos(4, 1, 4));
          zombie.setAiDisabled(true);
          zombie.setNoGravity(true);
          context.setBlockState(rim, Blocks.STONE);
          context.waitAndRun(
              10L,
              () -> {
                context.assertTrue(
                    HatchTestSupport.isHeadedOpen(context, structure),
                    "It should wait for the zombie");
                zombie.discard();
                context.waitAndRun(
                    HatchTestSupport.settleTicks(iron.block()) + 6L,
                    () -> {
                      HatchTestSupport.assertRestingAs(context, structure, false);
                      context.complete();
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void placingAVaultHatchGivesItALockAndThePlacerAKey(final TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final DoorStructure structure = placed(context, player, vault());
    final var lock = DoorLocks.store(context.getWorld()).get(structure.origin()).orElseThrow();
    context.assertTrue(lock.metal() == LockMetal.IRON, "A vault hatch's lock is iron by default");
    context.assertTrue(
        player.getInventory().main.stream()
            .anyMatch(
                stack ->
                    stack.getItem() instanceof KeyItem
                        && LockIdentity.of(stack).filter(lock.id()::equals).isPresent()),
        "The placer should get its key");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBrokenVaultHatchKeepsItsLockOnTheItem(final TestContext context) {
    final DoorStructure structure = placed(context, vault());
    final var lock = DoorLocks.store(context.getWorld()).get(structure.origin()).orElseThrow();
    context.getWorld().breakBlock(structure.posAt(2, 2), true);
    final List<ItemEntity> drops =
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                Box.enclosing(
                    context.getAbsolutePos(BlockPos.ORIGIN),
                    context.getAbsolutePos(new BlockPos(8, 7, 8))),
                item -> item.getStack().isOf(vault().item()));
    context.assertEquals(1, drops.size(), "One hatch should come back");
    context.assertTrue(
        LockIdentity.of(drops.getFirst().getStack()).filter(lock.id()::equals).isPresent(),
        "The item should carry the lock");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyStyleKeepsItsOwnMotionTime(final TestContext context) {
    for (final RegisteredHatch hatch : ModHatches.hatches()) {
      final HatchBlock block = hatch.block();
      context.assertTrue(
          block.swingTicks() == (block instanceof VaultHatchBlock ? VAULT_TICKS : 10),
          hatch.name() + " has the wrong motion time");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRefusedItemStaysInTheHand(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 0, 0);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final ItemStack stack = new ItemStack(vault().item());
    HatchTestSupport.place(context, player, stack, HatchTestSupport.CENTRE.up(), Direction.NORTH);
    context.assertTrue(player.getStackInHand(Hand.MAIN_HAND).getCount() == 1, "Nothing used");
    context.complete();
  }
}
