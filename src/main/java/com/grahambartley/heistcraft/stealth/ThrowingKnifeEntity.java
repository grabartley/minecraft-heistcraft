package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.thrown.StickingPropEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;

public class ThrowingKnifeEntity extends StickingPropEntity {

  public static final float SPEED = 2.0f;
  static final int LEFT_LYING_TICKS = 6000;
  private static final double SPENT_SPEED = 0.2;
  private static final double SPENT_GRAVITY = 0.05;
  private static final double BLADE_IN_BLOCK = 0.08;
  private static final int HEARD_WITHIN = 8;
  private static final String KEY_FROM_X = "from_x";
  private static final String KEY_FROM_Y = "from_y";
  private static final String KEY_FROM_Z = "from_z";
  private static final String KEY_SPENT = "spent";
  private static final String KEY_CONJURED = "conjured";
  private static final String KEY_LYING = "lying";
  private static final TrackedData<Boolean> SPENT =
      DataTracker.registerData(ThrowingKnifeEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  private Vec3d from = Vec3d.ZERO;
  private boolean conjured;
  private int lying;

  public ThrowingKnifeEntity(
      final EntityType<? extends ThrowingKnifeEntity> type, final World world) {
    super(type, world);
  }

  public static ThrowingKnifeEntity thrown(
      final World world, final LivingEntity thrower, final ItemStack one) {
    final ThrowingKnifeEntity knife =
        new ThrowingKnifeEntity(StealthWeapons.throwingKnifeEntity(), world);
    knife.setOwner(thrower);
    knife.setPosition(thrower.getX(), thrower.getEyeY() - 0.1, thrower.getZ());
    knife.setItem(one);
    knife.from = knife.getPos();
    knife.conjured = thrower.isInCreativeMode();
    return knife;
  }

  @Override
  protected Item getDefaultItem() {
    return StealthWeapons.throwingKnife();
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
  }

  @Override
  public double sunkIn() {
    return BLADE_IN_BLOCK;
  }

  public boolean spent() {
    return getDataTracker().get(SPENT);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(SPENT, false);
  }

  @Override
  protected double getGravity() {
    return spent() ? SPENT_GRAVITY : 0.0;
  }

  @Override
  public void tick() {
    if (stuck() || getWorld().isClient && stuckFacing().isPresent()) {
      baseTick();
      setVelocity(Vec3d.ZERO);
      if (getWorld() instanceof ServerWorld world) {
        lie(world);
      }
      return;
    }
    final boolean lastFlight = !getWorld().isClient && !spent() && reachesItsRange();
    super.tick();
    if (lastFlight && !stuck() && !isRemoved()) {
      getDataTracker().set(SPENT, true);
      setVelocity(getVelocity().normalize().multiply(SPENT_SPEED));
      velocityDirty = true;
    }
    if (stuckFacing().isEmpty()) {
      spinSinceLastTick(false);
    }
  }

  private boolean reachesItsRange() {
    final double left = KnifeRules.rangeLeft(from.distanceTo(getPos()));
    final Vec3d step = getVelocity();
    if (step.length() < left) {
      return false;
    }
    setVelocity(step.normalize().multiply(left));
    return true;
  }

  private void lie(final ServerWorld world) {
    if (++lying >= LEFT_LYING_TICKS) {
      discard();
    } else if (blockGone(world)) {
      dropAndVanish();
    }
  }

  @Override
  protected boolean canHit(final Entity entity) {
    return !spent() && super.canHit(entity);
  }

  @Override
  protected ProjectileDeflection hitOrDeflect(final HitResult hit) {
    onCollision(hit);
    return ProjectileDeflection.NONE;
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    super.onEntityHit(hit);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    final Entity struck = hit.getEntity();
    final Entity thrower = getOwner();
    final boolean unaware =
        thrower instanceof ServerPlayerEntity attacker
            && StealthTargets.creature(struck)
            && struck instanceof LivingEntity target
            && Unaware.of(target, attacker, from);
    final DamageSource source =
        world.getDamageSources().create(StealthWeapons.THROWN_KNIFE, this, thrower);
    Hush.quietly(struck, () -> struck.damage(source, KnifeRules.damage(unaware)));
    hush(StealthSoundEvents.THROWING_KNIFE_HIT);
    dropAndVanish();
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    final Vec3d back = getVelocity().normalize().negate();
    super.onBlockHit(hit);
    if (!getWorld().isClient) {
      stickTo(hit.getBlockPos(), hit.getPos(), back);
      hush(StealthSoundEvents.THROWING_KNIFE_STICK);
    }
  }

  private void hush(final SoundEvent sound) {
    SoundPlayer.shared()
        .at(getWorld(), getPos(), SoundCue.player(sound, 0.6f, 1.0f).reaching(HEARD_WITHIN));
  }

  private void dropAndVanish() {
    if (!conjured) {
      Hush.quietly(this, () -> dropStack(getStack()));
    }
    discard();
  }

  @Override
  public void onPlayerCollision(final PlayerEntity player) {
    if (!(getWorld() instanceof ServerWorld world)
        || !stuck()
        || !player.isAlive()
        || player.isSpectator()) {
      return;
    }
    if (conjured
        ? player.isInCreativeMode()
        : player.getInventory().insertStack(getStack().copy())) {
      world
          .getChunkManager()
          .sendToOtherNearbyPlayers(
              this, new ItemPickupAnimationS2CPacket(getId(), player.getId(), 1));
      discard();
    }
  }

  @Override
  public boolean occludeVibrationSignals() {
    return true;
  }

  @Override
  public void emitGameEvent(final RegistryEntry<GameEvent> event, @Nullable final Entity entity) {}

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putDouble(KEY_FROM_X, from.x);
    nbt.putDouble(KEY_FROM_Y, from.y);
    nbt.putDouble(KEY_FROM_Z, from.z);
    nbt.putBoolean(KEY_SPENT, spent());
    nbt.putBoolean(KEY_CONJURED, conjured);
    nbt.putInt(KEY_LYING, lying);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    from =
        new Vec3d(nbt.getDouble(KEY_FROM_X), nbt.getDouble(KEY_FROM_Y), nbt.getDouble(KEY_FROM_Z));
    getDataTracker().set(SPENT, nbt.getBoolean(KEY_SPENT));
    conjured = nbt.getBoolean(KEY_CONJURED);
    lying = nbt.getInt(KEY_LYING);
  }
}
