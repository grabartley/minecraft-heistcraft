package com.grahambartley.moredoors.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.test.TestContext;

public final class CommandRun {

  private final String command;
  private final int result;
  private final List<String> messages;
  private final CommandSyntaxException refusal;

  private CommandRun(
      final String command,
      final int result,
      final List<String> messages,
      final CommandSyntaxException refusal) {
    this.command = command;
    this.result = result;
    this.messages = messages;
    this.refusal = refusal;
  }

  public static CommandRun execute(
      final TestContext context, final int permissionLevel, final String command) {
    final RecordingCommandSource source = RecordingCommandSource.at(context, permissionLevel);

    try {
      final int result =
          context
              .getWorld()
              .getServer()
              .getCommandManager()
              .getDispatcher()
              .execute(command, source.source());
      return new CommandRun(command, result, source.messages(), null);
    } catch (final CommandSyntaxException refusal) {
      return new CommandRun(command, 0, source.messages(), refusal);
    }
  }

  public boolean succeeded() {
    return refusal == null && result > 0;
  }

  public boolean refusedBySyntax() {
    return refusal != null;
  }

  public List<String> messages() {
    return messages;
  }

  public boolean said(final String fragment) {
    return messages.stream().anyMatch(message -> message.contains(fragment));
  }

  @Override
  public String toString() {
    return "/"
        + command
        + " -> result "
        + result
        + (refusal == null ? "" : ", refused with " + refusal.getMessage())
        + ", said "
        + messages;
  }
}
