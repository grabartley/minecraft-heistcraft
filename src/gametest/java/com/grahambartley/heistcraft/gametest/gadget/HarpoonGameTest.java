package com.grahambartley.heistcraft.gametest.gadget;

import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.FLIGHT;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.fireAt;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.flying;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.lying;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.survivor;

import com.grahambartley.heistcraft.gadget.HarpoonEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.stun.Stuns;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HarpoonGameTest implements FabricGameTest {

  private static final String TEMPLATE = FirearmTestSupport.TEMPLATE;
  private static final String BATCH = "harpoon-gun";
  private static final BlockPos WEST_POST = new BlockPos(0, 4, 4);
  private static final BlockPos EAST_POST = new BlockPos(8, 4, 4);

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  private static List<HarpoonEntity> strung(final TestContext context) {
    return flying(context, HarpoonEntity.class).stream().filter(HarpoonEntity::strung).toList();
  }

  private static void reelIn(final TestContext context, final Consumer<MobEntity> before) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    before.accept(cow);
    fireAt(
        context,
        shooter,
        Firearm.HARPOON_GUN,
        cow,
        () ->
            TestWaits.when(
                context,
                FLIGHT + 20,
                () -> cow.distanceTo(shooter) <= 2.0,
                "The cow should be pulled in",
                () -> {
                  context.assertEquals(cow.getHealth(), FirearmTestSupport.ROOMY_HEALTH, "health");
                  TestWaits.when(
                      context,
                      5,
                      () -> lying(context, Round.HARPOON) == 1,
                      "The harpoon should drop at the end of the pull",
                      () -> ConnectedTestPlayer.finish(context, shooter));
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aHarpoonReelsAMobToTheShooter(final TestContext context) {
    reelIn(context, cow -> {});
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aHarpoonReelsAMobThatIsOutCold(final TestContext context) {
    reelIn(
        context,
        cow -> {
          Stuns.knockOut(cow, Stuns.SUBDUED_TICKS);
          cow.setAiDisabled(false);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aStuckHarpoonIsPickedBackUp(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    context.setBlockState(WEST_POST, Blocks.STONE);
    fireAt(
        context,
        shooter,
        Firearm.HARPOON_GUN,
        WEST_POST,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () -> flying(context, HarpoonEntity.class).stream().anyMatch(HarpoonEntity::stuck),
                "The harpoon should stick in the post",
                () -> {
                  flying(context, HarpoonEntity.class).getFirst().onPlayerCollision(shooter);
                  context.assertEquals(
                      shooter.getInventory().count(Gunsmithing.round(Round.HARPOON)),
                      1,
                      "harpoons in hand");
                  context.assertTrue(
                      flying(context, HarpoonEntity.class).isEmpty(), "The post should be bare");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aSavedZiplineComesDownWhenItsTimeIsUp(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    stringALine(
        context,
        shooter,
        () -> {
          for (final HarpoonEntity harpoon : strung(context)) {
            final NbtCompound saved = harpoon.writeNbt(new NbtCompound());
            context.assertEquals(
                saved.getLong("strung_until") / 20L,
                (context.getWorld().getTime() + HarpoonEntity.STRUNG_TICKS) / 20L,
                "seconds the line hangs until");
            saved.putLong("strung_until", context.getWorld().getTime() + 3L);
            harpoon.readNbt(saved);
          }
          context.assertEquals(strung(context).size(), 2, "ends still strung after a reload");
          context.waitAndRun(
              6,
              () -> {
                context.assertEquals(strung(context).size(), 0, "ends left strung");
                context.assertEquals(lying(context, Round.HARPOON), 2, "harpoons dropped");
                ConnectedTestPlayer.finish(context, shooter);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aHarpoonFetchesADroppedItem(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final ItemEntity gold = context.spawnItem(Items.GOLD_INGOT, ACROSS_THE_PAD);
    gold.setVelocity(Vec3d.ZERO);
    gold.setPickupDelayInfinite();
    fireAt(
        context,
        shooter,
        Firearm.HARPOON_GUN,
        gold,
        () ->
            TestWaits.when(
                context,
                FLIGHT + 25,
                () -> gold.distanceTo(shooter) <= 2.0,
                "The gold should be pulled in",
                () -> ConnectedTestPlayer.finish(context, shooter)));
  }

  private static void stringALine(
      final TestContext context, final ServerPlayerEntity shooter, final Runnable then) {
    context.setBlockState(WEST_POST, Blocks.STONE);
    context.setBlockState(EAST_POST, Blocks.STONE);
    fireAt(
        context,
        shooter,
        Firearm.HARPOON_GUN,
        WEST_POST,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () -> flying(context, HarpoonEntity.class).stream().anyMatch(HarpoonEntity::stuck),
                "The first harpoon should stick in the post",
                () ->
                    fireAt(
                        context,
                        shooter,
                        Firearm.HARPOON_GUN,
                        EAST_POST,
                        () ->
                            TestWaits.when(
                                context,
                                FLIGHT,
                                () -> strung(context).size() == 2,
                                "Two harpoons should string a line",
                                then))));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void twoHarpoonsStringALineThatCarriesAPlayer(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    stringALine(
        context,
        shooter,
        () -> {
          final HarpoonEntity east =
              strung(context).stream()
                  .filter(harpoon -> harpoon.rope().x < 0.0)
                  .findFirst()
                  .orElseThrow();
          final Vec3d far = east.ropePoint().add(east.rope());
          east.interact(shooter, Hand.MAIN_HAND);
          context.assertTrue(shooter.hasVehicle(), "The player should hang from the line");
          TestWaits.when(
              context,
              40,
              () -> !shooter.hasVehicle(),
              "The ride should end",
              () -> {
                context.assertTrue(
                    shooter.getPos().subtract(far).horizontalLength() < 0.7,
                    "The player should reach the far end, not " + shooter.getPos() + " of " + far);
                ConnectedTestPlayer.finish(context, shooter);
              });
        });
  }
}
