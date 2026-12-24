package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class KitSoundEvents {

  public static final SoundEvent STETHOSCOPE_CLICK = event("item.stethoscope.click");
  public static final SoundEvent ROPE_CUT = event("item.rope_cutters.cut");
  public static final SoundEvent DRILL_MOUNT = event("block.thermal_drill.mount");
  public static final SoundEvent DRILL_RUN = event("block.thermal_drill.run");
  public static final SoundEvent DRILL_THROUGH = event("block.thermal_drill.through");

  public static final SoundEvent GLASS_SCORE = event("item.glass_cutter.score");
  public static final SoundEvent GLASS_POP = event("item.glass_cutter.pop");
  public static final SoundEvent HOOK_SHOT = event("item.grappling_hook.shot");
  public static final SoundEvent HOOK_REEL = event("item.grappling_hook.reel");
  public static final SoundEvent HOOK_CATCH = event("item.grappling_hook.catch");
  public static final SoundEvent HOOK_CLANK = event("item.grappling_hook.clank");
  public static final SoundEvent WINCH_RATCHET = event("block.portcullis_winch.ratchet");
  public static final SoundEvent WINCH_DROP = event("block.portcullis_winch.drop");

  public static final List<SoundEvent> ALL =
      List.of(
          STETHOSCOPE_CLICK,
          ROPE_CUT,
          DRILL_MOUNT,
          DRILL_RUN,
          DRILL_THROUGH,
          GLASS_SCORE,
          GLASS_POP,
          HOOK_SHOT,
          HOOK_REEL,
          HOOK_CATCH,
          HOOK_CLANK,
          WINCH_RATCHET,
          WINCH_DROP);

  private KitSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
