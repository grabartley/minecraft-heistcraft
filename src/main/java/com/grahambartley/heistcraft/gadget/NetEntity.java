package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.explosive.GrenadeTargets;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.sound.GadgetSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.StealthTargets;
import com.grahambartley.heistcraft.stun.Pins;
import com.grahambartley.heistcraft.thrown.RangedPropEntity;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class NetEntity extends RangedPropEntity implements Snare {

  public static final double RANGE = 16.0;
  public static final int PINNED_TICKS = 80;
  private static final int NOTHING = -1;
  private static final int HEARD_WITHIN = 16;
  private static final TrackedData<Integer> CAUGHT =
      DataTracker.registerData(NetEntity.class, TrackedDataHandlerRegistry.INTEGER);

  public NetEntity(final EntityType<? extends NetEntity> type, final World world) {
    super(type, world);
  }

  static NetEntity fired(final ServerWorld world, final LivingEntity shooter, final ItemStack one) {
    final NetEntity net = new NetEntity(Gadgets.net(), world);
    net.leave(shooter, one);
    return net;
  }

  public Optional<Entity> caught() {
    return Optional.ofNullable(getWorld().getEntityById(getDataTracker().get(CAUGHT)));
  }

  public boolean holdsSomething() {
    return getDataTracker().get(CAUGHT) != NOTHING;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(CAUGHT, NOTHING);
  }

  @Override
  protected Item getDefaultItem() {
    return Gunsmithing.round(Round.NET);
  }

  @Override
  protected double range() {
    return RANGE;
  }

  @Override
  protected void rest(final ServerWorld world) {}

  @Override
  public void tick() {
    if (!holdsSomething() && getWorld() instanceof ServerWorld world && !spent()) {
      brushedOnTheWay(world).ifPresent(this::cast);
    }
    if (!holdsSomething()) {
      super.tick();
      return;
    }
    baseTick();
    final Optional<Entity> held = caught().filter(Entity::isAlive);
    held.map(Entity::getPos).ifPresent(this::setPosition);
    if (!getWorld().isClient && held.filter(Pins::isPinned).isEmpty()) {
      discard();
    }
  }

  private Optional<LivingEntity> brushedOnTheWay(final ServerWorld world) {
    final Vec3d start = getPos();
    final double step =
        Math.min(getVelocity().length(), rangeLeft(RANGE, from().distanceTo(start)));
    final Vec3d end = lineTo(world, start, start.add(getVelocity().normalize().multiply(step)));
    final double reach = NetReach.halfWidth(age);
    return world
        .getEntitiesByClass(
            LivingEntity.class,
            new Box(start, end).expand(reach),
            target ->
                NetReach.sweeps(target.getBoundingBox(), start, end, reach)
                    && canHit(target)
                    && catches(world, target)
                    && inTheOpen(world, start, end, target))
        .stream()
        .min(Comparator.comparingDouble(target -> target.squaredDistanceTo(start)));
  }

  private Vec3d lineTo(final ServerWorld world, final Vec3d from, final Vec3d to) {
    return world
        .raycast(
            new RaycastContext(
                from,
                to,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                this))
        .getPos();
  }

  private boolean inTheOpen(
      final ServerWorld world, final Vec3d start, final Vec3d end, final LivingEntity target) {
    final Vec3d middle = target.getBoundingBox().getCenter();
    final Vec3d nearest = NetReach.nearestOnPath(start, end, middle);
    return lineTo(world, nearest, middle).equals(middle);
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    super.onEntityHit(hit);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    final Entity struck =
        hit.getEntity() instanceof EnderDragonPart part ? part.owner : hit.getEntity();
    if (struck instanceof LivingEntity target && catches(world, target)) {
      cast(target);
    } else {
      spend();
    }
  }

  private void cast(final LivingEntity target) {
    Snare.touch(target, getDamageSources().thrown(this, getOwner()));
    if (!holdsSomething()) {
      spend();
    }
  }

  private boolean catches(final ServerWorld world, final LivingEntity target) {
    if (target instanceof PlayerEntity player) {
      final Entity owner = getOwner();
      return GrenadeTargets.affects(world, owner == null ? null : owner.getUuid(), player);
    }
    return StealthTargets.creature(target) && target.isAttackable() && !target.isInvulnerable();
  }

  @Override
  public void snare(final LivingEntity target) {
    if (getOwner() instanceof ServerPlayerEntity shooter) {
      Provocations.struck(shooter, target);
    }
    target.damage(getDamageSources().thrown(this, getOwner()), 0.0f);
    Pins.pin(target, PINNED_TICKS);
    getDataTracker().set(CAUGHT, target.getId());
    setVelocity(Vec3d.ZERO);
    setPosition(target.getPos());
    sound(GadgetSoundEvents.NET_CATCH);
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    super.onBlockHit(hit);
    if (!getWorld().isClient) {
      sound(GadgetSoundEvents.NET_MISS);
      discard();
    }
  }

  private void sound(final SoundEvent sound) {
    SoundPlayer.shared()
        .at(getWorld(), getPos(), SoundCue.player(sound, 0.9f, 1.0f).reaching(HEARD_WITHIN));
  }

  @Override
  public boolean shouldSave() {
    return !holdsSomething() && super.shouldSave();
  }
}
