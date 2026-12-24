package com.grahambartley.heistcraft.client.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.heistcraft.skill.SkillSwitch;
import com.grahambartley.shared.controls.client.Conditions;
import com.grahambartley.shared.controls.client.Controls;
import com.grahambartley.shared.guns.client.api.GunConditions;
import com.grahambartley.shared.skills.api.PowerBar;
import com.grahambartley.shared.skills.client.api.PowerBarLook;
import com.grahambartley.shared.skills.client.api.SkillKeys;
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
        .theme(SkillBlueprint.theme())
        .refuseWhen(SkillClient::refusal)
        .register();
    PowerBarLook.register(HeistSkills.POOL, SkillBlueprint.powerBar());
    for (int slot = 0; slot < PowerBar.SLOTS; slot++) {
      Controls.alsoWhen(
          SkillKeys.power(slot), Conditions.inWorld(), GunConditions.nothingToReload());
    }
  }

  private static Optional<Text> refusal(final PlayerEntity player) {
    return HeistSkills.POOL.isEnabled(player)
        ? Optional.empty()
        : Optional.of(Text.translatable(OFF));
  }
}
