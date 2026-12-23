package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class StealthSoundEvents {

  public static final SoundEvent COSH_KNOCK_OUT = event("item.cosh.knock_out");
  public static final SoundEvent THROWING_KNIFE_THROW = event("item.throwing_knife.throw");
  public static final SoundEvent THROWING_KNIFE_HIT = event("entity.throwing_knife.hit");
  public static final SoundEvent THROWING_KNIFE_STICK = event("entity.throwing_knife.stick");
  public static final SoundEvent FIBRE_WIRE_TIGHTEN = event("item.fibre_wire.tighten");
  public static final SoundEvent TRANQUILLISER_SHOT = event("item.tranquilliser_pistol.shot");
  public static final SoundEvent SLEEP_DART_HIT = event("entity.sleep_dart.hit");

  public static final List<SoundEvent> ALL =
      List.of(
          COSH_KNOCK_OUT,
          THROWING_KNIFE_THROW,
          THROWING_KNIFE_HIT,
          THROWING_KNIFE_STICK,
          FIBRE_WIRE_TIGHTEN,
          TRANQUILLISER_SHOT,
          SLEEP_DART_HIT);

  private StealthSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
