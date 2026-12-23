package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.item.Throws;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ThrowingKnifeItem extends Item {

  private static final int HEARD_WITHIN = 8;

  public ThrowingKnifeItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    Throws.launch(
        world,
        user,
        stack,
        ThrowingKnifeEntity.SPEED,
        0.0f,
        SoundCue.player(StealthSoundEvents.THROWING_KNIFE_THROW, 0.5f, 1.0f).reaching(HEARD_WITHIN),
        one -> ThrowingKnifeEntity.thrown(world, user, one));
    return TypedActionResult.success(stack, world.isClient());
  }
}
