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
import com.grahambartley.heistcraft.thrown.RecoverablePropEntity;
import com.grahambartley.heistcraft.thrown.Reelable;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class HarpoonEntity extends RecoverablePropEntity implements Snare {

  public static final double RANGE = 24.0;
  public static final int STRUNG_TICKS = 2400;
  public static final String STRUNG_KEY = "heistcraft.harpoon.strung";
  public static final String BLOCKED_KEY = "heistcraft.harpoon.blocked";
  private static final double HEAD_IN_BLOCK = 0.12;
  private static final double OFF_THE_FACE = 1.05;
  private static final float GRAB_MARGIN = 0.6f;
  private static final int HEARD_WITHIN = 16;
  private static final String KEY_PARTNER = "partner";
  private static final String KEY_PARTNER_AT = "partner_at";
  private static final String KEY_UNTIL = "strung_until";
  private static final String KEY_ROPE_X = "rope_x";
  private static final String KEY_ROPE_Y = "rope_y";
  private static final String KEY_ROPE_Z = "rope_z";
  private static final TrackedData<Vector3f> ROPE =
      DataTracker.registerData(HarpoonEntity.class, TrackedDataHandlerRegistry.VECTOR3F);
  private static final TrackedData<Boolean> REELING =
      DataTracker.registerData(HarpoonEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  @Nullable private UUID partner;
  private BlockPos partnerAt = BlockPos.ORIGIN;
  private long strungUntil;
  @Nullable private HarpoonReel reel;

  public HarpoonEntity(final EntityType<? extends HarpoonEntity> type, final World world) {
    super(type, world);
  }

  static HarpoonEntity fired(
      final ServerWorld world, final LivingEntity shooter, final ItemStack one) {
    final HarpoonEntity harpoon = new HarpoonEntity(Gadgets.harpoon(), world);
    harpoon.leave(shooter, one);
    return harpoon;
  }

  public boolean strung() {
    return getDataTracker().get(ROPE).lengthSquared() > 0.0f;
  }

  public Vec3d rope() {
    return new Vec3d(getDataTracker().get(ROPE));
  }

  public boolean tethered() {
    return getDataTracker().get(REELING) || stuckFacing().isEmpty() && !spent();
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(ROPE, new Vector3f());
    builder.add(REELING, false);
  }

  @Override
  protected Item getDefaultItem() {
    return Gunsmithing.round(Round.HARPOON);
  }

  @Override
  protected double range() {
    return RANGE;
  }

  @Override
  public double sunkIn() {
    return HEAD_IN_BLOCK;
  }

  @Override
  protected boolean mayBeTaken() {
    return stuck() && !strung();
  }

  @Override
  public boolean canHit() {
    return strung();
  }

  @Override
  public float getTargetingMargin() {
    return strung() ? GRAB_MARGIN : super.getTargetingMargin();
  }

  @Override
  protected boolean canHit(final Entity entity) {
    return !spent() && isLoot(entity) && entity.isAlive() || super.canHit(entity);
  }

  @Override
  public void tick() {
    if (reel == null) {
      super.tick();
      return;
    }
    baseTick();
    if (reel.pull()) {
      setPosition(reel.load().getPos().add(0.0, reel.load().getHeight() / 2.0, 0.0));
    } else {
      endReel();
      dropAndVanish();
    }
  }

  private void endReel() {
    if (reel != null) {
      reel.letGo();
      reel = null;
    }
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    super.onEntityHit(hit);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    final Entity struck = hit.getEntity();
    final Entity shooter = getOwner();
    spend();
    if (shooter == null || !catches(world, struck)) {
      return;
    }
    if (struck instanceof LivingEntity creature) {
      Snare.touch(creature, getDamageSources().thrown(this, shooter));
    } else {
      startReel(struck, shooter);
    }
  }

  @Override
  public void snare(final LivingEntity target) {
    final Entity shooter = getOwner();
    if (shooter instanceof ServerPlayerEntity attacker) {
      Provocations.struck(attacker, target);
    }
    target.damage(getDamageSources().thrown(this, shooter), 0.0f);
    target.stopRiding();
    startReel(target, shooter);
  }

  private static boolean isLoot(final Entity entity) {
    return entity instanceof ItemEntity || entity instanceof Reelable;
  }

  private void startReel(final Entity load, final Entity shooter) {
    if (load instanceof Reelable stuck) {
      stuck.pullFree();
    }
    getDataTracker().set(REELING, true);
    reel = new HarpoonReel(load, shooter);
    sound(GadgetSoundEvents.HARPOON_HOOK);
  }

  private boolean catches(final ServerWorld world, final Entity struck) {
    if (isLoot(struck)) {
      return true;
    }
    if (!StealthTargets.creature(struck) || !HarpoonReel.pulls(struck.getWidth())) {
      return false;
    }
    final Entity shooter = getOwner();
    return struck instanceof PlayerEntity player
        ? GrenadeTargets.affects(world, shooter == null ? null : shooter.getUuid(), player)
        : struck.isAttackable() && !struck.isInvulnerable();
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    final Vec3d back = getVelocity().normalize().negate();
    super.onBlockHit(hit);
    if (getWorld() instanceof ServerWorld world) {
      stickTo(hit.getBlockPos(), hit.getPos(), back);
      sound(GadgetSoundEvents.HARPOON_STICK);
      if (!spent()) {
        lookForPartner(world);
      }
    }
  }

  private void lookForPartner(final ServerWorld world) {
    final Entity shooter = getOwner();
    if (shooter == null) {
      return;
    }
    final List<HarpoonEntity> near =
        world.getEntitiesByClass(
            HarpoonEntity.class,
            getBoundingBox().expand(RANGE),
            other ->
                other != this
                    && other.stuck()
                    && !other.spent()
                    && !other.strung()
                    && Objects.equals(other.getOwner(), shooter)
                    && other.getPos().distanceTo(getPos()) <= RANGE);
    final Optional<HarpoonEntity> clear =
        near.stream()
            .filter(other -> clearLine(world, other))
            .min(Comparator.comparingInt(HarpoonEntity::lying));
    clear.ifPresent(other -> string(world, other));
    if (!near.isEmpty() && shooter instanceof ServerPlayerEntity player) {
      player.sendMessage(Text.translatable(clear.isPresent() ? STRUNG_KEY : BLOCKED_KEY), true);
    }
  }

  private boolean clearLine(final ServerWorld world, final HarpoonEntity other) {
    return world
            .raycast(
                new RaycastContext(
                    ropePoint(),
                    other.ropePoint(),
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    this))
            .getType()
        == HitResult.Type.MISS;
  }

  public Vec3d ropePoint() {
    return getPos().add(stuckFacing().orElse(Vec3d.ZERO).multiply(OFF_THE_FACE));
  }

  private void string(final ServerWorld world, final HarpoonEntity other) {
    final long until = world.getTime() + STRUNG_TICKS;
    tie(other, until);
    other.tie(this, until);
    sound(GadgetSoundEvents.ZIPLINE_STRING);
  }

  private void tie(final HarpoonEntity other, final long until) {
    partner = other.getUuid();
    partnerAt = other.getBlockPos();
    strungUntil = until;
    getDataTracker().set(ROPE, other.ropePoint().subtract(ropePoint()).toVector3f());
  }

  @Override
  protected void rest(final ServerWorld world) {
    if (!strung()) {
      super.rest(world);
    } else if (world.getTime() >= strungUntil || blockGone(world) || partnerGone(world)) {
      dropAndVanish();
    }
  }

  private boolean partnerGone(final ServerWorld world) {
    return world.isChunkLoaded(ChunkPos.toLong(partnerAt))
        && !(partner != null
            && world.getEntity(partner) instanceof HarpoonEntity other
            && other.strung());
  }

  @Override
  public ActionResult interact(final PlayerEntity player, final Hand hand) {
    if (!strung()
        || player.hasVehicle()
        || player.isSpectator()
        || player.isSneaking()
        || Pins.isHeldStill(player)) {
      return ActionResult.PASS;
    }
    if (getWorld() instanceof ServerWorld world) {
      ZiplineRideEntity.start(world, player, this);
      sound(GadgetSoundEvents.ZIPLINE_RIDE);
    }
    return ActionResult.success(getWorld().isClient);
  }

  @Override
  public void remove(final RemovalReason reason) {
    endReel();
    super.remove(reason);
  }

  private void sound(final SoundEvent sound) {
    SoundPlayer.shared()
        .at(getWorld(), getPos(), SoundCue.player(sound, 0.9f, 1.0f).reaching(HEARD_WITHIN));
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (partner != null) {
      nbt.putUuid(KEY_PARTNER, partner);
      nbt.put(KEY_PARTNER_AT, NbtHelper.fromBlockPos(partnerAt));
      nbt.putLong(KEY_UNTIL, strungUntil);
      nbt.putDouble(KEY_ROPE_X, rope().x);
      nbt.putDouble(KEY_ROPE_Y, rope().y);
      nbt.putDouble(KEY_ROPE_Z, rope().z);
    }
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    if (nbt.containsUuid(KEY_PARTNER)) {
      partner = nbt.getUuid(KEY_PARTNER);
      partnerAt = NbtHelper.toBlockPos(nbt, KEY_PARTNER_AT).orElse(getBlockPos());
      strungUntil = nbt.getLong(KEY_UNTIL);
      getDataTracker()
          .set(
              ROPE,
              new Vec3d(
                      nbt.getDouble(KEY_ROPE_X),
                      nbt.getDouble(KEY_ROPE_Y),
                      nbt.getDouble(KEY_ROPE_Z))
                  .toVector3f());
    }
  }
}
