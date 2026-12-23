package com.grahambartley.heistcraft.gametest.gadget;

import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.FLIGHT;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.fireAt;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.flying;
import static com.grahambartley.heistcraft.gametest.gadget.GadgetTestSupport.survivor;

import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.explosive.GrenadeEntity;
import com.grahambartley.heistcraft.gadget.FlareEntity;
import com.grahambartley.heistcraft.gadget.Gadgets;
import com.grahambartley.heistcraft.gadget.NetEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.WaterTank;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.network.GuardMarksPayload;
import com.grahambartley.heistcraft.plan.GuardMarking;
import com.grahambartley.heistcraft.sound.GadgetSoundEvents;
import com.grahambartley.heistcraft.stun.Pins;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.api.GunContents;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class UtilityGunsGameTest implements FabricGameTest {

  private static final String TEMPLATE = FirearmTestSupport.TEMPLATE;
  private static final String BATCH = "utility-guns";
  private static final int JOIN_PROTECTION_TICKS = 62;
  private static final double BESIDE_THE_LINE = 1.0;
  private static final double BEHIND_THE_WALL = 1.14;
  private static final double CLEAR_SKY = 60.0;
  private static final double EYES_ABOVE_GROUND = 1.52;
  private static final float LONGEST_THROW_PITCH = -28.0f;
  private static final BlockPos BACKSTOP = new BlockPos(4, 2, 5);

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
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

  private static void netABailiff(
      final TestContext context, final float yaw, final boolean caught) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity bailiff =
        FirearmTestSupport.roomy(context, VaultEnemies.BAILIFF, ACROSS_THE_PAD);
    bailiff.setYaw(yaw);
    bailiff.setBodyYaw(yaw);
    bailiff.setHeadYaw(yaw);
    fireAt(
        context,
        shooter,
        Firearm.NET_LAUNCHER,
        bailiff,
        () ->
            context.waitAndRun(
                FLIGHT,
                () -> {
                  context.assertEquals(
                      Pins.holds(bailiff), caught, "whether the net caught the Bailiff");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aBailiffsShieldStopsANetFromTheFront(final TestContext context) {
    netABailiff(context, 180.0f, false);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aNetCatchesABailiffFromBehind(final TestContext context) {
    netABailiff(context, 0.0f, true);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aNetSlowedByWaterIsLost(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    fireAt(
        context,
        shooter,
        Firearm.NET_LAUNCHER,
        ACROSS_THE_PAD,
        () -> {
          final NetEntity net = flying(context, NetEntity.class).getFirst();
          WaterTank.sendThrough(context, net);
          TestWaits.when(
              context,
              40,
              net::isRemoved,
              "The net should sink and be gone",
              () -> ConnectedTestPlayer.finish(context, shooter));
        });
  }

  private static void netPastACow(
      final TestContext context, final double beside, final boolean caught) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    cow.setPosition(cow.getPos().add(beside, 0.0, 0.0));
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.NET_LAUNCHER),
        () -> shooter.getEyePos().add(0.0, 0.0, NetEntity.RANGE),
        () ->
            context.waitAndRun(
                FLIGHT,
                () -> {
                  context.assertEquals(Pins.holds(cow), caught, "whether the net caught the cow");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void anOpenNetCatchesACowItsEdgeTouches(final TestContext context) {
    netPastACow(context, BESIDE_THE_LINE, true);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aNetDoesNotReachThroughAThinWall(final TestContext context) {
    final BlockState wall =
        Blocks.IRON_TRAPDOOR
            .getDefaultState()
            .with(TrapdoorBlock.OPEN, true)
            .with(TrapdoorBlock.FACING, Direction.EAST);
    for (int z = 5; z <= 8; z++) {
      context.setBlockState(new BlockPos(5, 1, z), wall);
      context.setBlockState(new BlockPos(5, 2, z), wall);
    }
    netPastACow(context, BEHIND_THE_WALL, false);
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
  public void aMarkRenewedJustBeforeItsMobGoesIsTakenOffTheScreen(final TestContext context) {
    final ConnectedTestPlayer marker = ConnectedTestPlayer.join(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    GuardMarking.mark(context.getWorld(), marker.player(), cow);
    TestWaits.when(
        context,
        10,
        () -> !marker.receivedMarks().isEmpty(),
        "The mark should be sent",
        () -> {
          marker.forgetReceived();
          GuardMarking.mark(context.getWorld(), marker.player(), cow);
          cow.discard();
          TestWaits.when(
              context,
              10,
              () -> marker.receivedMarks().contains(GuardMarksPayload.NONE),
              "The outline should be taken off",
              () -> ConnectedTestPlayer.finish(context, marker.player()));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void paintSplatsOnItsTarget(final TestContext context) {
    final ConnectedTestPlayer painter =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, FirearmTestSupport.SHOOTER);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    fireAt(
        context,
        painter.player(),
        Firearm.PAINT_MARKER,
        cow,
        () ->
            TestWaits.when(
                context,
                FLIGHT,
                () ->
                    painter.receivedSounds().stream()
                        .filter(
                            heard -> heard.sound().equals(GadgetSoundEvents.PAINT_SPLAT.getId()))
                        .anyMatch(heard -> cow.getBoundingBox().expand(0.5).contains(heard.pos())),
                "The paint should splat on the cow",
                () -> ConnectedTestPlayer.finish(context, painter.player())));
  }

  private static double groundCovered(final GrenadeEntity grenade) {
    final Vec3d start = grenade.getPos().add(0.0, CLEAR_SKY, 0.0);
    grenade.setPosition(start);
    grenade.setVelocity(
        Vec3d.fromPolar(LONGEST_THROW_PITCH, 0.0f).multiply(grenade.getVelocity().length()));
    while (!grenade.isRemoved() && grenade.getY() > start.y - EYES_ABOVE_GROUND) {
      grenade.tick();
    }
    return grenade.isRemoved() ? 0.0 : grenade.getPos().subtract(start).horizontalLength();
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
          final double thrown = groundCovered(grenade);
          grenade.discard();
          context.assertTrue(
              thrown > 31.0 && thrown < 33.0, "It should fly 32 blocks, not " + thrown);
          ConnectedTestPlayer.finish(context, shooter);
        });
  }

  private static final Set<Entity> PROTECTED = ConcurrentHashMap.newKeySet();

  static {
    ServerLivingEntityEvents.ALLOW_DAMAGE.register(
        (target, source, amount) -> !PROTECTED.contains(target));
  }

  private static void refuse(
      final TestContext context, final Firearm gun, final Predicate<LivingEntity> untouched) {
    final ServerPlayerEntity shooter = survivor(context);
    final MobEntity cow = FirearmTestSupport.roomy(context, EntityType.COW, ACROSS_THE_PAD);
    final Vec3d stood = cow.getPos();
    PROTECTED.add(cow);
    fireAt(
        context,
        shooter,
        gun,
        cow,
        () ->
            context.waitAndRun(
                FLIGHT,
                () -> {
                  PROTECTED.remove(cow);
                  context.assertTrue(untouched.test(cow), "A protected cow should be left alone");
                  context.assertEquals(cow.getPos(), stood, "where the cow stands");
                  ConnectedTestPlayer.finish(context, shooter);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aNetLeavesAProtectedMobAlone(final TestContext context) {
    refuse(context, Firearm.NET_LAUNCHER, cow -> !Pins.isPinned(cow));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aHarpoonLeavesAProtectedMobAlone(final TestContext context) {
    refuse(context, Firearm.HARPOON_GUN, cow -> true);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void paintLeavesAProtectedMobAlone(final TestContext context) {
    refuse(
        context,
        Firearm.PAINT_MARKER,
        cow ->
            context.getWorld().getPlayers().stream()
                .noneMatch(player -> GuardMarking.seenBy(player).contains(cow.getId())));
  }

  private static void netAPlayer(
      final TestContext context, final boolean guarded, final Consumer<ServerPlayerEntity> after) {
    final ServerPlayerEntity shooter = survivor(context);
    final ServerPlayerEntity victim =
        ConnectedTestPlayer.join(context, "gadget-victim")
            .inSurvival()
            .standingAt(context, ACROSS_THE_PAD)
            .player();
    if (guarded) {
      PROTECTED.add(victim);
    }
    context.waitAndRun(
        JOIN_PROTECTION_TICKS,
        () -> {
          FirearmTestSupport.setPvp(context.getWorld(), true);
          fireAt(
              context,
              shooter,
              Firearm.NET_LAUNCHER,
              victim,
              () ->
                  context.waitAndRun(
                      FLIGHT,
                      () -> {
                        PROTECTED.remove(victim);
                        FirearmTestSupport.restorePvp(context.getWorld());
                        after.accept(victim);
                        ConnectedTestPlayer.leaveWithoutFinishing(context, victim);
                        ConnectedTestPlayer.finish(context, shooter);
                      }));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "net-player", tickLimit = 140)
  public void aNettedPlayerIsHeldAndCannotClimbOnAnything(final TestContext context) {
    final Entity boat = context.spawnEntity(EntityType.BOAT, new BlockPos(1, 1, 7));
    netAPlayer(
        context,
        false,
        victim -> {
          context.assertTrue(Pins.isHeldStill(victim), "The net should hold the player");
          context.assertFalse(victim.startRiding(boat), "A held player cannot get in a boat");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "net-guarded", tickLimit = 140)
  public void aNetLeavesAProtectedPlayerAlone(final TestContext context) {
    netAPlayer(
        context,
        true,
        victim ->
            context.assertFalse(Pins.isPinned(victim), "A protected player should stay free"));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 700)
  public void aFlareOnCarpetLightsTheRoomUntilItBurnsOut(final TestContext context) {
    final ServerPlayerEntity shooter = survivor(context);
    final BlockPos carpet = BACKSTOP.up();
    context.setBlockState(BACKSTOP, Blocks.STONE);
    context.setBlockState(carpet, Blocks.RED_CARPET);
    final FlareEntity flare = new FlareEntity(Gadgets.flare(), context.getWorld());
    flare.setOwner(shooter);
    flare.setPosition(context.getAbsolute(Vec3d.ofCenter(carpet.up())));
    flare.setVelocity(0.0, -1.0, 0.0);
    context.getWorld().spawnEntity(flare);
    TestWaits.when(
        context,
        FLIGHT,
        () -> context.getBlockState(carpet.up()).isOf(Blocks.LIGHT),
        "The light should go above the carpet",
        () ->
            context.waitAndRun(
                FlareEntity.WORKS_FOR_TICKS - 2,
                () -> {
                  context.assertTrue(
                      context.getBlockState(carpet.up()).isOf(Blocks.LIGHT),
                      "The flare should burn its full time");
                  context.waitAndRun(
                      4,
                      () -> {
                        context.assertTrue(
                            context.getBlockState(carpet.up()).isAir(),
                            "The light should go with the flare");
                        context.expectBlock(Blocks.RED_CARPET, carpet);
                        ConnectedTestPlayer.finish(context, shooter);
                      });
                }));
  }
}
