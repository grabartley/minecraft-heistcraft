package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipPlay;
import com.grahambartley.shared.animation.api.PlayerClips;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class CrawlClips {

  public static final Identifier FILE = Identifier.of(HeistCraft.MOD_ID, "downed");
  public static final Clip CRAWL = new Clip(FILE, "downed_crawl");
  public static final Clip LIE = new Clip(FILE, "downed_still");

  private static final int BLEND_TICKS = 4;
  private static final int LOOK_EVERY = 5;
  private static final double STILL_WITHIN = 0.05;
  private static final Map<UUID, Vec3d> LAST_SEEN = new HashMap<>();

  private CrawlClips() {}

  static void start(final ServerPlayerEntity player) {
    LAST_SEEN.put(player.getUuid(), player.getPos());
    play(player, LIE);
  }

  static void tick(final ServerPlayerEntity player, final int ticksLeft) {
    if (ticksLeft % LOOK_EVERY != 0) {
      return;
    }
    final Vec3d now = player.getPos();
    final Vec3d before = LAST_SEEN.put(player.getUuid(), now);
    play(player, clipFor(before == null ? now : before, now));
  }

  static Clip clipFor(final Vec3d before, final Vec3d now) {
    return now.isInRange(before, STILL_WITHIN) ? LIE : CRAWL;
  }

  static ClipPlay playOf(final Clip clip) {
    final ClipPlay play = ClipPlay.held(clip, ClipChannel.POSE).blending(BLEND_TICKS, BLEND_TICKS);
    return clip.equals(LIE) ? play.keepingHandsStill() : play;
  }

  static void stop(final ServerPlayerEntity player) {
    LAST_SEEN.remove(player.getUuid());
    PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().file().equals(FILE))
        .ifPresent(play -> PlayerClips.stop(player, ClipChannel.POSE));
  }

  static void clear() {
    LAST_SEEN.clear();
  }

  private static void play(final ServerPlayerEntity player, final Clip clip) {
    if (PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().equals(clip))
        .isEmpty()) {
      PlayerClips.start(player, playOf(clip));
    }
  }
}
