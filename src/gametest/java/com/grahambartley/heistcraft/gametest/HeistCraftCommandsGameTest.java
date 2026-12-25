package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.shared.config.api.ConfigFiles;
import com.grahambartley.shared.config.api.ConfigValues;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HeistCraftCommandsGameTest implements FabricGameTest {

  private static final String BATCH = "heistcraft-commands";
  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final int TICK_LIMIT = 40;
  private static final String STYLE = "glass_door";
  private static final Direction FACING = Direction.NORTH;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVaultChangeIsSavedAndReachesEveryConnectedPlayer(TestContext context) {
    TestSettings.of(VaultConfig.VAULTS_ENABLED, true)
        .during(
            context,
            () -> {
              try (ConnectedTestPlayer first = ConnectedTestPlayer.join(context);
                  ConnectedTestPlayer second = ConnectedTestPlayer.join(context)) {
                first.listeningTo(ConnectedTestPlayer.SETTINGS).forgetReceived();
                second.listeningTo(ConnectedTestPlayer.SETTINGS).forgetReceived();

                final CommandRun run =
                    CommandRun.execute(
                        context, CommandRun.OPERATOR, "heistcraft vaults vaultsEnabled false");

                context.assertTrue(run.succeeded(), "The command should be accepted, got " + run);
                context.assertFalse(
                    WorldConfig.current().vaults().vaultsEnabled(), "Vaults should be off at once");
                context.assertFalse(
                    savedSettings(context).get(VaultConfig.VAULTS_ENABLED),
                    "The world save should carry the change");
                context.assertEquals(
                    1, first.receivedSettings(), "Updates sent to the first player");
                context.assertEquals(
                    1, second.receivedSettings(), "Updates sent to the second player");
              }
            });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLoweredMaximumAppliesToTheNextPlacementWithoutARestart(TestContext context) {
    atTheUsualSizes(
        context,
        () -> {
          CommandRun.execute(context, CommandRun.OPERATOR, "heistcraft size maxDoorHeight 3");

          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 4);
          final BlockPos absoluteOrigin = context.getAbsolutePos(origin);
          final ActionResult result = placeDoorAt(context, absoluteOrigin);

          context.assertTrue(result == ActionResult.SUCCESS, "The door should still place");
          final DoorStructure placed = structureAt(context, absoluteOrigin);
          context.assertTrue(
              placed.height() == 3,
              "The lowered maximum should bound the next placement, got " + placed.height());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRaisedMinimumRefusesAnOpeningThatWasFineAtTheUsualSizes(TestContext context) {
    atTheUsualSizes(
        context,
        () -> {
          CommandRun.execute(context, CommandRun.OPERATOR, "heistcraft size minDoorHeight 3");

          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 2);
          final ItemStack held = new ItemStack(door().asItem(), 2);
          final ActionResult result =
              DoorTestSupport.placeDoorItem(context, held, context.getAbsolutePos(origin), FACING);

          context.assertTrue(
              result == ActionResult.FAIL, "A doorway below the raised minimum is refused");
          context.assertTrue(held.getCount() == 2, "A refusal should not consume the item");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void loweringTheMaximumLeavesDoorsAlreadyPlacedAlone(TestContext context) {
    atTheUsualSizes(
        context,
        () -> {
          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 4);
          final BlockPos absoluteOrigin = context.getAbsolutePos(origin);
          placeDoorAt(context, absoluteOrigin);
          final DoorStructure placed = structureAt(context, absoluteOrigin);

          CommandRun.execute(context, CommandRun.OPERATOR, "heistcraft size maxDoorHeight 3");

          context.assertTrue(
              structureAt(context, absoluteOrigin).equals(placed),
              "An existing door keeps the shape it was built with");
          for (final BlockPos pos : placed.positions()) {
            context.assertTrue(
                context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock,
                "An existing door should still be whole, missing at " + pos);
          }
          context.assertTrue(
              DoorStructureToggle.setOpen(context.getWorld(), placed, true, null),
              "An existing door should still open after the bounds moved under it");
        });
    context.complete();
  }

  private static void atTheUsualSizes(final TestContext context, final Runnable body) {
    TestSettings.of(
            MultiBlockConfig.MIN_DOOR_HEIGHT, MultiBlockConfig.MIN_DOOR_HEIGHT.defaultValue())
        .and(MultiBlockConfig.MAX_DOOR_HEIGHT, MultiBlockConfig.MAX_DOOR_HEIGHT.defaultValue())
        .during(context, body);
  }

  private static ConfigValues savedSettings(final TestContext context) {
    return ConfigFiles.loadWorld(
        HeistCraftConfig.SPEC, context.getWorld().getServer().getSavePath(WorldSavePath.ROOT));
  }

  private static BaseDoorBlock door() {
    return DoorTestSupport.multiBlockDoorNamed(STYLE);
  }

  private static ActionResult placeDoorAt(final TestContext context, final BlockPos absolutePos) {
    return DoorTestSupport.placeDoorItem(
        context, new ItemStack(door().asItem(), 1), absolutePos, FACING);
  }

  private static DoorStructure structureAt(final TestContext context, final BlockPos absolutePos) {
    final Optional<DoorStructure> placed = DoorStructures.at(context.getWorld(), absolutePos);
    return placed.orElseThrow(
        () -> new IllegalStateException("No door structure at " + absolutePos));
  }
}
