package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class GadgetSoundEvents {

  public static final SoundEvent JAMMER_SHOT = event("item.redstone_jammer.shot");
  public static final SoundEvent JAMMER_ACTIVATE = event("entity.jammer_dart.activate");
  public static final SoundEvent NET_SHOT = event("item.net_launcher.shot");
  public static final SoundEvent NET_CATCH = event("entity.net.catch");
  public static final SoundEvent NET_MISS = event("entity.net.miss");
  public static final SoundEvent HARPOON_SHOT = event("item.harpoon_gun.shot");
  public static final SoundEvent HARPOON_HOOK = event("entity.harpoon.hook");
  public static final SoundEvent HARPOON_STICK = event("entity.harpoon.stick");
  public static final SoundEvent ZIPLINE_STRING = event("entity.harpoon.string");
  public static final SoundEvent ZIPLINE_RIDE = event("entity.harpoon.ride");
  public static final SoundEvent PAINT_SHOT = event("item.paint_marker.shot");
  public static final SoundEvent PAINT_SPLAT = event("entity.paint_pellet.splat");
  public static final SoundEvent FLARE_SHOT = event("item.flare_gun.shot");
  public static final SoundEvent FLARE_BURN = event("entity.flare.burn");
  public static final SoundEvent GAS_SHOT = event("item.gas_launcher.shot");

  public static final List<SoundEvent> ALL =
      List.of(
          JAMMER_SHOT,
          JAMMER_ACTIVATE,
          NET_SHOT,
          NET_CATCH,
          NET_MISS,
          HARPOON_SHOT,
          HARPOON_HOOK,
          HARPOON_STICK,
          ZIPLINE_STRING,
          ZIPLINE_RIDE,
          PAINT_SHOT,
          PAINT_SPLAT,
          FLARE_SHOT,
          FLARE_BURN,
          GAS_SHOT);

  private GadgetSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
