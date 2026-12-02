package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public interface ConfigCommandSection {

  LiteralArgumentBuilder<ServerCommandSource> node();

  List<Text> statusLines(HeistCraftConfig config);
}
