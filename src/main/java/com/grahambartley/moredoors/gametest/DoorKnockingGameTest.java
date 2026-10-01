package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.SoundReach;
import com.grahambartley.moredoors.knock.DoorKnocking;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.structure.DoorStructure;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

public final class DoorKnockingGameTest implements FabricGameTest {

  private static final String BATCH = "door-knocking";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 40;
  private static final int BREAKING_TICK_LIMIT = 160;
  private static final int HOLD_TICKS = 100;
  private static final int SETTLE_TICKS = 2;
  private static final int OUT_OF_REACH = 8;
  private static final String WOOD = "more-doors:block.door.knock.wood";
  private static final String METAL = "more-doors:block.door.knock.metal";
  private static final String GLASS = "more-doors:block.door.knock.glass";
  private static final String STONE = "more-doors:block.door.knock.stone";
  private static final String AMETHYST = "more-doors:block.door.knock.amethyst";
  private static final String MUFFLED = "more-doors:block.door.knock.muffled";

  private static final BlockPos DOOR = KnockTestSupport.DOOR;

  private record Style(String name, Supplier<Block> block, String knock) {}

  private static List<Style> styles() {
    return List.of(
        new Style("oak", () -> Blocks.OAK_DOOR, WOOD),
        new Style("crimson", () -> Blocks.CRIMSON_DOOR, WOOD),
        new Style("iron", () -> Blocks.IRON_DOOR, METAL),
        new Style("copper", () -> Blocks.COPPER_DOOR, METAL),
        new Style("glass_door", () -> DoorTestSupport.doorNamed("glass_door"), GLASS),
        new Style("windowed_door", () -> DoorTestSupport.doorNamed("windowed_door"), WOOD),
        new Style("gold_door", () -> DoorTestSupport.doorNamed("gold_door"), METAL),
        new Style("barred_door", () -> DoorTestSupport.doorNamed("barred_door"), METAL),
        new Style("deepslate_door", () -> DoorTestSupport.doorNamed("deepslate_door"), STONE),
        new Style("quartz_door", () -> DoorTestSupport.doorNamed("quartz_door"), STONE),
        new Style("saloon_door", () -> DoorTestSupport.doorNamed("saloon_door"), WOOD),
        new Style("tuff_brick_door", () -> DoorTestSupport.doorNamed("tuff_brick_door"), STONE),
        new Style("sandstone_door", () -> DoorTestSupport.doorNamed("sandstone_door"), STONE),
        new Style("prismarine_door", () -> DoorTestSupport.doorNamed("prismarine_door"), STONE),
        new Style("purpur_door", () -> DoorTestSupport.doorNamed("purpur_door"), STONE),
        new Style(
            "gilded_blackstone_door",
            () -> DoorTestSupport.doorNamed("gilded_blackstone_door"),
            STONE),
        new Style("porthole_door", () -> DoorTestSupport.doorNamed("porthole_door"), WOOD),
        new Style("burrow_door", () -> DoorTestSupport.doorNamed("burrow_door"), WOOD),
        new Style("bone_door", () -> DoorTestSupport.doorNamed("bone_door"), STONE),
        new Style("keep_door", () -> DoorTestSupport.doorNamed("keep_door"), WOOD),
        new Style("mushroom_door", () -> DoorTestSupport.doorNamed("mushroom_door"), WOOD),
        new Style("wrought_iron_door", () -> DoorTestSupport.doorNamed("wrought_iron_door"), METAL),
        new Style("ice_door", () -> DoorTestSupport.doorNamed("ice_door"), GLASS),
        new Style("amethyst_door", () -> DoorTestSupport.doorNamed("amethyst_door"), AMETHYST),
        new Style("sculk_door", () -> DoorTestSupport.doorNamed("sculk_door"), MUFFLED),
        new Style("portcullis_door", () -> DoorTestSupport.doorNamed("portcullis_door"), METAL),
        new Style(
            "roller_shutter_door", () -> DoorTestSupport.doorNamed("roller_shutter_door"), METAL));
  }

  @CustomTestProvider
  public Collection<TestFunction> eachDoorKnocksLikeItsMaterial() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final Style style : styles()) {
      tests.add(
          new TestFunction(
              BATCH,
              BATCH + ".material." + style.name(),
              TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              context -> knocksLike(context, style)));
    }
    return tests;
  }

  private static void knocksLike(final TestContext context, final Style style) {
    DoorTestSupport.placeDoor(context, (DoorBlock) style.block().get(), DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, DOOR.south(2));

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, listener, DOOR).equals(List.of(style.knock())),
        style.name()
            + " should knock with "
            + style.knock()
            + ", got "
            + KnockTestSupport.soundsHeardAt(context, listener, DOOR));
    leave(knocker, listener);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theKnockerHearsTheirOwnKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).size() == 1,
        "The knocker should hear the knock too");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDoorStillKnocks(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    LockTestSupport.fit(context, DOOR, true);
    final ConnectedTestPlayer knocker = knocker(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, DOOR.north());

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, listener, DOOR).size() == 1,
        "Someone behind a locked door should hear the knock");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), context.getAbsolutePos(DOOR)).orElseThrow().locked(),
        "Knocking must not unlock the door");
    context.assertFalse(DoorTestSupport.isOpen(context, DOOR), "Knocking must not open the door");
    leave(knocker, listener);
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWideDoorKnocksFromItsTopRow(TestContext context) {
    final DoorStructure door = LockTestSupport.wideDoor(context);
    final BlockPos topCorner =
        door.origin()
            .up(LockTestSupport.WIDE_DOOR_SIZE - 1)
            .subtract(context.getAbsolutePos(BlockPos.ORIGIN));
    final ConnectedTestPlayer knocker = knocker(context, topCorner.south().down(2));
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, topCorner.north(2));

    startHitting(context, knocker.player(), topCorner);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, listener, topCorner).equals(List.of(GLASS)),
        "Any cell of a wide glass door should knock like glass, got " + listener.receivedSounds());
    leave(knocker, listener);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aTapKnocksAndLeavesTheDoorStanding(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    startHitting(context, knocker.player(), DOOR);
    act(context, knocker.player(), DOOR, PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK);

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).size() == 1, "A tap should knock");
    context.assertTrue(
        context.getBlockState(DOOR).getBlock() instanceof DoorBlock,
        "A tap should not break the door");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = BREAKING_TICK_LIMIT)
  public void holdingTheHitStillBreaksTheDoor(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    startHitting(context, knocker.player(), DOOR);

    context.runAtTick(
        HOLD_TICKS,
        () -> {
          knocker.standingAt(context, DOOR.south());
          act(context, knocker.player(), DOOR, PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK);
          context.assertTrue(
              context.getBlockState(DOOR).isAir(),
              "Holding the hit should break the door as it always has");
          leave(knocker);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHitHoldingAnItemDoesNotKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    knocker.player().setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STONE_AXE));

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).isEmpty(),
        "Hitting a door with a tool is breaking it, not knocking");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCreativeHitDoesNotKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, DOOR.north());
    knocker.player().changeGameMode(GameMode.CREATIVE);

    final boolean knocked =
        DoorKnocking.knockIfAllowed(
            context.getWorld(), knocker.player(), context.getAbsolutePos(DOOR));

    context.assertFalse(knocked, "A creative hit breaks the door at once, so it should not knock");
    context.assertTrue(
        KnockTestSupport.heardAt(context, listener, DOOR).isEmpty(), "Nobody should hear a knock");
    leave(knocker, listener);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSpectatorCannotKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    knocker.player().changeGameMode(GameMode.SPECTATOR);

    final boolean knocked =
        DoorKnocking.knockIfAllowed(
            context.getWorld(), knocker.player(), context.getAbsolutePos(DOOR));

    context.assertFalse(knocked, "A spectator cannot touch a door");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHitFromBeyondReachDoesNotKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context, DOOR.south(OUT_OF_REACH));
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, DOOR.south());

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, listener, DOOR).isEmpty(),
        "A client claiming a hit it could not reach should not knock");
    leave(knocker, listener);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAdventurePlayerCannotKnock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    knocker.player().changeGameMode(GameMode.ADVENTURE);

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).isEmpty(),
        "An adventure player may not hit a door, so a claimed hit should not knock");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHitOnAWallDoesNotKnock(TestContext context) {
    context.setBlockState(DOOR, Blocks.OAK_PLANKS);
    final ConnectedTestPlayer knocker = knocker(context);

    startHitting(context, knocker.player(), DOOR);

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).isEmpty(), "Only doors knock");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void knockingSwitchedOffIsSilent(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    KnockTestSupport.withKnocking(
        knocking -> knocking.withKnocks(knocks -> knocks.withEnabled(false)),
        () -> startHitting(context, knocker.player(), DOOR));

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).isEmpty(),
        "An operator who turned knocking off should hear no knocks");
    leave(knocker);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void rapidHitsKnockOnlyOnceInAMoment(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    for (int hit = 0; hit < 5; hit++) {
      DoorKnocking.knockIfAllowed(
          context.getWorld(), knocker.player(), context.getAbsolutePos(DOOR));
    }

    context.assertTrue(
        KnockTestSupport.heardAt(context, knocker, DOOR).size() == 1,
        "Five hits in one tick should knock once, got "
            + KnockTestSupport.heardAt(context, knocker, DOOR).size());
    context.waitAndRun(
        DoorKnocking.TICKS_BETWEEN_KNOCKS + SETTLE_TICKS,
        () -> {
          final boolean knocked =
              DoorKnocking.knockIfAllowed(
                  context.getWorld(), knocker.player(), context.getAbsolutePos(DOOR));
          context.assertTrue(knocked, "A hit after the pause should knock again");
          context.assertTrue(
              KnockTestSupport.heardAt(context, knocker, DOOR).size() == 2,
              "The second knock should be heard, got " + knocker.receivedSounds());
          leave(knocker);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerBeyondTheRadiusHearsNothing(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);
    final ConnectedTestPlayer near = KnockTestSupport.listener(context, DOOR.south(3));
    final ConnectedTestPlayer far = KnockTestSupport.listener(context, DOOR.south(8));

    KnockTestSupport.withKnocking(
        knocking -> knocking.withKnocks(knocks -> knocks.withRadius(5)),
        () -> startHitting(context, knocker.player(), DOOR));

    context.assertTrue(
        KnockTestSupport.heardAt(context, near, DOOR).size() == 1,
        "A player inside the radius should hear the knock");
    context.assertTrue(
        KnockTestSupport.heardAt(context, far, DOOR).isEmpty(),
        "A player outside the radius should hear nothing");
    leave(knocker, near, far);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theKnockCarriesTheConfiguredVolumeAndReach(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ConnectedTestPlayer knocker = knocker(context);

    KnockTestSupport.withKnocking(
        knocking -> knocking.withKnocks(knocks -> knocks.withRadius(12).withVolume(40)),
        () -> startHitting(context, knocker.player(), DOOR));

    final var knocks = KnockTestSupport.heardAt(context, knocker, DOOR);
    context.assertTrue(knocks.size() == 1, "The knock should be heard, got " + knocks);
    final var heard = knocks.get(0);
    context.assertTrue(heard.radius() == 12, "The knock should reach 12 blocks, got " + heard);
    context.assertTrue(
        heard.volume() == SoundReach.gainOf(40), "The knock should play at 40%, got " + heard);
    leave(knocker);
    context.complete();
  }

  private static ConnectedTestPlayer knocker(final TestContext context) {
    return knocker(context, DOOR.south());
  }

  private static ConnectedTestPlayer knocker(final TestContext context, final BlockPos where) {
    final ConnectedTestPlayer knocker =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, where);
    knocker.forgetReceived();
    return knocker;
  }

  private static void startHitting(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relativePos) {
    act(context, player, relativePos, PlayerActionC2SPacket.Action.START_DESTROY_BLOCK);
  }

  private static void act(
      final TestContext context,
      final ServerPlayerEntity player,
      final BlockPos relativePos,
      final PlayerActionC2SPacket.Action action) {
    player.interactionManager.processBlockBreakingAction(
        context.getAbsolutePos(relativePos),
        action,
        Direction.NORTH,
        context.getWorld().getTopY(),
        0);
  }

  private static void leave(final ConnectedTestPlayer... players) {
    for (final ConnectedTestPlayer player : players) {
      player.close();
    }
  }
}
