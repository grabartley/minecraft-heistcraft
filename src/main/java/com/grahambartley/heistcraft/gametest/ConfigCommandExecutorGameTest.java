package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.command.ConfigCommandExecutor;
import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.config.ConfigPaths;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.option.ConfigChange;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;

public final class ConfigCommandExecutorGameTest implements FabricGameTest {

  private static final String BATCH = "config-command-executor";
  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final int TICK_LIMIT = 20;

  private static final String OPTION = "maxDoorHeight";
  private static final String VALUE = "3";

  private static final HeistCraftConfig CHANGED =
      HeistCraftConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(2, 3, 1, 5, true));

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServerWithNoConfigLoadedSaysSoRatherThanChangingAnything(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);

    final int result =
        new ConfigCommandExecutor(Optional::empty)
            .change(source.source(), OPTION, VALUE, config -> ConfigChange.accepted(CHANGED));

    context.assertTrue(result == 0, "A change with nowhere to go should be refused");
    context.assertTrue(
        source.said(DoorTestSupport.english(ConfigCommandExecutor.UNAVAILABLE_KEY)),
        "The refusal should say the configuration is not loaded, got " + source.messages());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServerWithNoConfigLoadedRefusesToReportValuesItDoesNotHave(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);
    final AtomicReference<HeistCraftConfig> read = new AtomicReference<>();

    final int result = new ConfigCommandExecutor(Optional::empty).read(source.source(), read::set);

    context.assertTrue(result == 0, "There is nothing to report, so reporting should be refused");
    context.assertTrue(read.get() == null, "Nothing should have been handed to the reader");
    context.assertTrue(
        source.said(DoorTestSupport.english(ConfigCommandExecutor.UNAVAILABLE_KEY)),
        "Status should admit it does not know rather than printing defaults, got "
            + source.messages());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aChangeThatCannotBeWrittenIsRefusedAndNeverAdopted(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);
    final ServerConfigService service = serviceThatCannotWrite();

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source.source(), OPTION, VALUE, config -> ConfigChange.accepted(CHANGED));

    context.assertTrue(result == 0, "A change that could not be written should be refused");
    context.assertTrue(
        source.said(DoorTestSupport.english(ConfigCommandExecutor.NOT_SAVED_KEY)),
        "The refusal should say the write failed, got " + source.messages());
    context.assertTrue(
        service.get().equals(HeistCraftConfig.DEFAULT),
        "A change that could not be written must not be adopted in memory, got " + service.get());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWrittenChangeConfirmsTheOptionAndTheValueItWasGiven(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);
    final ServerConfigService service = serviceThatCanWrite();

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source.source(), OPTION, VALUE, config -> ConfigChange.accepted(CHANGED));

    context.assertTrue(result > 0, "A written change should succeed");
    context.assertTrue(service.get().equals(CHANGED), "The change should have been adopted");
    context.assertTrue(
        source.said(OPTION) && source.said(VALUE),
        "The confirmation should name the option and the value, got " + source.messages());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRejectedProposalSendsItsOwnReasonAndTouchesNothing(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);
    final ServerConfigService service = serviceThatCanWrite();
    final Text reason = Text.literal("because the bounds would cross");

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source.source(), OPTION, VALUE, config -> ConfigChange.rejected(reason));

    context.assertTrue(result == 0, "A rejected proposal should be refused");
    context.assertTrue(
        source.messages().equals(List.of(reason.getString())),
        "The rejection should carry its own reason and nothing else, got " + source.messages());
    context.assertTrue(
        service.get().equals(HeistCraftConfig.DEFAULT), "A rejected proposal must change nothing");
    context.complete();
  }

  private static RecordingCommandSource operatorSource(final TestContext context) {
    return RecordingCommandSource.at(context, OperatorGate.OP_PERMISSION_LEVEL);
  }

  private static ServerConfigService serviceThatCannotWrite() {
    final Path worldDirectory = scratchDirectory("heistcraft-unwritable");
    final Path blocked = new ConfigPaths(worldDirectory).getModDirectory();
    try {
      Files.createFile(blocked);
    } catch (final IOException ex) {
      throw new IllegalStateException("Could not block " + blocked + " with a file", ex);
    }
    blocked.toFile().deleteOnExit();
    return new ServerConfigService(new ConfigPaths(worldDirectory), config -> {});
  }

  private static ServerConfigService serviceThatCanWrite() {
    return new ServerConfigService(
        new ConfigPaths(scratchDirectory("heistcraft-writable")), config -> {});
  }

  private static Path scratchDirectory(final String prefix) {
    try {
      final Path directory = Files.createTempDirectory(prefix);
      directory.toFile().deleteOnExit();
      return directory;
    } catch (final IOException ex) {
      throw new IllegalStateException("Could not create a scratch directory", ex);
    }
  }
}
