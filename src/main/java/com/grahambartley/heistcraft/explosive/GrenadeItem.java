package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class GrenadeItem extends HeldThrowItem {

  private final Grenade grenade;

  public GrenadeItem(final Settings settings, final Grenade grenade) {
    super(settings);
    this.grenade = grenade;
  }

  public Grenade grenade() {
    return grenade;
  }

  @Override
  protected void onReadied(final ServerWorld world, final PlayerEntity user) {
    SoundPlayer.shared()
        .atEntity(user, SoundCue.player(ExplosiveSoundEvents.GRENADE_PIN, 1.0f, 1.0f));
  }

  @Override
  public void usageTick(
      final World world, final LivingEntity user, final ItemStack stack, final int left) {
    final int pulled = getMaxUseTime(stack, user) - left + 1;
    if (!(world instanceof ServerWorld server) || grenade.fuseLeft(pulled) > 0) {
      return;
    }
    user.clearActiveItem();
    stack.decrementUnlessCreative(1, user);
    GrenadeBursts.burst(
        grenade, server, user.getPos().add(0.0, user.getHeight() / 2.0, 0.0), user, user);
  }

  @Override
  protected ThrownItemEntity thrown(
      final ServerWorld world, final LivingEntity user, final ItemStack one, final int heldTicks) {
    return GrenadeEntity.thrown(world, user, one, grenade.fuseLeft(heldTicks));
  }
}
