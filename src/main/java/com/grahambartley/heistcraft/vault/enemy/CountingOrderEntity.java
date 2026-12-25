package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultPosting;
import com.grahambartley.heistcraft.vault.site.VaultShift;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessSearchGoal;
import com.grahambartley.shared.awareness.api.SearchPlan;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class CountingOrderEntity extends IllagerEntity {

  public static final TagKey<EntityType<?>> GUARDS =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(HeistCraft.MOD_ID, "guards"));

  private static final String KEY_SITE = "vault_site";
  private static final String KEY_POST = "vault_post";
  private static final String KEY_ARMED = "vault_shift_armed";
  private static final String KEY_ALARM = "vault_shift_alarm";
  private static final String KEY_CALLED_OUT = "vault_called_out";
  private static final String KEY_BOUNTY_PARTY = "bounty_party";
  private static final String KEY_QUARRY = "bounty_quarry";
  private static final String KEY_SHIFT_BREAK = "vault_shift_break";
  private static final String KEY_LEFT_FROM = "vault_left_from";
  private static final int TICKS_PER_SECOND = 20;

  private static final float MOVING_LIMB_SPEED = 0.08f;
  private static final TrackedData<Boolean> WINDING_UP =
      DataTracker.registerData(CountingOrderEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final TrackedData<Integer> BODY =
      DataTracker.registerData(CountingOrderEntity.class, TrackedDataHandlerRegistry.INTEGER);
  private static final TrackedData<Integer> CARRIER =
      DataTracker.registerData(CountingOrderEntity.class, TrackedDataHandlerRegistry.INTEGER);

  private static final TrackedData<Boolean> POCKET_PICKED =
      DataTracker.registerData(CountingOrderEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  static final int NOBODY = -1;
  private static final int FEELS_POCKET_TICKS = 20;
  private static final int FALL_TICKS = 20;
  private static final float LYING_HEIGHT = 0.5f;
  private static final float LYING_WIDTH = 0.9f;
  private static final float LYING_REACH = 0.35f;
  private static final double DRAWN_BEYOND = 1.5;

  private final GuardBody body = new GuardBody(this);
  private final EnemyAnimations animations = new EnemyAnimations();
  private ClipCuePlayer cuePlayer;
  private VaultPosting posting;
  private BlockPos post;
  private UUID bountyParty;
  private UUID quarry;
  private ShiftBreak shiftBreak;
  private BlockPos leftFrom;
  private int fallen;
  private int feelsPocketFor;

  protected CountingOrderEntity(
      final EntityType<? extends CountingOrderEntity> type, final World world) {
    super(type, world);
    setPersistent();
    setCanPickUpLoot(false);
    setPathfindingPenalty(PathNodeType.UNPASSABLE_RAIL, 0.0f);
    if (getNavigation() instanceof MobNavigation navigation) {
      navigation.setCanPathThroughDoors(true);
      navigation.setCanEnterOpenDoors(true);
    }
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(0, new SwimGoal(this));
    goalSelector.add(1, new StayInsideGoal(this));
    goalSelector.add(2, new net.minecraft.entity.ai.goal.LongDoorInteractGoal(this, true));
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(WINDING_UP, false);
    builder.add(BODY, BodyState.UP.ordinal());
    builder.add(CARRIER, NOBODY);
    builder.add(POCKET_PICKED, false);
  }

  public final boolean isWindingUp() {
    return dataTracker.get(WINDING_UP);
  }

  final void setWindingUp(final boolean windingUp) {
    dataTracker.set(WINDING_UP, windingUp);
  }

  public final GuardBody body() {
    return body;
  }

  public final BodyState bodyState() {
    return BodyState.at(dataTracker.get(BODY));
  }

  final void setBodyState(final BodyState state) {
    dataTracker.set(BODY, state.ordinal());
  }

  public final boolean isGuard() {
    return getType().isIn(GUARDS) && bountyParty().isEmpty();
  }

  public final boolean isLying() {
    return bodyState().lying();
  }

  public final boolean isCarried() {
    return carrierId() != NOBODY;
  }

  public final int carrierId() {
    return dataTracker.get(CARRIER);
  }

  final void setCarrierId(final int id) {
    dataTracker.set(CARRIER, id);
  }

  public final boolean canBePickpocketed() {
    return getType().isIn(GUARDS);
  }

  public final void feelPocketPicked() {
    if (!isLying()) {
      feelsPocketFor = FEELS_POCKET_TICKS;
      dataTracker.set(POCKET_PICKED, true);
    }
  }

  private void tickPocket() {
    if (feelsPocketFor > 0 && --feelsPocketFor == 0) {
      dataTracker.set(POCKET_PICKED, false);
    }
  }

  final Stream<PrioritizedGoal> goals() {
    return Stream.concat(goalSelector.getGoals().stream(), targetSelector.getGoals().stream());
  }

  final void lieStill() {
    bodyYaw = getYaw();
    headYaw = getYaw();
    prevBodyYaw = prevYaw;
    prevHeadYaw = prevYaw;
    setPitch(0.0f);
  }

  @Override
  public void onTrackedDataSet(final TrackedData<?> data) {
    super.onTrackedDataSet(data);
    if (BODY.equals(data)) {
      calculateDimensions();
    }
  }

  @Override
  protected EntityDimensions getBaseDimensions(final EntityPose pose) {
    final EntityDimensions standing = super.getBaseDimensions(pose);
    return isLying()
        ? EntityDimensions.changing(Math.min(standing.width(), LYING_WIDTH), LYING_HEIGHT)
        : standing;
  }

  @Override
  public Box getVisibilityBoundingBox() {
    final Box box = super.getVisibilityBoundingBox();
    return isLying() ? box.expand(DRAWN_BEYOND) : box;
  }

  @Override
  public float getTargetingMargin() {
    return isLying() ? LYING_REACH : super.getTargetingMargin();
  }

  @Override
  public boolean canHit() {
    return !isCarried() && super.canHit();
  }

  @Override
  public boolean isPushable() {
    return !isLying() && super.isPushable();
  }

  @Override
  protected void tickCramming() {
    if (!isLying()) {
      super.tickCramming();
    }
  }

  @Override
  public void playAmbientSound() {
    if (!isLying()) {
      super.playAmbientSound();
    }
  }

  @Override
  public void onDeath(final DamageSource source) {
    super.onDeath(source);
    if (dead && !isRemoved() && getWorld() instanceof ServerWorld world) {
      VaultSites.of(world).activeAt(getBlockPos()).ifPresent(this::layToRest);
    }
  }

  private void layToRest(final VaultSite site) {
    fallen = isLying() ? FALL_TICKS : 0;
    removeCommandTag(VaultGarrison.CALLED_OUT);
    posting = VaultPosting.at(site);
    body.die();
  }

  @Override
  protected void updatePostDeath() {
    if (bodyState() != BodyState.DEAD) {
      super.updatePostDeath();
      return;
    }
    if (age <= 1) {
      fallen = FALL_TICKS;
    }
    fallen = Math.min(FALL_TICKS, fallen + 1);
    deathTime = fallen < FALL_TICKS ? fallen : 0;
  }

  @Override
  protected void tickInVoid() {
    if (bodyState() == BodyState.DEAD) {
      discard();
    } else {
      super.tickInVoid();
    }
  }

  @Override
  public void kill() {
    if (bodyState() == BodyState.DEAD) {
      discard();
    } else {
      super.kill();
    }
  }

  @Override
  public void remove(final RemovalReason reason) {
    body.release();
    super.remove(reason);
  }

  public final EnemyAnimations animations() {
    return animations;
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld().isClient) {
      animations.tick(age, getId(), cues());
      cuePlayer()
          .tick(animations.running(age), limbAnimator.getPos(), stride())
          .forEach(cue -> EnemyCueEffects.play(this, cue));
      if (isLying()) {
        lieStill();
      }
    } else if (getWorld() instanceof ServerWorld world) {
      body.tick(world);
      tickPocket();
      if (isLying()) {
        standDownWhenDue();
      }
    }
  }

  private ClipCuePlayer cuePlayer() {
    if (cuePlayer == null) {
      cuePlayer = new ClipCuePlayer(ClipCueFile.of(enemyName()));
    }
    return cuePlayer;
  }

  @Override
  protected final void playStepSound(final BlockPos pos, final BlockState state) {}

  private EnemyCues cues() {
    return new EnemyCues(
        isDead() ? BodyState.DEAD : bodyState(),
        isCarried(),
        hurtTime > 0,
        cuesWindUp(),
        cuesAction(),
        cuesReact(),
        dataTracker.get(POCKET_PICKED),
        cuesRun(),
        limbAnimator.getSpeed() > MOVING_LIMB_SPEED);
  }

  protected abstract String enemyName();

  public abstract EnemyStride stride();

  protected boolean cuesWindUp() {
    return isWindingUp();
  }

  protected boolean cuesAction() {
    return handSwinging;
  }

  protected boolean cuesReact() {
    return false;
  }

  protected boolean cuesRun() {
    return false;
  }

  public final void stationAt(final VaultSite site, final BlockPos station) {
    posting = VaultPosting.at(site);
    post = station.toImmutable();
  }

  public final void callOut() {
    addCommandTag(VaultGarrison.CALLED_OUT);
    posting = posting.asCalledOut();
  }

  final void returnToDuty() {
    site()
        .filter(site -> posting.calledOut() && !posting.isOver(Optional.of(site)))
        .ifPresent(site -> posting = VaultPosting.calledOutAt(site));
  }

  public final void joinBountyParty(final UUID party, final UUID target) {
    bountyParty = party;
    quarry = target;
  }

  public final void leaveBountyParty() {
    bountyParty = null;
    quarry = null;
  }

  public final Optional<UUID> bountyParty() {
    return Optional.ofNullable(bountyParty);
  }

  protected final boolean huntsSomeoneElse(final LivingEntity target) {
    return quarry != null && !quarry.equals(target.getUuid());
  }

  public final Optional<VaultSite> site() {
    if (posting == null || !(getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    return VaultSites.of(world).byKey(posting.site());
  }

  public final boolean isStationed() {
    return posting != null;
  }

  public final BlockPos post() {
    return post == null ? getBlockPos() : post;
  }

  public List<BlockPos> patrolStops() {
    return post == null ? List.of() : List.of(post);
  }

  protected BlockPos station() {
    return post();
  }

  public final Optional<ShiftBreak> shiftBreak() {
    return Optional.ofNullable(shiftBreak);
  }

  final void takeShiftBreak(final ShiftBreak taken) {
    shiftBreak = taken;
    leftFrom = station();
  }

  final BlockPos leftFrom() {
    return leftFrom;
  }

  final void cutShiftBreakShort() {
    if (shiftBreak != null) {
      shiftBreak = shiftBreak.cutShort(getWorld().getTime());
    }
  }

  final void endShiftBreak() {
    shiftBreak = null;
    leftFrom = null;
  }

  @Override
  protected boolean canStartRiding(final Entity vehicle) {
    return !(vehicle instanceof VehicleEntity) && super.canStartRiding(vehicle);
  }

  public final boolean isInsideSite() {
    return site().map(site -> site.contains(getBlockPos())).orElse(true);
  }

  public final boolean isOnAlert() {
    return site().map(site -> site.run().band().atLeast(HeatBand.STIRRING)).orElse(true);
  }

  public final boolean huntsOnSight(final LivingEntity target) {
    return isOnAlert() && alertedTo(target) && !huntsSomeoneElse(target);
  }

  public final boolean alertedTo(final LivingEntity target) {
    return target instanceof ServerPlayerEntity player && HeistWatchers.alertedTo(this, player);
  }

  public boolean followsWhileAlerted(final ServerPlayerEntity player) {
    return huntsOnSight(player);
  }

  protected final AwarenessSearchGoal searchGoal() {
    return new AwarenessSearchGoal(
        this,
        HeistWatchers.CHANNEL,
        new SearchPlan() {
          @Override
          public BlockPos home() {
            return patrolStops().stream()
                .min(Comparator.comparingDouble(stop -> stop.getSquaredDistance(getPos())))
                .orElse(post());
          }

          @Override
          public boolean follows(final ServerPlayerEntity player) {
            return followsWhileAlerted(player);
          }
        });
  }

  public void witnessedCrime() {}

  public final Vec3d facing() {
    return getRotationVector(0.0f, getHeadYaw());
  }

  @Override
  public boolean canTarget(final LivingEntity target) {
    return super.canTarget(target)
        && site().map(site -> site.contains(target.getBlockPos())).orElse(true);
  }

  @Override
  public boolean isInWalkTargetRange(final BlockPos pos) {
    return site().map(site -> site.contains(pos)).orElse(true) && super.isInWalkTargetRange(pos);
  }

  @Override
  protected void mobTick() {
    super.mobTick();
    standDownWhenDue();
  }

  private void standDownWhenDue() {
    if (posting == null || age % TICKS_PER_SECOND != 0) {
      return;
    }
    if (isLying() ? posting.isOver(site()) : posting.standsDown(site())) {
      discard();
    }
  }

  @Override
  public boolean canJoinRaid() {
    return false;
  }

  @Override
  public boolean canLead() {
    return false;
  }

  @Override
  public boolean canBeLeashed() {
    return false;
  }

  @Override
  public boolean canImmediatelyDespawn(final double distanceSquared) {
    return false;
  }

  @Override
  public boolean cannotDespawn() {
    return true;
  }

  @Override
  public void addBonusForWave(final ServerWorld world, final int wave, final boolean enchanted) {}

  @Override
  public SoundEvent getCelebratingSound() {
    return SoundEvents.ENTITY_VINDICATOR_CELEBRATE;
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (posting != null) {
      nbt.putLong(KEY_SITE, posting.site());
      nbt.putLong(KEY_ARMED, posting.shift().armed());
      nbt.putLong(KEY_ALARM, posting.shift().alarm());
      nbt.putBoolean(KEY_CALLED_OUT, posting.calledOut());
      nbt.put(KEY_POST, NbtHelper.fromBlockPos(post()));
    }
    body.write(nbt);
    if (bountyParty != null) {
      nbt.putUuid(KEY_BOUNTY_PARTY, bountyParty);
      nbt.putUuid(KEY_QUARRY, quarry);
    }
    if (shiftBreak != null) {
      nbt.putLong(KEY_SHIFT_BREAK, shiftBreak.startedAt());
      nbt.put(KEY_LEFT_FROM, NbtHelper.fromBlockPos(leftFrom));
    }
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    if (nbt.contains(KEY_SITE)) {
      posting =
          new VaultPosting(
              nbt.getLong(KEY_SITE),
              new VaultShift(nbt.getLong(KEY_ARMED), nbt.getLong(KEY_ALARM)),
              nbt.getBoolean(KEY_CALLED_OUT));
      post = NbtHelper.toBlockPos(nbt, KEY_POST).orElse(getBlockPos());
    }
    body.read(nbt);
    if (nbt.containsUuid(KEY_BOUNTY_PARTY) && nbt.containsUuid(KEY_QUARRY)) {
      joinBountyParty(nbt.getUuid(KEY_BOUNTY_PARTY), nbt.getUuid(KEY_QUARRY));
    }
    if (nbt.contains(KEY_SHIFT_BREAK)) {
      shiftBreak = new ShiftBreak(nbt.getLong(KEY_SHIFT_BREAK));
      leftFrom = NbtHelper.toBlockPos(nbt, KEY_LEFT_FROM).orElseGet(this::station);
    } else {
      endShiftBreak();
    }
  }
}
