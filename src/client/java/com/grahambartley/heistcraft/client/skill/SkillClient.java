package com.grahambartley.heistcraft.client.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.heistcraft.skill.SkillSwitch;
import com.grahambartley.shared.skills.client.api.SkillTab;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class SkillClient {

  public static final String TITLE = "heistcraft.skill.title";
  public static final String OFF = "heistcraft.skill.off";

  private static final Identifier ICON =
      Identifier.of(HeistCraft.MOD_ID, "textures/item/lockpick.png");

  private SkillClient() {}

  public static void register(final Supplier<SkillConfig> settings) {
    SkillSwitch.useClientSettings(settings);
    SkillTab.builder(HeistSkills.POOL, Text.literal("HeistCraft"), ICON)
        .title(Text.translatable(TITLE))
        .refuseWhen(SkillClient::refusal)
        .register();
  }

  private static Optional<Text> refusal(final PlayerEntity player) {
    return HeistSkills.POOL.isEnabled(player)
        ? Optional.empty()
        : Optional.of(Text.translatable(OFF));
  }
}
