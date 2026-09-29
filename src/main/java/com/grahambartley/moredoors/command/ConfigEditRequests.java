package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.ConfigOption;
import com.grahambartley.moredoors.config.option.OptionIds;
import com.grahambartley.moredoors.config.option.ServerConfigOptions;
import com.grahambartley.moredoors.config.option.Settlement;
import com.grahambartley.moredoors.network.ConfigEditPayload;
import com.mojang.brigadier.Command;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConfigEditRequests {

  public static final String NOT_OPERATOR_KEY = "more-doors.config.edit.not_operator";
  public static final String UNKNOWN_OPTION_KEY = "more-doors.config.edit.unknown_option";
  public static final String EDITED_KEY = "more-doors.config.edit.saved";

  private static final int REFUSED = 0;

  private final ConfigCommandExecutor executor;

  public ConfigEditRequests(final ConfigCommandExecutor executor) {
    this.executor = executor;
  }

  public static void register() {
    final ConfigEditRequests requests = new ConfigEditRequests(ConfigCommandExecutor.installed());
    ServerPlayNetworking.registerGlobalReceiver(
        ConfigEditPayload.ID,
        (payload, context) ->
            context
                .server()
                .execute(
                    () -> requests.apply(context.player().getCommandSource(), payload.changes())));
  }

  public int apply(final ServerCommandSource source, final Map<String, String> changes) {
    if (!OperatorGate.allows(source)) {
      source.sendError(Text.translatable(NOT_OPERATOR_KEY));
      return REFUSED;
    }

    final Map<ConfigOption<MoreDoorsConfig>, String> inputs = new LinkedHashMap<>();
    for (final ConfigOption<MoreDoorsConfig> option : ServerConfigOptions.all()) {
      Optional.ofNullable(changes.get(option.id())).ifPresent(value -> inputs.put(option, value));
    }
    final Optional<String> unknown =
        changes.keySet().stream().filter(id -> ServerConfigOptions.named(id).isEmpty()).findFirst();
    if (unknown.isPresent()) {
      source.sendError(Text.translatable(UNKNOWN_OPTION_KEY, unknown.get()));
      return REFUSED;
    }
    if (inputs.isEmpty()) {
      return Command.SINGLE_SUCCESS;
    }

    return executor.change(
        source,
        Text.translatable(EDITED_KEY, summarise(inputs)),
        config -> Settlement.of(config, inputs).asChange());
  }

  private static String commandName(final ConfigOption<MoreDoorsConfig> option) {
    final String id = option.id();
    final String section = id.substring(0, id.indexOf(OptionIds.SEPARATOR));
    return String.join(" ", OptionIds.segmentsAfter(section, id));
  }

  private static String summarise(final Map<ConfigOption<MoreDoorsConfig>, String> inputs) {
    return inputs.entrySet().stream()
        .map(input -> commandName(input.getKey()) + " " + input.getValue())
        .collect(Collectors.joining(", "));
  }
}
