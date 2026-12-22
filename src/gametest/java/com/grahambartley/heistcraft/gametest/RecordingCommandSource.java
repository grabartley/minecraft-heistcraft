package com.grahambartley.heistcraft.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;

public final class RecordingCommandSource implements CommandOutput {

  private final List<String> messages = new ArrayList<>();
  private final ServerCommandSource source;

  private RecordingCommandSource(final TestContext context, final int permissionLevel) {
    this.source =
        context
            .getWorld()
            .getServer()
            .getCommandSource()
            .withWorld(context.getWorld())
            .withOutput(this)
            .withLevel(permissionLevel);
  }

  public static RecordingCommandSource at(final TestContext context, final int permissionLevel) {
    return new RecordingCommandSource(context, permissionLevel);
  }

  public ServerCommandSource source() {
    return source;
  }

  public List<String> messages() {
    return List.copyOf(messages);
  }

  public boolean said(final String fragment) {
    return messages.stream().anyMatch(message -> message.contains(fragment));
  }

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
