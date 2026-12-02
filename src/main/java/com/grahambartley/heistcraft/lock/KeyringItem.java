package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;

public class KeyringItem extends Item {

  public static final String EMPTY_KEY = "heistcraft.keyring.tooltip.empty";
  public static final String COUNT_KEY = "heistcraft.keyring.tooltip.count";

  private static final float VOLUME = 0.8f;
  private static final float PITCH = 0.8f;

  public KeyringItem(final Settings settings) {
    super(settings);
  }

  @Override
  public boolean onStackClicked(
      final ItemStack keyring,
      final Slot slot,
      final ClickType clickType,
      final PlayerEntity player) {
    if (clickType != ClickType.RIGHT) {
      return false;
    }
    final ItemStack clicked = slot.getStack();
    if (clicked.isEmpty()) {
      return takeOut(keyring, key -> slot.insertStack(key).isEmpty(), player);
    }
    if (!slot.canTakePartial(player) || !accepts(keyring, clicked)) {
      return false;
    }
    add(keyring, slot.takeStack(1), player);
    return true;
  }

  @Override
  public boolean onClicked(
      final ItemStack keyring,
      final ItemStack cursor,
      final Slot slot,
      final ClickType clickType,
      final PlayerEntity player,
      final StackReference cursorReference) {
    if (clickType != ClickType.RIGHT || !slot.canTakePartial(player)) {
      return false;
    }
    if (cursor.isEmpty()) {
      return takeOut(keyring, cursorReference::set, player);
    }
    if (!accepts(keyring, cursor)) {
      return false;
    }
    add(keyring, cursor.split(1), player);
    return true;
  }

  @Override
  public void appendTooltip(
      final ItemStack keyring,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    final KeyringContents contents = KeyringContents.of(keyring);
    if (contents.isEmpty()) {
      lines.add(Text.translatable(EMPTY_KEY).formatted(Formatting.GRAY));
      return;
    }
    lines.add(Text.translatable(COUNT_KEY, contents.size(), capacity()).formatted(Formatting.GRAY));
    for (final ItemStack key : contents.keys()) {
      lines.add(
          Text.literal(" ")
              .append(key.getName())
              .append(" ")
              .append(
                  LockIdentity.of(key)
                      .map(LockLabel::shortIdOf)
                      .map(Text::literal)
                      .orElseGet(() -> Text.translatable(KeyItem.UNCUT_KEY)))
              .formatted(Formatting.GRAY));
    }
  }

  @Override
  public void onItemEntityDestroyed(final ItemEntity entity) {
    final ContainerComponent held =
        entity.getStack().set(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
    if (held != null) {
      ItemUsage.spawnItemContents(entity, held.iterateNonEmpty());
    }
  }

  private static boolean accepts(final ItemStack keyring, final ItemStack candidate) {
    return KeyringContents.of(keyring).accepts(candidate, capacity());
  }

  private static SoundCue cue(final SoundEvent sound, final PlayerEntity player) {
    return SoundCue.block(sound, VOLUME, PITCH).in(player.getSoundCategory());
  }

  private static void add(final ItemStack keyring, final ItemStack key, final PlayerEntity player) {
    final KeyringContents filled = KeyringContents.of(keyring).with(key);
    filled.applyTo(keyring);
    SoundPlayer.shared().atEntity(player, cue(SoundEvents.ITEM_BUNDLE_INSERT, player));
    if (filled.isFull(capacity())) {
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.KEYRING_FILLED);
    }
  }

  private static boolean takeOut(
      final ItemStack keyring, final Predicate<ItemStack> destination, final PlayerEntity player) {
    final KeyringContents contents = KeyringContents.of(keyring);
    final Optional<ItemStack> last = contents.last();
    if (last.isEmpty() || !destination.test(last.get().copy())) {
      return false;
    }
    contents.withoutLast().applyTo(keyring);
    SoundPlayer.shared().atEntity(player, cue(SoundEvents.ITEM_BUNDLE_REMOVE_ONE, player));
    return true;
  }

  private static int capacity() {
    return ServerConfigHolder.current().locks().keyringCapacity();
  }
}
