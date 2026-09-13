package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.mojang.brigadier.Command;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConfigCommandExecutor {

  public static final String UNAVAILABLE_KEY = "more-doors.command.unavailable";
  public static final String NOT_SAVED_KEY = "more-doors.command.not_saved";
  public static final String SET_KEY = "more-doors.command.set";

  private static final int REFUSED = 0;

  private final Supplier<Optional<ServerConfigService>> services;

  public ConfigCommandExecutor(final Supplier<Optional<ServerConfigService>> services) {
    this.services = services;
  }

  public static ConfigCommandExecutor installed() {
    return new ConfigCommandExecutor(ServerConfigHolder::service);
  }

  public int change(
      final ServerCommandSource source,
      final String option,
      final String value,
      final Function<MoreDoorsConfig, ConfigChange> proposal) {
    final Optional<ServerConfigService> found = services.get();
    if (found.isEmpty()) {
      source.sendError(Text.translatable(UNAVAILABLE_KEY));
      return REFUSED;
    }

    final ServerConfigService service = found.get();
    return switch (proposal.apply(service.get())) {
      case ConfigChange.Rejected rejected -> {
        source.sendError(rejected.reason());
        yield REFUSED;
      }
      case ConfigChange.Accepted accepted -> apply(source, service, option, value, accepted);
    };
  }

  public int read(final ServerCommandSource source, final Consumer<MoreDoorsConfig> reader) {
    final Optional<ServerConfigService> found = services.get();
    if (found.isEmpty()) {
      source.sendError(Text.translatable(UNAVAILABLE_KEY));
      return REFUSED;
    }

    reader.accept(found.get().get());
    return Command.SINGLE_SUCCESS;
  }

  private static int apply(
      final ServerCommandSource source,
      final ServerConfigService service,
      final String option,
      final String value,
      final ConfigChange.Accepted accepted) {
    if (!service.update(accepted.config())) {
      source.sendError(Text.translatable(NOT_SAVED_KEY));
      return REFUSED;
    }

    source.sendFeedback(() -> Text.translatable(SET_KEY, option, value), true);
    return Command.SINGLE_SUCCESS;
  }
}
