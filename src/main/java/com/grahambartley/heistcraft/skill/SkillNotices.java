package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.shared.skills.api.SkillEvents;
import com.grahambartley.shared.skills.api.SkillKeyNames;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class SkillNotices {

  public static final String EXPERIENCE_TEXT = "heistcraft.skill.experience";
  public static final String POINT_TEXT = "heistcraft.skill.point";

  private static final AttachmentType<PendingNotices> PENDING =
      AttachmentRegistry.create(
          Identifier.of(HeistCraft.MOD_ID, "skill_notices"),
          builder -> builder.persistent(PendingNotices.CODEC).copyOnDeath());

  private SkillNotices() {}

  static void register() {
    SkillEvents.POINTS_EARNED.register(
        (player, pool, points) -> {
          if (pool == HeistSkills.POOL) {
            change(player, PendingNotices::withPoint);
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(
        server -> server.getPlayerManager().getPlayerList().forEach(SkillNotices::tick));
  }

  static void paidOnDeath(final ServerPlayerEntity player, final int experience) {
    change(
        player, pending -> pending.withExperience(experience).held(PendingNotices.RESPAWN_TICKS));
  }

  static void holdForGetaway(final ServerPlayerEntity player) {
    change(player, pending -> pending.held(PendingNotices.READING_TICKS));
  }

  private static void tick(final ServerPlayerEntity player) {
    if (!player.isAlive() || !player.hasAttached(PENDING)) {
      return;
    }
    final PendingNotices pending = player.getAttachedOrElse(PENDING, PendingNotices.NONE);
    if (!pending.ready()) {
      change(player, PendingNotices::waited);
    } else if (pending.experience() > 0) {
      player.sendMessage(Text.translatable(EXPERIENCE_TEXT, pending.experience()), true);
      change(player, PendingNotices::experienceShown);
    } else {
      player.sendMessage(Text.translatable(POINT_TEXT, Text.keybind(SkillKeyNames.SCREEN)), true);
      player.playSoundToPlayer(ModSounds.skillPoint(), SoundCategory.PLAYERS, 1.0F, 1.0F);
      player.removeAttached(PENDING);
    }
  }

  private static void change(
      final ServerPlayerEntity player, final UnaryOperator<PendingNotices> edit) {
    final PendingNotices after = edit.apply(player.getAttachedOrElse(PENDING, PendingNotices.NONE));
    if (after.isEmpty()) {
      player.removeAttached(PENDING);
    } else {
      player.setAttached(PENDING, after);
    }
  }
}
