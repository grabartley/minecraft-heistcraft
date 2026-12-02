package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.option.ConfigChange;
import com.mojang.brigadier.Command;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConfigCommandExecutor {

  public static final String UNAVAILABLE_KEY = "heistcraft.command.unavailable";
  public static final String NOT_SAVED_KEY = "heistcraft.command.not_saved";
  public static final String SET_KEY = "heistcraft.command.set";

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
      final Function<HeistCraftConfig, ConfigChange<HeistCraftConfig>> proposal) {
    return change(source, Text.translatable(SET_KEY, option, value), proposal);
  }

  public int change(
      final ServerCommandSource source,
      final Text announcement,
      final Function<HeistCraftConfig, ConfigChange<HeistCraftConfig>> proposal) {
    final Optional<ServerConfigService> found = services.get();
    if (found.isEmpty()) {
      source.sendError(Text.translatable(UNAVAILABLE_KEY));
      return REFUSED;
    }

    final ServerConfigService service = found.get();
    return switch (proposal.apply(service.get())) {
      case ConfigChange.Rejected<HeistCraftConfig> rejected -> {
        source.sendError(rejected.reason());
        yield REFUSED;
      }
      case ConfigChange.Accepted<HeistCraftConfig> accepted ->
          apply(source, service, announcement, accepted);
    };
  }

  public int read(final ServerCommandSource source, final Consumer<HeistCraftConfig> reader) {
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
      final ConfigChange.Accepted<HeistCraftConfig> accepted) {
    if (!service.update(accepted.value())) {
      source.sendError(Text.translatable(NOT_SAVED_KEY));
      return REFUSED;
    }

    source.sendFeedback(() -> announcement, true);
    return Command.SINGLE_SUCCESS;
  }
}
