package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.thrown.RecoverablePropEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;

public class ThrowingKnifeEntity extends RecoverablePropEntity {

  public static final float SPEED = 2.0f;
  private static final double BLADE_IN_BLOCK = 0.08;
  private static final int HEARD_WITHIN = 8;

  public ThrowingKnifeEntity(
      final EntityType<? extends ThrowingKnifeEntity> type, final World world) {
    super(type, world);
  }

  public static ThrowingKnifeEntity thrown(
      final World world, final LivingEntity thrower, final ItemStack one) {
    final ThrowingKnifeEntity knife =
        new ThrowingKnifeEntity(StealthWeapons.throwingKnifeEntity(), world);
    knife.leave(thrower, one);
    return knife;
  }

  @Override
  protected Item getDefaultItem() {
    return StealthWeapons.throwingKnife();
  }

  @Override
  protected double range() {
    return KnifeRules.RANGE;
  }

  @Override
  public double sunkIn() {
    return BLADE_IN_BLOCK;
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
            && Unaware.of(target, attacker, from());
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

  @Override
  protected void dropAndVanish() {
    Hush.quietly(this, super::dropAndVanish);
  }

  @Override
  public boolean occludeVibrationSignals() {
    return true;
  }

  @Override
  public void emitGameEvent(final RegistryEntry<GameEvent> event, @Nullable final Entity entity) {}
}
