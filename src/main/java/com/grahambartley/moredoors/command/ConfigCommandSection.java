package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public interface ConfigCommandSection {

  LiteralArgumentBuilder<ServerCommandSource> node();

  List<Text> statusLines(MoreDoorsConfig config);
}
