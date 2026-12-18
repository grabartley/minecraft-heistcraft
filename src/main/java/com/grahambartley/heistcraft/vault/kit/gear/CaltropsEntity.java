package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CaltropsEntity extends Entity {

  private static final String KEY_AGE = "lying_for";
  private static final double GRAVITY = 0.04;
  private static final double DRAG = 0.98;
  private static final float STEP_VOLUME = 0.6f;
  private static final float STEP_PITCH = 1.4f;

  private int lyingFor;

  public CaltropsEntity(final EntityType<? extends CaltropsEntity> type, final World world) {
    super(type, world);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {}

  @Override
  public void tick() {
    super.tick();
    setVelocity(getVelocity().add(0.0, -GRAVITY, 0.0).multiply(DRAG, DRAG, DRAG));
    move(MovementType.SELF, getVelocity());
    if (isOnGround()) {
      setVelocity(Vec3d.ZERO);
    }
    if (getWorld().isClient) {
      return;
    }
    if (++lyingFor >= CaltropsField.LIFETIME_TICKS) {
      discard();
      return;
    }
    if (isOnGround()) {
      slowWalkers();
    }
  }

  private void slowWalkers() {
    final Box field = CaltropsField.around(getPos());
    for (final LivingEntity walker :
        getWorld()
            .getEntitiesByClass(LivingEntity.class, field, EntityPredicates.EXCEPT_SPECTATOR)) {
      if (CaltropsField.steppedOn(field, walker.getPos(), walker.isOnGround())) {
        if (!walker.hasStatusEffect(StatusEffects.SLOWNESS)) {
          SoundPlayer.shared()
              .atBlock(
                  getWorld(),
                  walker.getBlockPos(),
                  SoundCue.block(SoundEvents.BLOCK_SWEET_BERRY_BUSH_BREAK, STEP_VOLUME, STEP_PITCH)
                      .in(SoundCategory.NEUTRAL));
        }
        walker.addStatusEffect(
            new StatusEffectInstance(
                StatusEffects.SLOWNESS,
                CaltropsField.SLOWNESS_TICKS,
                CaltropsField.SLOWNESS_AMPLIFIER),
            this);
      }
    }
  }

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {
    lyingFor = nbt.getInt(KEY_AGE);
  }

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {
    nbt.putInt(KEY_AGE, lyingFor);
  }
}
