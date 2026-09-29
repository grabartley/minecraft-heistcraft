package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.config.option.ConfigChange;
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
      final Function<MoreDoorsConfig, ConfigChange<MoreDoorsConfig>> proposal) {
    return change(source, Text.translatable(SET_KEY, option, value), proposal);
  }

  public int change(
      final ServerCommandSource source,
      final Text announcement,
      final Function<MoreDoorsConfig, ConfigChange<MoreDoorsConfig>> proposal) {
    final Optional<ServerConfigService> found = services.get();
    if (found.isEmpty()) {
      source.sendError(Text.translatable(UNAVAILABLE_KEY));
      return REFUSED;
    }

    final ServerConfigService service = found.get();
    return switch (proposal.apply(service.get())) {
      case ConfigChange.Rejected<MoreDoorsConfig> rejected -> {
        source.sendError(rejected.reason());
        yield REFUSED;
      }
      case ConfigChange.Accepted<MoreDoorsConfig> accepted ->
          apply(source, service, announcement, accepted);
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
      final Text announcement,
      final ConfigChange.Accepted<MoreDoorsConfig> accepted) {
    if (!service.update(accepted.value())) {
      source.sendError(Text.translatable(NOT_SAVED_KEY));
      return REFUSED;
    }

    source.sendFeedback(() -> announcement, true);
    return Command.SINGLE_SUCCESS;
  }
}
