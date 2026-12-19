package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ExplosiveSoundEvents {

  public static final SoundEvent GRENADE_PIN = event("item.grenade.pin");
  public static final SoundEvent GRENADE_BOUNCE = event("entity.grenade.bounce");
  public static final SoundEvent FLASHBANG_BURST = event("entity.flashbang.burst");
  public static final SoundEvent SMOKE_BURST = event("entity.smoke_grenade.burst");
  public static final SoundEvent SLEEP_GAS_BURST = event("entity.sleep_gas_grenade.burst");
  public static final SoundEvent STICKY_BOMB_STICK = event("entity.sticky_bomb.stick");
  public static final SoundEvent DETONATOR_LINK = event("item.detonator.link");
  public static final SoundEvent DETONATOR_FIRE = event("item.detonator.fire");

  public static final List<SoundEvent> ALL =
      List.of(
          GRENADE_PIN,
          GRENADE_BOUNCE,
          FLASHBANG_BURST,
          SMOKE_BURST,
          SLEEP_GAS_BURST,
          STICKY_BOMB_STICK,
          DETONATOR_LINK,
          DETONATOR_FIRE);

  private ExplosiveSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
