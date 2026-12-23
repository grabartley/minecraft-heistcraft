package com.grahambartley.heistcraft.gametest.gadget;

import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.explosive.GrenadeEntity;
import com.grahambartley.heistcraft.gadget.FlareEntity;
import com.grahambartley.heistcraft.gadget.HarpoonEntity;
import com.grahambartley.heistcraft.gadget.NetEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.plan.GuardMarking;
import com.grahambartley.heistcraft.stun.Pins;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.api.GunContents;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class UtilityGunsGameTest implements FabricGameTest {

  private static final String TEMPLATE = FirearmTestSupport.TEMPLATE;
  private static final String BATCH = "utility-guns";
  private static final int FLIGHT = 20;
  private static final BlockPos ACROSS_THE_PAD = new BlockPos(4, 1, 7);
  private static final BlockPos BACKSTOP = new BlockPos(4, 2, 5);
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

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context, "gadget-shooter")
        .inSurvival()
        .standingAt(context, FirearmTestSupport.SHOOTER)
        .player();
  }

  private static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final Entity target,
      final Runnable then) {
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(gun),
        () -> target.getBoundingBox().getCenter(),
        then);
  }

  private static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final BlockPos target,
      final Runnable then) {
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(gun),
        () -> context.getAbsolute(Vec3d.ofCenter(target)),
        then);
  }

  private static <E extends Entity> List<E> flying(final TestContext context, final Class<E> type) {
    return context
        .getWorld()
        .getEntitiesByClass(type, context.getTestBox().expand(1.0), Entity::isAlive);
  }

  private static int lying(final TestContext context, final Round round) {
    return (int)
        flying(context, ItemEntity.class).stream()
            .filter(drop -> drop.getStack().isOf(Gunsmithing.round(round)))
            .count();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 160)
  public void aNetHoldsAMobForFourSecondsUnharmed(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    fireAt(
        context,
        shooter,
        Firearm.NET_LAUNCHER,
        cow,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () -> Pins.holds(cow),
                "The net should wrap the cow",
                () -> {
                  final long wrapped = context.getWorld().getTime();
                  context.assertEquals(cow.getHealth(), FirearmTestSupport.ROOMY_HEALTH, "health");
                  context.assertEquals(
                      flying(context, NetEntity.class).size(), 1, "nets on the cow");
                  TestWaits.when(
                      context,
                      NetEntity.PINNED_TICKS + 2,
                      () -> !Pins.isPinned(cow),
                      "The cow should get free",
                      () -> {
                        context.assertEquals(
                            context.getWorld().getTime() - wrapped,
                            (long) NetEntity.PINNED_TICKS,
                            "ticks in the net");
                        context.waitAndRun(
                            2,
                            () -> {
                              context.assertEquals(
                                  flying(context, NetEntity.class).size(), 0, "nets left");
                              ConnectedTestPlayer.finish(context, shooter);
                            });
                      });
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aNettedBossIsSlowedByHalfInstead(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity auditor =
        FirearmTestSupport.roomy(context, VaultEnemies.AUDITOR, ACROSS_THE_PAD);
    fireAt(
        context,
        shooter,
        Firearm.NET_LAUNCHER,
        auditor,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () -> Pins.isPinned(auditor),
                "The net should catch the Auditor",
                () -> {
                  context.assertFalse(Pins.holds(auditor), "A boss is never held still");
                  final double before = auditor.getX();
                  auditor.move(MovementType.SELF, new Vec3d(0.5, 0.0, 0.0));
                  context.assertTrue(
                      Math.abs(auditor.getX() - before - 0.25) < 1.0e-6,
                      "Half a block of walking should cover a quarter, not "
                          + (auditor.getX() - before));
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aHarpoonReelsAMobToTheShooter(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    context.runAtEveryTick(() -> cow.move(MovementType.SELF, cow.getVelocity()));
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void twoHarpoonsStringALineThatCarriesAPlayer(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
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
                                () -> {
                                  final HarpoonEntity east =
                                      strung(context).stream()
                                          .filter(harpoon -> harpoon.rope().x < 0.0)
                                          .findFirst()
                                          .orElseThrow();
                                  final Vec3d far = east.ropePoint().add(east.rope());
                                  east.interact(shooter, Hand.MAIN_HAND);
                                  context.assertTrue(
                                      shooter.hasVehicle(), "The player should hang from the line");
                                  TestWaits.when(
                                      context,
                                      40,
                                      () -> !shooter.hasVehicle(),
                                      "The ride should end",
                                      () -> {
                                        context.assertTrue(
                                            shooter.getPos().subtract(far).horizontalLength() < 0.7,
                                            "The player should reach the far end, not "
                                                + shooter.getPos()
                                                + " of "
                                                + far);
                                        ConnectedTestPlayer.finish(context, shooter);
                                      });
                                }))));
  }

  private static List<HarpoonEntity> strung(final TestContext context) {
    return flying(context, HarpoonEntity.class).stream().filter(HarpoonEntity::strung).toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aFlareLightsGlowsAndDazzlesThenGoesOut(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final BlockPos lit = BACKSTOP.north();
    context.setBlockState(BACKSTOP, Blocks.STONE);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, new BlockPos(6, 1, 3));
    final MobEntity golem =
        FirearmTestSupport.roomy(context, EntityType.IRON_GOLEM, new BlockPos(2, 1, 2));
    golem.lookAt(EntityAnchor.EYES, context.getAbsolute(Vec3d.ofCenter(lit)));
    golem.setBodyYaw(golem.getYaw());
    fireAt(
        context,
        shooter,
        Firearm.FLARE_GUN,
        BACKSTOP,
        () ->
            TestWaits.when(
                context,
                FLIGHT + 10,
                () -> cow.isGlowing() && Stuns.isBlind(golem),
                "The flare should show the cow and blind the golem",
                () -> {
                  context.assertTrue(
                      context.getBlockState(lit).isOf(Blocks.LIGHT)
                          && context.getBlockState(lit).get(LightBlock.LEVEL_15) == 15,
                      "The flare should give full light where it sticks");
                  flying(context, FlareEntity.class).forEach(Entity::discard);
                  context.assertTrue(
                      context.getBlockState(lit).isAir(), "No light should be left behind");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aPaintPelletMarksItsTargetUnharmed(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    fireAt(
        context,
        shooter,
        Firearm.PAINT_MARKER,
        cow,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () -> GuardMarking.seenBy(shooter).contains(cow.getId()),
                "The shooter should see the cow marked",
                () -> {
                  context.assertEquals(cow.getHealth(), FirearmTestSupport.ROOMY_HEALTH, "health");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aGasLauncherLobsASleepGasGrenade(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final ItemStack gun = new ItemStack(Gunsmithing.gun(Firearm.GAS_LAUNCHER));
    GunContents.loaded(new ItemStack(Explosives.grenade(Grenade.SLEEP_GAS)), List.of()).putIn(gun);
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        gun,
        () -> context.getAbsolute(Vec3d.ofCenter(BACKSTOP)),
        () -> {
          final List<GrenadeEntity> grenades = flying(context, GrenadeEntity.class);
          context.assertEquals(grenades.size(), 1, "grenades in the air");
          final GrenadeEntity grenade = grenades.getFirst();
          context.assertEquals(grenade.grenade().orElseThrow(), Grenade.SLEEP_GAS, "the grenade");
          context.assertTrue(grenade.getVelocity().z > 1.0, "The launcher should throw it hard");
          grenade.discard();
          ConnectedTestPlayer.finish(context, shooter);
        });
  }
}
