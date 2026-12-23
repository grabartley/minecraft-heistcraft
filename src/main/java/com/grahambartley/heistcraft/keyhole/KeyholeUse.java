package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockUse;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.lock.pick.PickTiers;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class KeyholeUse {

  public static final String BOUND_KEY = "heistcraft.keyhole.bound";
  public static final String DISABLED_KEY = "heistcraft.keyhole.disabled";

  private KeyholeUse() {}

  public static void register() {
    UseBlockCallback.EVENT.register(KeyholeUse::onUseBlock);
  }

  public static ActionResult onUseBlock(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    final BlockPos pos = hit.getBlockPos();
    if (player.isSpectator()
        || !(world.getBlockState(pos).getBlock() instanceof KeyholeSwitchBlock block)) {
      return ActionResult.PASS;
    }
    if (hand != Hand.MAIN_HAND) {
      return ActionResult.CONSUME;
    }
    if (world instanceof ServerWorld server
        && world.getBlockEntity(pos) instanceof KeyholeSwitchBlockEntity entity) {
      use(server, pos, block, entity, player);
    }
    return ActionResult.SUCCESS;
  }

  private static void use(
      final ServerWorld world,
      final BlockPos pos,
      final KeyholeSwitchBlock block,
      final KeyholeSwitchBlockEntity entity,
      final PlayerEntity player) {
    final HeistCraftConfig config = ServerConfigHolder.current();
    final ItemStack held = player.getMainHandStack();
    final Optional<UUID> bound = entity.lockId();
    final Optional<UUID> keyId =
        held.getItem() instanceof KeyItem ? LockIdentity.of(held) : Optional.empty();
    final KeyholeOutcome outcome =
        KeyholeUseDecision.decide(
            new KeyholeAttempt(
                bound.isPresent(),
                keyId.isPresent(),
                bound.filter(id -> KeyAccess.hasAccess(player, id)).isPresent(),
                player.isSneaking(),
                Lockpicks.isLockpick(held),
                PickTiers.isPickable(block.metal())),
            config.switches(),
            config.locks().locksEnabled() && config.locks().lockpickingEnabled());
    switch (outcome) {
      case DISABLED -> player.sendMessage(Text.translatable(DISABLED_KEY), true);
      case BIND -> {
        entity.bind(keyId.orElseThrow());
        player.sendMessage(Text.translatable(BOUND_KEY), true);
        click(world, pos, ModSounds.lock());
      }
      case PULSE -> {
        LockUseEvents.OPENED.invoker().onOpened(world, pos, player);
        KeyholeCredits.shared().used(world, pos, player);
        KeyholeSignal.pulse(world, pos);
        click(world, pos, ModSounds.unlock());
      }
      case LATCH -> {
        LockUseEvents.OPENED.invoker().onOpened(world, pos, player);
        KeyholeCredits.shared().used(world, pos, player);
        KeyholeSignal.latch(world, pos);
        click(world, pos, ModSounds.unlock());
      }
      case PICK -> {
        final DoorLock lock = entity.asLock().orElseThrow();
        LockFeedback.give(
            world, pos, player, LockUse.beginPicking(pos, player, lock, config.locks()));
      }
      case UNPICKABLE -> LockFeedback.give(world, pos, player, LockOutcome.PICK_UNPICKABLE);
      case RATTLE -> LockFeedback.give(world, pos, player, LockOutcome.NO_KEY);
    }
  }

  private static void click(final ServerWorld world, final BlockPos pos, final SoundEvent sound) {
    SoundPlayer.shared()
        .atBlock(world, pos, SoundCue.block(sound, LockFeedback.VOLUME, LockFeedback.PITCH));
  }
}
