package com.grahambartley.heistcraft.passive;

import static com.grahambartley.heistcraft.passive.SkillValues.id;
import static com.grahambartley.heistcraft.passive.SkillValues.valueOr;

import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PowerUse;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public final class ConPassives {

  private static final Identifier BRANCH = id("con");
  private static final Identifier NOTHING_TO_SEE = id("con/nothing_to_see");
  private static final Identifier TELL_CUT = id("tell_cut");
  private static final Identifier DISGUISE_SPRINT_TELL = id("disguise_sprint_tell");
  private static final Identifier GUARDED_ROOM_TELL = id("guarded_room_tell");
  private static final Identifier PICKPOCKET_SECONDS = id("pickpocket_seconds");
  private static final Identifier KEY_IMPRESSION_SECONDS = id("key_impression_seconds");
  private static final Identifier STAFF_KEY_ALWAYS = id("staff_key_always");
  private static final Identifier COOLDOWN_CUT = id("con_cooldown_cut");
  private static final double TICKS_PER_SECOND = 20.0;

  private ConPassives() {}

  public static List<Double> tellCuts(final PlayerEntity player) {
    return PlayerSkills.values(player, TELL_CUT);
  }

  public static double sprintingTell(final PlayerEntity player, final double usual) {
    return valueOr(player, DISGUISE_SPRINT_TELL, usual);
  }

  public static double staffOnlyTell(final PlayerEntity player, final double usual) {
    return valueOr(player, GUARDED_ROOM_TELL, usual);
  }

  public static int pickpocketTicks(final PlayerEntity player, final int usual) {
    return ticksOr(player, PICKPOCKET_SECONDS, usual);
  }

  public static int keyImpressionTicks(final PlayerEntity player, final int usual) {
    return ticksOr(player, KEY_IMPRESSION_SECONDS, usual);
  }

  public static boolean alwaysFindsStaffKey(final PlayerEntity player) {
    return PlayerSkills.value(player, STAFF_KEY_ALWAYS) > 0.0;
  }

  public static boolean softensFirstBlownCover(final PlayerEntity player) {
    return PlayerSkills.active(player, NOTHING_TO_SEE).isPresent();
  }

  public static List<Double> cooldownCuts(final PlayerEntity player, final PowerUse use) {
    return SkillValues.cooldownCuts(player, use, BRANCH, COOLDOWN_CUT);
  }

  private static int ticksOr(final PlayerEntity player, final Identifier value, final int usual) {
    return (int) Math.round(valueOr(player, value, usual / TICKS_PER_SECOND) * TICKS_PER_SECOND);
  }
}
