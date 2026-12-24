package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.option.AdvancementOptions;
import com.grahambartley.heistcraft.config.option.AlarmOptions;
import com.grahambartley.heistcraft.config.option.BuiltInLockOptions;
import com.grahambartley.heistcraft.config.option.CamouflageOptions;
import com.grahambartley.heistcraft.config.option.FenceOptions;
import com.grahambartley.heistcraft.config.option.GateLeverOptions;
import com.grahambartley.heistcraft.config.option.GoreOptions;
import com.grahambartley.heistcraft.config.option.GunOptions;
import com.grahambartley.heistcraft.config.option.HatchOptions;
import com.grahambartley.heistcraft.config.option.HeistOptions;
import com.grahambartley.heistcraft.config.option.JobOptions;
import com.grahambartley.heistcraft.config.option.LocksmithOptions;
import com.grahambartley.heistcraft.config.option.LootOptions;
import com.grahambartley.heistcraft.config.option.SkillOptions;
import com.grahambartley.heistcraft.config.option.SwitchOptions;
import com.grahambartley.heistcraft.config.option.VaultOptions;
import com.grahambartley.heistcraft.config.option.WantedOptions;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.shared.skills.api.SkillCommands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public final class HeistCraftCommands {

  public static final String ROOT = "heistcraft";

  private HeistCraftCommands() {}

  public static void register() {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> dispatcher.register(tree()));
  }

  private static LiteralArgumentBuilder<ServerCommandSource> tree() {
    final ConfigCommandExecutor executor = ConfigCommandExecutor.installed();
    final List<ConfigCommandSection> sections =
        List.of(
            new SizeCommands(executor),
            new SlidingCommands(executor),
            new LockCommands(executor),
            new KnockingCommands(executor),
            new OptionSectionCommands(executor, AdvancementOptions.section()),
            new OptionSectionCommands(executor, LootOptions.section()),
            new OptionSectionCommands(executor, CamouflageOptions.section()),
            new OptionSectionCommands(executor, HatchOptions.section()),
            new OptionSectionCommands(executor, BuiltInLockOptions.section()),
            new OptionSectionCommands(executor, GateLeverOptions.section()),
            new OptionSectionCommands(executor, SwitchOptions.section()),
            new OptionSectionCommands(executor, AlarmOptions.section()),
            new OptionSectionCommands(executor, LocksmithOptions.section()),
            new OptionSectionCommands(executor, VaultOptions.section()),
            new OptionSectionCommands(executor, FenceOptions.section()),
            new OptionSectionCommands(executor, HeistOptions.section()),
            new OptionSectionCommands(executor, GunOptions.section()),
            new OptionSectionCommands(executor, WantedOptions.section()),
            new OptionSectionCommands(executor, GoreOptions.section()),
            new OptionSectionCommands(executor, JobOptions.section()),
            new OptionSectionCommands(executor, SkillOptions.section()));
    final LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal(ROOT);

    root.then(new StatusCommand(executor, sections).node());
    root.then(CrewCommands.node());
    for (final ConfigCommandSection section : sections) {
      root.then(section.node());
    }
    root.then(SkillCommands.add(CommandManager.literal(SkillOptions.SECTION), HeistSkills.POOL));
    return root;
  }
}
