package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class DetonatorItem extends Item {

  public static final String LINKED_KEY = "heistcraft.detonator.linked";
  public static final String FULL_KEY = "heistcraft.detonator.full";
  public static final String OTHER_DETONATOR_KEY = "heistcraft.detonator.other_detonator";
  public static final String CLEARED_KEY = "heistcraft.detonator.cleared";
  public static final String FIRED_KEY = "heistcraft.detonator.fired";
  public static final String NONE_IN_RANGE_KEY = "heistcraft.detonator.none_in_range";
  public static final String TOOLTIP_KEY = "item.heistcraft.detonator.links";

  public DetonatorItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack detonator = user.getStackInHand(hand);
    if (world instanceof ServerWorld server) {
      final ItemStack other =
          user.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
      if (!user.isSneaking()) {
        fire(server, user, detonator);
      } else if (other.isOf(Explosives.stickyBomb())) {
        link(server, user, detonator, other);
      } else if (other.isEmpty()) {
        detonator.set(Explosives.detonatorLink(), DetonatorLink.fresh());
        user.sendMessage(Text.translatable(CLEARED_KEY), true);
      }
    }
    return TypedActionResult.success(detonator, world.isClient);
  }

  public static DetonatorLink linkOf(final ItemStack detonator) {
    final DetonatorLink link = detonator.get(Explosives.detonatorLink());
    if (link != null) {
      return link;
    }
    final DetonatorLink fresh = DetonatorLink.fresh();
    detonator.set(Explosives.detonatorLink(), fresh);
    return fresh;
  }

  private static void link(
      final ServerWorld world,
      final PlayerEntity user,
      final ItemStack detonator,
      final ItemStack bombs) {
    final DetonatorLink link = linkOf(detonator);
    final UUID already = bombs.get(Explosives.linkedDetonator());
    if (already != null) {
      user.sendMessage(
          Text.translatable(
              already.equals(link.id()) ? LINKED_KEY : OTHER_DETONATOR_KEY,
              link.linked(),
              DetonatorLink.MOST_BOMBS),
          true);
      return;
    }
    final int taking = link.taking(bombs.getCount());
    if (taking == 0) {
      user.sendMessage(Text.translatable(FULL_KEY, DetonatorLink.MOST_BOMBS), true);
      return;
    }
    if (taking == bombs.getCount()) {
      bombs.set(Explosives.linkedDetonator(), link.id());
    } else {
      final ItemStack linked = bombs.split(taking);
      linked.set(Explosives.linkedDetonator(), link.id());
      user.getInventory().offerOrDrop(linked);
    }
    final DetonatorLink now = link.withLinked(taking);
    detonator.set(Explosives.detonatorLink(), now);
    user.sendMessage(Text.translatable(LINKED_KEY, now.linked(), DetonatorLink.MOST_BOMBS), true);
    play(world, user, ExplosiveSoundEvents.DETONATOR_LINK);
  }

  private static void fire(
      final ServerWorld world, final PlayerEntity user, final ItemStack detonator) {
    play(world, user, ExplosiveSoundEvents.DETONATOR_FIRE);
    final DetonatorLink link = detonator.get(Explosives.detonatorLink());
    final List<StickyBombEntity> bombs =
        link == null ? List.of() : linkedNear(world, user, link.id());
    if (bombs.isEmpty()) {
      user.sendMessage(Text.translatable(NONE_IN_RANGE_KEY), true);
      return;
    }
    bombs.forEach(bomb -> bomb.fire(world));
    detonator.set(Explosives.detonatorLink(), link.fired(bombs.size()));
    user.sendMessage(Text.translatable(FIRED_KEY, bombs.size()), true);
  }

  public static List<StickyBombEntity> linkedNear(
      final ServerWorld world, final PlayerEntity user, final UUID id) {
    return world.getEntitiesByClass(
        StickyBombEntity.class,
        new Box(user.getBlockPos()).expand(DetonatorLink.RANGE),
        bomb ->
            bomb.detonator().filter(id::equals).isPresent()
                && bomb.getPos().isInRange(user.getPos(), DetonatorLink.RANGE));
  }

  private static void play(
      final ServerWorld world, final PlayerEntity user, final SoundEvent sound) {
    SoundPlayer.shared()
        .at(
            world,
            user.getPos(),
            new SoundCue(sound, SoundCategory.PLAYERS, 1.0f, 1.0f, SoundCue.DEFAULT_RADIUS));
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    final DetonatorLink link = stack.get(Explosives.detonatorLink());
    tooltip.add(
        Text.translatable(TOOLTIP_KEY, link == null ? 0 : link.linked(), DetonatorLink.MOST_BOMBS)
            .formatted(Formatting.GRAY));
  }
}
