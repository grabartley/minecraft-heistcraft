package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.guns.api.GunChannels;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class CrawlClips {

  public static final Identifier SET = Identifier.of(HeistCraft.MOD_ID, "downed");
  public static final Clip CRAWL = new Clip(SET, "downed_crawl");
  public static final Clip LIE = new Clip(SET, "downed_still");
  public static final Clip AIM = new Clip(SET, "downed_gun");
  public static final ClipChannel GUN_ARM =
      new ClipChannel(
          Identifier.of(HeistCraft.MOD_ID, "downed_gun"),
          GunChannels.move(Hand.MAIN_HAND).priority() + 1);

  private static final int BLEND_TICKS = 4;
  private static final int LOOK_EVERY = 5;
  private static final double STILL_WITHIN = 0.05;
  private static final Map<UUID, Vec3d> LAST_SEEN = new HashMap<>();

  private CrawlClips() {}

  static void start(final ServerPlayerEntity player) {
    LAST_SEEN.put(player.getUuid(), player.getPos());
    play(player, playOf(LIE));
    aimWhatTheyHold(player);
  }

  static void tick(final ServerPlayerEntity player, final int ticksLeft) {
    aimWhatTheyHold(player);
    if (ticksLeft % LOOK_EVERY != 0) {
      return;
    }
    final Vec3d now = player.getPos();
    final Vec3d before = LAST_SEEN.put(player.getUuid(), now);
    play(player, playOf(clipFor(before == null ? now : before, now)));
  }

  static Clip clipFor(final Vec3d before, final Vec3d now) {
    return now.isInRange(before, STILL_WITHIN) ? LIE : CRAWL;
  }

  static ClipPlay playOf(final Clip clip) {
    final ClipPlay play = ClipPlay.held(clip, ClipChannel.POSE).blending(BLEND_TICKS, BLEND_TICKS);
    return clip.equals(LIE) ? play.keepingHandsStill() : play;
  }

  static ClipPlay aiming() {
    return ClipPlay.held(AIM, GUN_ARM)
        .blending(BLEND_TICKS, BLEND_TICKS)
        .followingLook()
        .keepingHandsStill()
        .with(ClipHand.ONLY_MAIN);
  }

  static void stop(final ServerPlayerEntity player) {
    forget(player);
    PlayerClips.stop(player, GUN_ARM);
    PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().set().equals(SET))
        .ifPresent(play -> PlayerClips.stop(player, ClipChannel.POSE));
  }

  static void forget(final ServerPlayerEntity player) {
    LAST_SEEN.remove(player.getUuid());
  }

  static void clear() {
    LAST_SEEN.clear();
  }

  private static void aimWhatTheyHold(final ServerPlayerEntity player) {
    if (player.getMainHandStack().isEmpty()) {
      PlayerClips.stop(player, GUN_ARM);
    } else {
      play(player, aiming());
    }
  }

  private static void play(final ServerPlayerEntity player, final ClipPlay play) {
    if (PlayerClips.playing(player, play.channel())
        .filter(playing -> playing.clip().equals(play.clip()))
        .isEmpty()) {
      PlayerClips.start(player, play);
    }
  }
}
