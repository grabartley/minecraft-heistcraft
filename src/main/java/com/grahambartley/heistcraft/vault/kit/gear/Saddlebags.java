package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public final class Saddlebags {

  public static final int LOOT_BAGS_CARRIED = 2;
  public static final GearStore STORE =
      new GearStore(stack -> stack.isIn(GearTags.LOOT_BAGS), LOOT_BAGS_CARRIED, LOOT_BAGS_CARRIED);

  private Saddlebags() {}

  public static void register() {
    UseEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) -> use(player, world, hand, entity));
  }

  static ActionResult use(
      final PlayerEntity player, final World world, final Hand hand, final Entity entity) {
    if (player.isSpectator()
        || !(entity instanceof AbstractHorseEntity horse)
        || !(horse instanceof SaddlebagMount mount)
        || !horse.getType().isIn(GearTags.SADDLEBAG_MOUNTS)) {
      return ActionResult.PASS;
    }
    final ItemStack held = player.getStackInHand(hand);
    final ItemStack worn = mount.heistcraft$saddlebags();
    if (worn.isEmpty()) {
      return held.isOf(HeistGear.saddlebags()) && horse.isSaddled()
          ? putOn(player, world, horse, mount, held)
          : ActionResult.PASS;
    }
    if (!player.isSneaking()) {
      return ActionResult.PASS;
    }
    if (held.isEmpty()) {
      return takeOut(player, world, horse, mount, hand, worn);
    }
    return held.isIn(GearTags.LOOT_BAGS)
        ? load(player, world, horse, mount, held, worn)
        : ActionResult.PASS;
  }

  private static ActionResult putOn(
      final PlayerEntity player,
      final World world,
      final AbstractHorseEntity horse,
      final SaddlebagMount mount,
      final ItemStack held) {
    if (!world.isClient) {
      mount.heistcraft$setSaddlebags(held.copyWithCount(1));
      held.decrementUnlessCreative(1, player);
      world.playSoundFromEntity(
          null, horse, SoundEvents.ENTITY_HORSE_SADDLE, SoundCategory.NEUTRAL, 1.0f, 0.8f);
    }
    return ActionResult.success(world.isClient);
  }

  private static ActionResult load(
      final PlayerEntity player,
      final World world,
      final AbstractHorseEntity horse,
      final SaddlebagMount mount,
      final ItemStack held,
      final ItemStack worn) {
    if (STORE.room(worn, held) <= 0) {
      return ActionResult.FAIL;
    }
    if (!world.isClient) {
      final ItemStack bags = worn.copy();
      STORE.put(bags, held);
      mount.heistcraft$setSaddlebags(bags);
      world.playSoundFromEntity(
          null, horse, SoundEvents.ITEM_BUNDLE_INSERT, SoundCategory.NEUTRAL, 1.0f, 0.8f);
    }
    return ActionResult.success(world.isClient);
  }

  private static ActionResult takeOut(
      final PlayerEntity player,
      final World world,
      final AbstractHorseEntity horse,
      final SaddlebagMount mount,
      final Hand hand,
      final ItemStack worn) {
    if (!world.isClient) {
      final ItemStack bags = worn.copy();
      final Optional<ItemStack> bag = STORE.takeFirst(bags);
      mount.heistcraft$setSaddlebags(bag.isPresent() ? bags : ItemStack.EMPTY);
      player.setStackInHand(hand, bag.orElse(bags));
      world.playSoundFromEntity(
          null, horse, SoundEvents.ITEM_BUNDLE_REMOVE_ONE, SoundCategory.NEUTRAL, 1.0f, 0.8f);
    }
    return ActionResult.success(world.isClient);
  }
}
