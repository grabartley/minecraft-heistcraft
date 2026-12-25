package com.grahambartley.heistcraft.gametest.gunsmith;

import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class FirearmTestSupport {

  public static final String TEMPLATE = "heistcraft:frame_pad";
  public static final BlockPos SHOOTER = new BlockPos(4, 1, 1);
  public static final BlockPos TARGET = new BlockPos(4, 1, 3);
  public static final float ROOMY_HEALTH = 1000.0F;
  public static final int FLIGHT_TICKS = 5;
  private static final int LONGEST_DRAW_TICKS = 20;
  public static final double LEG = 0.2;
  public static final double BODY = 0.5;
  public static final double HEAD = 0.9;

  private static final String SUPPRESSED = "suppressed";

  private static boolean steady;
  private static boolean previousPvp = true;

  static {
    GunEvents.STATS.register(
        (holder, gun, stats) ->
            steady
                ? stats
                    .with(GunStat.AIMED_SPREAD, 0.0)
                    .with(GunStat.HIP_SPREAD, 0.0)
                    .with(GunStat.MOVING_SPREAD, 0.0)
                    .with(GunStat.CONE, 0.0)
                : stats);
    GunEvents.STATS.register(
        (holder, gun, stats) ->
            gun.getName().getString().equals(SUPPRESSED)
                ? stats.with(GunStat.SUPPRESSED, 1.0)
                : stats);
  }

  private FirearmTestSupport() {}

  public static void holdSteady() {
    steady = true;
  }

  public static void letGo() {
    steady = false;
  }

  public static void setPvp(final ServerWorld world, final boolean pvp) {
    previousPvp = world.getServer().isPvpEnabled();
    world.getServer().setPvpEnabled(pvp);
  }

  public static void restorePvp(final ServerWorld world) {
    world.getServer().setPvpEnabled(previousPvp);
  }

  public static ItemStack loaded(final Firearm gun) {
    return Round.of(gun.rounds()).stream()
        .findFirst()
        .map(round -> loaded(gun, round))
        .orElseGet(() -> loaded(gun, new ItemStack(Explosives.grenade(Grenade.SLEEP_GAS))));
  }

  public static List<ItemStack> everyGunLoadedWith(final Round round) {
    return Stream.of(Firearm.values())
        .filter(gun -> gun.rounds() == round.kind())
        .map(gun -> loaded(gun, round))
        .toList();
  }

  public static ItemStack loaded(final Firearm gun, final Round round) {
    return loaded(gun, new ItemStack(Gunsmithing.round(round)));
  }

  private static ItemStack loaded(final Firearm gun, final ItemStack round) {
    final ItemStack stack = new ItemStack(Gunsmithing.gun(gun));
    GunContents.loaded(round, List.of()).putIn(stack);
    return stack;
  }

  public static ItemStack suppressed(final Firearm gun) {
    final ItemStack stack = loaded(gun);
    stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(SUPPRESSED));
    return stack;
  }

  public static ServerPlayerEntity shooter(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(SHOOTER));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    return player;
  }

  public static MobEntity facingAway(
      final TestContext context, final EntityType<? extends MobEntity> type) {
    return facingAway(context, type, TARGET);
  }

  private static MobEntity facingAway(
      final TestContext context, final EntityType<? extends MobEntity> type, final BlockPos at) {
    final MobEntity target = context.spawnEntity(type, at);
    target.setAiDisabled(true);
    target.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ(), 0.0F, 0.0F);
    target.setBodyYaw(0.0F);
    target.setHeadYaw(0.0F);
    return target;
  }

  public static MobEntity roomy(
      final TestContext context, final EntityType<? extends MobEntity> type) {
    return roomy(context, type, TARGET);
  }

  public static MobEntity roomy(
      final TestContext context, final EntityType<? extends MobEntity> type, final BlockPos at) {
    final MobEntity target = facingAway(context, type, at);
    target.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(ROOMY_HEALTH);
    target.setHealth(ROOMY_HEALTH);
    return target;
  }

  public static void lookAt(
      final ServerPlayerEntity player, final LivingEntity target, final double height) {
    final Box body = target.getBoundingBox();
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        new Vec3d(body.getCenter().x, body.minY + body.getLengthY() * height, body.minZ));
  }

  public static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final ItemStack gun,
      final LivingEntity target,
      final double height) {
    lookAt(shooter, target, height);
    fire(context, shooter, gun);
  }

  public static void fireAtBlock(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final ItemStack gun,
      final BlockPos block) {
    shooter.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES, Vec3d.ofCenter(context.getAbsolutePos(block)));
    fire(context, shooter, gun);
  }

  private static void fire(
      final TestContext context, final ServerPlayerEntity shooter, final ItemStack gun) {
    shooter.setStackInHand(Hand.MAIN_HAND, gun);
    context.assertEquals(
        GunShooting.fire(context.getWorld(), shooter, Hand.MAIN_HAND, 0.0F, null),
        GunShooting.Outcome.FIRED,
        "the outcome of a clean loaded shot from " + gun);
  }

  public static void drawThenFire(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final ItemStack gun,
      final Supplier<Vec3d> at,
      final Runnable then) {
    shooter.setStackInHand(Hand.MAIN_HAND, gun);
    TestWaits.when(
        context,
        LONGEST_DRAW_TICKS,
        () -> GunShooting.ready(shooter, Hand.MAIN_HAND),
        "The gun should be ready once it is drawn: " + gun,
        () -> {
          shooter.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, at.get());
          context.assertEquals(
              GunShooting.fire(context.getWorld(), shooter, Hand.MAIN_HAND, 0.0F, null),
              GunShooting.Outcome.FIRED,
              "the outcome of a clean shot from " + gun);
          then.run();
        });
  }
}
