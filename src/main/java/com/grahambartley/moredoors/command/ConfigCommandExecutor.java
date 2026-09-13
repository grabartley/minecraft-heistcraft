package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.mojang.brigadier.Command;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConfigCommandExecutor {

  static final String UNAVAILABLE_KEY = "more-doors.command.unavailable";
  static final String NOT_SAVED_KEY = "more-doors.command.not_saved";
  static final String SET_KEY = "more-doors.command.set";

  private static final int REFUSED = 0;

  private ConfigCommandExecutor() {}

  public static int change(
      final ServerCommandSource source,
      final String option,
      final String value,
      final Function<MoreDoorsConfig, ConfigChange> proposal) {
    final Optional<ServerConfigService> service = ServerConfigHolder.service();
    if (service.isEmpty()) {
      source.sendError(Text.translatable(UNAVAILABLE_KEY));
      return REFUSED;
    }

    final ConfigChange change = proposal.apply(service.get().get());
    if (change instanceof ConfigChange.Rejected rejected) {
      source.sendError(rejected.reason());
      return REFUSED;
    }

    final MoreDoorsConfig accepted = ((ConfigChange.Accepted) change).config();
    if (!service.get().update(accepted)) {
      source.sendError(Text.translatable(NOT_SAVED_KEY));
      return REFUSED;
    }

    source.sendFeedback(() -> Text.translatable(SET_KEY, option, value), true);
    return Command.SINGLE_SUCCESS;
  }
}
