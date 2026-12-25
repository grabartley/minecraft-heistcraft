package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.shared.skills.api.SkillCommands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public final class HeistCraftCommands {

  private HeistCraftCommands() {}

  public static void register() {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> dispatcher.register(tree()));
  }

  private static LiteralArgumentBuilder<ServerCommandSource> tree() {
    return CommandManager.literal(HeistCraft.MOD_ID)
        .then(CrewCommands.node())
        .then(SkillCommands.add(CommandManager.literal(SkillConfig.SECTION_ID), HeistSkills.POOL));
  }
}
