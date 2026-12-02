package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import com.grahambartley.heistcraft.config.option.Settlement;
import com.grahambartley.heistcraft.network.ConfigEditPayload;
import com.mojang.brigadier.Command;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConfigEditRequests {

  public static final String NOT_OPERATOR_KEY = "heistcraft.config.edit.not_operator";
  public static final String UNKNOWN_OPTION_KEY = "heistcraft.config.edit.unknown_option";
  public static final String EDITED_KEY = "heistcraft.config.edit.saved";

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

    final Map<ConfigOption<HeistCraftConfig>, String> inputs = new LinkedHashMap<>();
    for (final ConfigOption<HeistCraftConfig> option : ServerConfigOptions.all()) {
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

  private static String summarise(final Map<ConfigOption<HeistCraftConfig>, String> inputs) {
    return inputs.entrySet().stream()
        .map(
            input ->
                OptionCommandNodes.commandName(
                        ServerConfigOptions.sectionOf(input.getKey()), input.getKey())
                    + " "
                    + input.getValue())
        .collect(Collectors.joining(", "));
  }
}
