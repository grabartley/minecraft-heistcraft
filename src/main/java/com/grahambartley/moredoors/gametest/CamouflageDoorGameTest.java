package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.advancement.LockAdvancements;
import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.camouflage.CamouflageBroadcaster;
import com.grahambartley.moredoors.camouflage.CamouflageCell;
import com.grahambartley.moredoors.camouflage.CamouflageEntry;
import com.grahambartley.moredoors.camouflage.CamouflageLooks;
import com.grahambartley.moredoors.camouflage.LookGrid;
import com.grahambartley.moredoors.config.CamouflageConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.knock.DoorKnocking;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockOutcome;
import com.grahambartley.moredoors.network.CamouflageSyncPayload;
import com.grahambartley.moredoors.network.RangedSoundPayload;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class CamouflageDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = CamouflageTestSupport.TEMPLATE;
  private static final String BATCH = "camouflage-doors";
  private static final int TICK_LIMIT = 40;
  private static final int KEY_SLOT = 5;

  private static ActionResult sneakUse(
      final TestContext context,
      final PlayerEntity player,
      final BlockPos absolute,
      final ItemStack held) {
    player.setSneaking(true);
    player.setStackInHand(Hand.MAIN_HAND, held);
    return UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            new BlockHitResult(
                Vec3d.ofCenter(absolute), CamouflageTestSupport.FACING, absolute, false));
  }

  private static void withCamouflage(
      final UnaryOperator<CamouflageConfig> change, final Runnable body) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final MoreDoorsConfig original = service.get();
    try {
      service.update(original.withCamouflage(change.apply(original.camouflage())));
      body.run();
    } finally {
      service.update(original);
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void eachCellCopiesTheNearestJambInItsRow(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 3, 2);
    for (int row = 0; row < 2; row++) {
      context.setBlockState(CamouflageTestSupport.jambOfFirstColumn(origin, row), Blocks.BRICKS);
      context.setBlockState(
          CamouflageTestSupport.jambOfLastColumn(origin, 3, row), Blocks.OAK_PLANKS);
    }
    context.setBlockState(origin.up(2), Blocks.GLASS);
    context.setBlockState(origin.east().up(2), Blocks.GLASS);
    context.setBlockState(origin.east(2).up(2), Blocks.GLASS);

    final DoorStructure door = CamouflageTestSupport.place(context, origin);

    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(0, 0)).isOf(Blocks.BRICKS),
        "the first column should copy the first jamb");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(1, 1)).isOf(Blocks.BRICKS),
        "a tie should copy the first jamb");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(2, 1)).isOf(Blocks.OAK_PLANKS),
        "the last column should copy the last jamb");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theTopRowCopiesTheLintel(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 1, 2);
    CamouflageTestSupport.paintJambs(context, origin, 1, 2, Blocks.BRICKS);
    context.setBlockState(origin.up(2), Blocks.DARK_OAK_PLANKS);

    final DoorStructure door = CamouflageTestSupport.place(context, origin);

    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(0, 1)).isOf(Blocks.DARK_OAK_PLANKS),
        "the top row should take the lintel");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(0, 0)).isOf(Blocks.BRICKS),
        "the row below should keep its jamb");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorWithNothingToCopyIsPlainStone(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 2, 2);
    CamouflageTestSupport.paintJambs(context, origin, 2, 2, Blocks.GLASS);
    context.setBlockState(origin.up(2), Blocks.OAK_STAIRS);
    context.setBlockState(origin.east().up(2), Blocks.GLOWSTONE);

    final DoorStructure door = CamouflageTestSupport.place(context, origin);

    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          CamouflageTestSupport.lookAt(context, pos).isOf(Blocks.STONE),
          "glass, stairs and glowing blocks should not copy, at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void grassCopiesOnlyWhileTintedBlocksAreAllowed(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 1, 2);
    CamouflageTestSupport.paintJambs(context, origin, 1, 2, Blocks.GRASS_BLOCK);
    withCamouflage(
        camouflage -> camouflage.withCopiesTinted(false),
        () -> {
          final DoorStructure door = CamouflageTestSupport.place(context, origin);
          context.assertTrue(
              CamouflageTestSupport.lookAt(context, door.posAt(0, 0)).isOf(Blocks.STONE),
              "grass should not copy with tinted blocks off");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLookFollowsTheLeafOpenAndShut(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 3, 2);
    CamouflageTestSupport.paintJambs(context, origin, 3, 2, Blocks.BRICKS);
    final DoorStructure door = CamouflageTestSupport.place(context, origin);
    CamouflageLooks.setCell(
        context.getWorld(), door, door.posAt(2, 1), Blocks.OAK_PLANKS.getDefaultState());

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.openPosAt(2, 1)).isOf(Blocks.OAK_PLANKS),
        "the free cell should carry its look open");

    DoorStructureToggle.setOpen(context.getWorld(), door, false, null);
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(2, 1)).isOf(Blocks.OAK_PLANKS),
        "the free cell should carry its look shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSavedLookComesBackFromDisk(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 2, 2);
    final BlockPos origin = door.origin();
    final DoorAttachmentStore<LookGrid<BlockState>> store =
        CamouflageLooks.store(context.getWorld());

    final NbtCompound saved =
        store.writeNbt(
            new NbtCompound(), context.getWorld().getRegistryManager().getOps(NbtOps.INSTANCE));
    final DoorAttachmentStore<LookGrid<BlockState>> loaded =
        DoorAttachmentStore.fromNbt(
            CamouflageLooks.TYPE,
            saved,
            context.getWorld().getRegistryManager().getOps(NbtOps.INSTANCE));

    context.assertTrue(
        loaded.get(origin).equals(store.get(origin)), "the look should survive a save and load");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakUseWithABlockSetsOneCellAndKeepsTheItem(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 2, 2);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final ItemStack held = new ItemStack(Items.MOSSY_COBBLESTONE, 5);

    final ActionResult result = sneakUse(context, player, door.posAt(1, 1), held);

    context.assertTrue(result == ActionResult.SUCCESS, "picking a look should claim the click");
    context.assertTrue(held.getCount() == 5, "the item should not be used up");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(1, 1)).isOf(Blocks.MOSSY_COBBLESTONE),
        "the clicked cell should change");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.posAt(0, 0)).isOf(Blocks.STONE),
        "other cells should keep their look");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockInHandWinsOverAKeyInTheInventory(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final BlockPos anchor = door.origin();
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true));
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player
        .getInventory()
        .setStack(KEY_SLOT, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));

    sneakUse(context, player, anchor, new ItemStack(Items.BRICKS));

    context.assertTrue(
        DoorLocks.at(context.getWorld(), anchor).orElseThrow().locked(),
        "the lock should stay as it was");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, anchor).isOf(Blocks.BRICKS), "the look should set");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDoorRefusesARepaintWithoutItsKey(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final BlockPos anchor = door.origin();
    final DoorLock lock = new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true);
    DoorLocks.put(context.getWorld(), anchor, lock);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final ItemStack held = new ItemStack(Items.BRICKS);

    final ActionResult repaint = sneakUse(context, player, anchor, held);
    final ActionResult ordinary = sneakUse(context, player, anchor, ItemStack.EMPTY);

    context.assertTrue(repaint == ordinary, "it should answer as any use of a locked door does");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, anchor).isOf(Blocks.STONE),
        "the look should not change");
    context.assertTrue(held.getCount() == 1, "the block should stay in hand");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), anchor).orElseThrow().equals(lock),
        "the lock should stay as it was");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnlockedDoorTakesARepaintWithoutAKey(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final BlockPos anchor = door.origin();
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false));

    sneakUse(context, DoorTestSupport.survivalPlayer(context), anchor, new ItemStack(Items.BRICKS));

    context.assertTrue(
        CamouflageTestSupport.lookAt(context, anchor).isOf(Blocks.BRICKS), "the look should set");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aNonCubeItemOperatesTheLockAsUsual(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final BlockPos anchor = door.origin();
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true));
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player
        .getInventory()
        .setStack(KEY_SLOT, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));

    sneakUse(context, player, anchor, new ItemStack(Items.TORCH));

    context.assertFalse(
        DoorLocks.at(context.getWorld(), anchor).orElseThrow().locked(),
        "a torch should fall through to the key");
    context.assertTrue(
        CamouflageTestSupport.lookAt(context, anchor).isOf(Blocks.STONE),
        "a torch should not change the look");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pickingByHandCanBeSwitchedOff(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    withCamouflage(
        camouflage -> camouflage.withPickByHand(false),
        () -> {
          sneakUse(context, player, door.origin(), new ItemStack(Items.BRICKS));
          context.assertTrue(
              CamouflageTestSupport.lookAt(context, door.origin()).isOf(Blocks.STONE),
              "the look should not change with picking off");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersPickingInOneTickLeaveOneLookAndBothItems(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final ItemStack first = new ItemStack(Items.BRICKS);
    final ItemStack second = new ItemStack(Items.OAK_PLANKS);

    sneakUse(context, DoorTestSupport.survivalPlayer(context), door.origin(), first);
    sneakUse(context, DoorTestSupport.survivalPlayer(context), door.origin(), second);

    context.assertTrue(
        CamouflageTestSupport.lookAt(context, door.origin()).isOf(Blocks.OAK_PLANKS),
        "the later use should win");
    context.assertTrue(first.getCount() == 1 && second.getCount() == 1, "neither item is spent");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingGivesOneDoorAndForgetsTheLook(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 3, 3);
    final BlockPos origin = door.origin();
    final BlockState cell = context.getWorld().getBlockState(door.posAt(1, 1));

    final PlayerEntity breaker = DoorTestSupport.survivalPlayer(context);
    breaker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));

    cell.getBlock().onBreak(context.getWorld(), door.posAt(1, 1), cell, breaker);

    final List<ItemEntity> drops =
        context.getWorld().getEntitiesByClass(ItemEntity.class, context.getTestBox(), item -> true);
    context.assertTrue(drops.size() == 1, "one door should drop, not " + drops.size());
    context.assertTrue(
        drops.get(0).getStack().getCount() == 1
            && Registries.ITEM
                .getId(drops.get(0).getStack().getItem())
                .getPath()
                .equals(CamouflageTestSupport.STYLE),
        "the drop should be one camouflage door");
    context.assertTrue(
        drops.get(0).getStack().getComponentChanges().isEmpty(), "the look is not kept");
    context.assertTrue(
        CamouflageLooks.store(context.getWorld()).get(origin).isEmpty(),
        "the look should leave with the door");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondClientHearsOfEveryChangeAndAJoinerGetsItAll(final TestContext context) {
    final List<CamouflageSyncPayload> sent = new ArrayList<>();
    final ConnectedTestPlayer watcher = ConnectedTestPlayer.join(context);
    final CamouflageBroadcaster broadcaster =
        new CamouflageBroadcaster(
            (player, payload) -> {
              if (player == watcher.player()) {
                sent.add(payload);
              }
            });
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 2, 2);
    final CamouflageEntry entry =
        new CamouflageEntry(
            door.origin(),
            List.of(
                new CamouflageCell(door.origin(), door.origin(), Blocks.BRICKS.getDefaultState())));

    broadcaster.changed(context.getWorld(), entry);

    context.assertTrue(sent.size() == 1, "a change should reach the other client");
    context.assertFalse(sent.get(0).replacesEverything(), "a change is a delta");

    broadcaster.sendSnapshot(watcher.player());

    final CamouflageSyncPayload snapshot = sent.get(1);
    context.assertTrue(snapshot.replacesEverything(), "a snapshot replaces what the client knew");
    context.assertTrue(
        snapshot.entries().stream()
            .anyMatch(
                known ->
                    known.origin().equals(door.origin()) && known.cells().size() == door.size()),
        "a joining client should get every cell of the door");
    ConnectedTestPlayer.finish(context, watcher.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKnockIsTheCopiedBlockAtAHollowPitch(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 1, 2);
    CamouflageTestSupport.paintJambs(context, origin, 1, 2, Blocks.OAK_PLANKS);
    context.setBlockState(origin.up(2), Blocks.OAK_PLANKS);
    final DoorStructure door = CamouflageTestSupport.place(context, origin);
    final BlockPos stand = origin.south();
    final ConnectedTestPlayer knocker =
        ConnectedTestPlayer.join(context).standingAt(context, stand).inSurvival();
    knocker.forgetReceived();

    DoorKnocking.knockIfAllowed(context.getWorld(), knocker.player(), door.origin());

    final List<RangedSoundPayload> heard = KnockTestSupport.heardAt(context, knocker, origin);
    context.assertTrue(heard.size() == 1, "one knock should be heard");
    context.assertEquals(
        Blocks.OAK_PLANKS.getDefaultState().getSoundGroup().getHitSound().getId(),
        heard.get(0).sound(),
        "a knock should use the copied block's sound");
    context.assertTrue(
        heard.get(0).pitch() < DoorKnocking.LOWEST_PITCH, "a knock should sound hollow");
    ConnectedTestPlayer.finish(context, knocker.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void placingOneEarnsNowYouSeeMe(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, CamouflageTestSupport.FACING, 1, 2);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, origin.south(3));
    final ItemStack stack = new ItemStack(DoorTestSupport.doorNamed(CamouflageTestSupport.STYLE));
    player.setYaw(CamouflageTestSupport.FACING.asRotation());
    player.setStackInHand(Hand.MAIN_HAND, stack);
    final BlockPos absolute = context.getAbsolutePos(origin);

    ((BlockItem) stack.getItem())
        .place(
            new ItemPlacementContext(
                context.getWorld(),
                player,
                Hand.MAIN_HAND,
                stack,
                new BlockHitResult(Vec3d.ofCenter(absolute), Direction.UP, absolute, false)));

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "now_you_see_me"),
        "placing a camouflage door should earn Now You See Me");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void lockingOneShutEarnsNothingToSeeHere(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final ServerPlayerEntity player =
        AdvancementTestSupport.survivorAt(
            context, DoorTestSupport.relative(context, door.origin()).south(3));

    LockAdvancements.credit(context.getWorld(), door.origin(), player, LockOutcome.LOCKED);

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "nothing_to_see_here"),
        "locking a shut camouflage door should earn Nothing To See Here");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void lockingOneOpenEarnsNothing(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
    final ServerPlayerEntity player =
        AdvancementTestSupport.survivorAt(
            context, DoorTestSupport.relative(context, door.origin()).south(3));

    LockAdvancements.credit(context.getWorld(), door.origin(), player, LockOutcome.LOCKED);

    context.assertFalse(
        AdvancementTestSupport.earned(context, player, "nothing_to_see_here"),
        "only a shut door counts");
    ConnectedTestPlayer.finish(context, player);
  }
}
