package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.explosive.ThrownProp;
import com.grahambartley.heistcraft.explosive.ThrownSpin;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.enemy.GuardLures;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class NoisemakerEntity extends ThrownItemEntity implements ThrownProp {

  private static final String KEY_LANDED = "ringing_for";
  private static final float HIGH_PITCH = 1.6f;
  private static final float LOW_PITCH = 1.2f;
  private static final int NOT_LANDED = -1;
  private static final TrackedData<Boolean> LANDED =
      DataTracker.registerData(NoisemakerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  private final ThrownSpin spin = new ThrownSpin();
  private int ringingFor = NOT_LANDED;

  public NoisemakerEntity(final EntityType<? extends NoisemakerEntity> type, final World world) {
    super(type, world);
  }

  public NoisemakerEntity(final World world, final LivingEntity thrower) {
    super(HeistGear.noisemakerEntity(), thrower, world);
  }

  @Override
  protected Item getDefaultItem() {
    return HeistGear.noisemaker();
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(LANDED, false);
  }

  public boolean isRinging() {
    return dataTracker.get(LANDED);
  }

  private void land() {
    ringingFor = 0;
    dataTracker.set(LANDED, true);
  }

  @Override
  public void tick() {
    if (!isRinging()) {
      super.tick();
      if (getWorld().isClient) {
        spin.advance(getPos().subtract(prevX, prevY, prevZ), false);
      }
      return;
    }
    baseTick();
    setVelocity(0.0, getVelocity().y, 0.0);
    applyGravity();
    move(MovementType.SELF, getVelocity());
    if (isOnGround()) {
      setVelocity(Vec3d.ZERO);
    }
    if (getWorld() instanceof ServerWorld world) {
      ring(world);
    }
  }

  private void ring(final ServerWorld world) {
    if (NoisemakerRing.ringsAt(ringingFor)) {
      SoundPlayer.shared()
          .at(
              world,
              getPos(),
              new SoundCue(
                  SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(),
                  SoundCategory.PLAYERS,
                  1.0f,
                  NoisemakerRing.highNoteAt(ringingFor) ? HIGH_PITCH : LOW_PITCH,
                  (int) GuardLures.HEARD_WITHIN));
      GuardLures.lure(world, getBlockPos());
    }
    ringingFor++;
    if (NoisemakerRing.doneAt(ringingFor)) {
      discard();
    }
  }

  @Override
  public void onSpawnPacket(final EntitySpawnS2CPacket packet) {
    super.onSpawnPacket(packet);
    spin.aim(getVelocity());
  }

  @Override
  public ThrownSpin spin() {
    return spin;
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
  }

  @Override
  public Optional<Vec3d> stuckFacing() {
    return isRinging() ? Optional.of(new Vec3d(0.0, 1.0, 0.0)) : Optional.empty();
  }

  @Override
  public void emitGameEvent(final RegistryEntry<GameEvent> event, final Entity emitter) {}

  @Override
  protected void onCollision(final HitResult hit) {
    if (!getWorld().isClient && !isRinging()) {
      final Vec3d at =
          hit instanceof EntityHitResult struck
              ? new Vec3d(hit.getPos().x, struck.getEntity().getY(), hit.getPos().z)
              : hit.getPos();
      setVelocity(Vec3d.ZERO);
      setPosition(at.x, at.y, at.z);
      land();
    }
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putInt(KEY_LANDED, ringingFor);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    if (nbt.contains(KEY_LANDED) && nbt.getInt(KEY_LANDED) != NOT_LANDED) {
      land();
      ringingFor = nbt.getInt(KEY_LANDED);
    }
  }
}
