package com.grahambartley.moredoors.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;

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
    this.messages = List.copyOf(messages);
    this.refusal = refusal;
  }

  public static CommandRun execute(
      final TestContext context, final int permissionLevel, final String command) {
    final MinecraftServer server = context.getWorld().getServer();
    final Recorder recorder = new Recorder();
    final ServerCommandSource source =
        server
            .getCommandSource()
            .withWorld(context.getWorld())
            .withOutput(recorder)
            .withLevel(permissionLevel);

    try {
      final int result = server.getCommandManager().getDispatcher().execute(command, source);
      return new CommandRun(command, result, recorder.messages, null);
    } catch (final CommandSyntaxException refusal) {
      return new CommandRun(command, 0, recorder.messages, refusal);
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

  private static final class Recorder implements CommandOutput {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(final Text message) {
      messages.add(message.getString());
    }

    @Override
    public boolean shouldReceiveFeedback() {
      return true;
    }

    @Override
    public boolean shouldTrackOutput() {
      return true;
    }

    @Override
    public boolean shouldBroadcastConsoleToOps() {
      return false;
    }
  }
}
