package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.sound.SoundCue;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public enum VillageNotice {
  CAUGHT("heistcraft.village.caught", SoundEvents.ENTITY_VILLAGER_NO, 1.0F),
  GOLEMS("heistcraft.village.golems", SoundEvents.ENTITY_IRON_GOLEM_REPAIR, 0.6F),
  FORGIVEN("heistcraft.village.forgiven", SoundEvents.ENTITY_VILLAGER_YES, 1.0F);

  private final String key;
  private final SoundCue cue;

  VillageNotice(final String key, final SoundEvent sound, final float pitch) {
    this.key = key;
    this.cue = SoundCue.player(sound, 1.0F, pitch).in(SoundCategory.NEUTRAL);
  }

  public String key() {
    return key;
  }

  public SoundCue cue() {
    return cue;
  }

  Text text() {
    return Text.translatable(key);
  }
}
