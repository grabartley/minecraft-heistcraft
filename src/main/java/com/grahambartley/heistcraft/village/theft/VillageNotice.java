package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import java.util.function.Supplier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public enum VillageNotice {
  CAUGHT("heistcraft.village.caught", () -> SoundEvents.ENTITY_VILLAGER_NO),
  GOLEMS("heistcraft.village.golems", ModSounds::golemsTurn),
  FORGIVEN("heistcraft.village.forgiven", () -> SoundEvents.ENTITY_VILLAGER_YES);

  private final String key;
  private final Supplier<SoundEvent> sound;

  VillageNotice(final String key, final Supplier<SoundEvent> sound) {
    this.key = key;
    this.sound = sound;
  }

  public String key() {
    return key;
  }

  public SoundCue cue() {
    return SoundCue.player(sound.get(), 1.0F, 1.0F).in(SoundCategory.NEUTRAL);
  }

  Text text() {
    return Text.translatable(key);
  }
}
