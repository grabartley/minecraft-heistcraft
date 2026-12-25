package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import net.minecraft.item.Items;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;

final class EnemyCueEffects {

  private static final float SOFT = 0.35f;
  private static final float STEP_VOLUME = 0.15f;

  private EnemyCueEffects() {}

  static void play(final CountingOrderEntity enemy, final EnemyCue cue) {
    if (enemy.isSilent() || enemy.isCarried()) {
      return;
    }
    switch (cue) {
      case FOOTSTEP -> footstep(enemy);
      case HEAVY_STEP -> ClipBurst.sound(enemy, EnemySoundEvents.BAILIFF_STEP, 1.4f, 1.0f);
      case ARMOUR_CLANK -> ClipBurst.sound(enemy, EnemySoundEvents.BAILIFF_CLANK, 0.8f, 1.0f);
      case KEY_JINGLE -> ClipBurst.sound(enemy, SoundEvents.BLOCK_CHAIN_STEP, 0.25f, 1.4f);
      case KEY_SCATTER -> ClipBurst.of(enemy, Items.TRIPWIRE_HOOK, 8, SoundEvents.BLOCK_CHAIN_FALL);
      case PAPER_RUSTLE -> {
        ClipBurst.of(enemy, Items.PAPER, 1, SoundEvents.ITEM_BOOK_PAGE_TURN, SOFT, 1.2f);
      }
      case PAPER_SCATTER -> ClipBurst.of(enemy, Items.PAPER, 10, SoundEvents.ITEM_BOOK_PAGE_TURN);
      case COIN_CLINK -> {
        ClipBurst.of(
            enemy, Items.GOLD_NUGGET, 1, SoundEvents.BLOCK_NETHER_GOLD_ORE_STEP, SOFT, 1.6f);
      }
      case COIN_SCATTER -> {
        ClipBurst.of(enemy, Items.GOLD_NUGGET, 24, SoundEvents.BLOCK_CHAIN_BREAK);
      }
    }
  }

  private static void footstep(final CountingOrderEntity enemy) {
    if (!enemy.isOnGround()) {
      return;
    }
    final BlockSoundGroup ground =
        enemy.getWorld().getBlockState(enemy.getSteppingPos()).getSoundGroup();
    ClipBurst.sound(
        enemy, ground.getStepSound(), ground.getVolume() * STEP_VOLUME, ground.getPitch());
  }
}
