package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.advancement.DoorbellGetaway;
import com.grahambartley.heistcraft.advancement.DoorbellGetaways;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.knock.DoorKnocking;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class AdvancementCriteriaGameTest implements FabricGameTest {

  private static final String BATCH = "advancement-criteria";
  private static final String FRAME = LockTestSupport.FRAME_TEMPLATE;
  private static final String PAD = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 40;
  private static final int GETAWAY_TICK_LIMIT = 140;
  private static final Direction FACING = Direction.NORTH;
  private static final BlockPos STAND = KnockTestSupport.BESIDE_THE_DOOR;
  private static final BlockPos WALL = new BlockPos(2, 1, 1);
  private static final BlockPos BELL = WALL.south();
  private static final int RUN_AWAY = 20;

  private record Placement(String style, int width, int height, List<String> earned) {}

  private record Motion(String style, String criterion) {}

  private static final List<String> SIZED =
      List.of("it_fits", "go_big_or_go_home", "double_trouble");

  private static List<Placement> placements() {
    return List.of(
        new Placement("glass_door", 1, 2, List.of()),
        new Placement("glass_door", 2, 2, List.of("it_fits", "double_trouble")),
        new Placement("glass_door", 3, 2, List.of("it_fits")),
        new Placement("curtain_door", 5, 5, List.of("it_fits", "go_big_or_go_home")));
  }

  private static List<Motion> motions() {
    return List.of(
        new Motion("glass_door", "swing"),
        new Motion("shoji_door", "slide"),
        new Motion("portcullis_door", "rise"),
        new Motion("curtain_door", "part"),
        new Motion("drawbridge_door", "lower"));
  }

  @CustomTestProvider
  public Collection<TestFunction> placingADoorCreditsItsSize() {
    return placements().stream()
        .map(
            placement ->
                new TestFunction(
                    BATCH,
                    "advancementcriteriagametest.placed."
                        + placement.style()
                        + "."
                        + placement.width()
                        + "x"
                        + placement.height(),
                    FRAME,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> placingCredits(context, placement)))
        .toList();
  }

  private void placingCredits(final TestContext context, final Placement placement) {
    final BlockPos origin =
        DoorTestSupport.buildWall(context, FACING, placement.width(), placement.height());
    final ServerPlayerEntity player = placer(context);
    final ItemStack stack = new ItemStack(DoorTestSupport.doorNamed(placement.style()));
    player.setYaw(FACING.asRotation());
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

    for (final String advancement : SIZED) {
      context.assertTrue(
          AdvancementTestSupport.earned(context, player, advancement)
              == placement.earned().contains(advancement),
          placement + " got " + advancement + " wrong");
    }
    ConnectedTestPlayer.finish(context, player);
  }

  @CustomTestProvider
  public Collection<TestFunction> openingADoorCreditsItsMotion() {
    return motions().stream()
        .map(
            motion ->
                new TestFunction(
                    BATCH,
                    "advancementcriteriagametest.opened." + motion.criterion(),
                    FRAME,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> openingCredits(context, motion)))
        .toList();
  }

  private void openingCredits(final TestContext context, final Motion motion) {
    final DoorStructure door = standing(context, motion.style());
    final ServerPlayerEntity player = placer(context);

    context.assertTrue(
        DoorStructureToggle.setOpen(context.getWorld(), door, true, player),
        "The " + motion.style() + " should open");

    final var progress = AdvancementTestSupport.progress(context, player, "all_the_moves");
    context.assertTrue(
        progress.getCriterionProgress(motion.criterion()).isObtained(),
        "Opening a " + motion.style() + " should count as " + motion.criterion());
    context.assertTrue(
        progress.getProgressBarFraction() != null, "All The Moves should show its progress");
    context.assertFalse(progress.isDone(), "One motion is not all of them");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = FRAME, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorOpenedByRedstoneCreditsNobody(TestContext context) {
    final DoorStructure door = standing(context, "glass_door");
    final ServerPlayerEntity player = placer(context);

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);

    context.assertFalse(
        AdvancementTestSupport.progress(context, player, "all_the_moves").isAnyObtained(),
        "No player opened that door");
    ConnectedTestPlayer.finish(context, player);
  }

  @CustomTestProvider
  public Collection<TestFunction> craftingAnyDoorIsDoorToDoor() {
    return List.of("glass_door", "saloon_door").stream()
        .map(
            style ->
                new TestFunction(
                    BATCH,
                    "advancementcriteriagametest.crafted." + style,
                    FabricGameTest.EMPTY_STRUCTURE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> {
                      final ServerPlayerEntity player = placer(context);
                      new ItemStack(DoorTestSupport.doorNamed(style))
                          .onCraftByPlayer(context.getWorld(), player, 1);
                      context.assertTrue(
                          AdvancementTestSupport.earned(context, player, "door_to_door"),
                          "Crafting a " + style + " should count");
                      ConnectedTestPlayer.finish(context, player);
                    }))
        .toList();
  }

  @GameTest(templateName = PAD, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKnockCreditsTheKnockerAndNobodyElse(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, KnockTestSupport.DOOR);
    final ServerPlayerEntity knocker = AdvancementTestSupport.survivorAt(context, STAND);
    final ServerPlayerEntity bystander = AdvancementTestSupport.survivorAt(context, STAND.south());

    DoorKnocking.knockIfAllowed(
        context.getWorld(), knocker, context.getAbsolutePos(KnockTestSupport.DOOR));

    context.assertTrue(
        AdvancementTestSupport.earned(context, knocker, "anybody_home"),
        "The knocker should earn Anybody Home?");
    context.assertFalse(
        AdvancementTestSupport.earned(context, bystander, "anybody_home"),
        "A bystander did not knock");
    AdvancementTestSupport.leave(context, bystander);
    ConnectedTestPlayer.finish(context, knocker);
  }

  @GameTest(templateName = PAD, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersPressingOneBellInATickCreditOnlyTheOneWhoRangIt(TestContext context) {
    hangBell(context);
    final ServerPlayerEntity first = AdvancementTestSupport.survivorAt(context, STAND);
    final ServerPlayerEntity second = AdvancementTestSupport.survivorAt(context, STAND.south());

    context.useBlock(BELL, first);
    context.useBlock(BELL, second);

    context.assertTrue(
        AdvancementTestSupport.earned(context, first, "ding_dong"), "The first press rang it");
    context.assertFalse(
        AdvancementTestSupport.earned(context, second, "ding_dong"),
        "The second press met a button already down");
    AdvancementTestSupport.leave(context, second);
    ConnectedTestPlayer.finish(context, first);
  }

  @GameTest(templateName = PAD, batchId = BATCH, tickLimit = GETAWAY_TICK_LIMIT)
  public void runningFromADoorbellInTimeIsDingDongDitch(TestContext context) {
    hangBell(context);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, STAND);

    context.useBlock(BELL, player);
    context.runAtTick(5, () -> flee(context, player));
    context.runAtTick(
        10,
        () -> {
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, "ding_dong_ditch"),
              "Getting away in time should earn Ding Dong Ditch");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = PAD, batchId = BATCH, tickLimit = GETAWAY_TICK_LIMIT)
  public void runningTooLateIsNotDingDongDitch(TestContext context) {
    hangBell(context);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, STAND);
    final int tooLate = (int) DoorbellGetaway.WINDOW_TICKS + 5;

    context.useBlock(BELL, player);
    context.runAtTick(tooLate, () -> flee(context, player));
    context.runAtTick(
        tooLate + 5,
        () -> {
          context.assertFalse(
              AdvancementTestSupport.earned(context, player, "ding_dong_ditch"),
              "Five seconds is the limit");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = PAD, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void standingAroundIsNotDingDongDitch(TestContext context) {
    hangBell(context);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, STAND);

    context.useBlock(BELL, player);
    context.runAtTick(
        10,
        () -> {
          context.assertFalse(
              AdvancementTestSupport.earned(context, player, "ding_dong_ditch"), "Nobody ran away");
          DoorbellGetaways.shared().clear();
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void onlyTheKeyThatFillsTheRingIsHeadJanitor(TestContext context) {
    final ServerPlayerEntity player = placer(context);
    final int capacity = ServerConfigHolder.current().locks().keyringCapacity();
    final ItemStack ring = new ItemStack(LockItems.keyring());

    for (int key = 0; key < capacity; key++) {
      context.assertFalse(
          AdvancementTestSupport.earned(context, player, "head_janitor"),
          "The ring holds only " + key + " keys so far");
      final Slot slot =
          new Slot(
              new SimpleInventory(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST)),
              0,
              0,
              0);
      ring.getItem().onStackClicked(ring, slot, ClickType.RIGHT, player);
    }

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "head_janitor"),
        "A full ring should earn Head Janitor");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void copyingAKeyOfAnyMetalIsSeeingDouble(TestContext context) {
    final ServerPlayerEntity player = placer(context);
    final var recipe =
        context
            .getWorld()
            .getRecipeManager()
            .get(Identifier.of(HeistCraft.MOD_ID, "copper_key_copy"))
            .orElseThrow();

    player.onRecipeCrafted(recipe, List.of());

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "seeing_double"),
        "A copied key should earn Seeing Double");
    ConnectedTestPlayer.finish(context, player);
  }

  private static DoorStructure standing(final TestContext context, final String style) {
    final BaseDoorBlock block = DoorTestSupport.multiBlockDoorNamed(style);
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 2);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 1, 2);
    return DoorStructurePlacer.place(
            context.getWorld(),
            block,
            block.planStructure(context.getWorld(), opening, true, opening.origin()))
        .orElseThrow(() -> new IllegalStateException(style + " should place"));
  }

  private static ServerPlayerEntity placer(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().player();
  }

  private static void flee(final TestContext context, final ServerPlayerEntity player) {
    final Vec3d bell = Vec3d.ofCenter(context.getAbsolutePos(BELL));
    player.refreshPositionAndAngles(bell.x + RUN_AWAY, bell.y, bell.z, 0.0f, 0.0f);
  }

  private static void hangBell(final TestContext context) {
    context.setBlockState(WALL, Blocks.STONE);
    final BlockState bell =
        Doorbells.block()
            .getDefaultState()
            .with(ButtonBlock.FACE, BlockFace.WALL)
            .with(ButtonBlock.FACING, Direction.SOUTH);
    context.setBlockState(BELL, bell);
  }
}
