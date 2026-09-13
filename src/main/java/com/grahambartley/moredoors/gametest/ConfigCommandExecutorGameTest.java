package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.command.ConfigChange;
import com.grahambartley.moredoors.command.ConfigCommandExecutor;
import com.grahambartley.moredoors.command.OperatorGate;
import com.grahambartley.moredoors.config.ConfigPaths;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigService;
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
  private static final String TEMPLATE = "more-doors:door_pad";
  private static final int TICK_LIMIT = 20;

  private static final String OPTION = "maxDoorHeight";
  private static final String VALUE = "3";

  private static final MoreDoorsConfig CHANGED =
      MoreDoorsConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(2, 3, 1, 5, true));

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServerWithNoConfigLoadedSaysSoRatherThanChangingAnything(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);

    final int result =
        new ConfigCommandExecutor(Optional::empty)
            .change(source.source(), OPTION, VALUE, config -> ConfigChange.accepted(CHANGED));

    context.assertTrue(result == 0, "A change with nowhere to go should be refused");
    context.assertTrue(
        source.said(english(ConfigCommandExecutor.UNAVAILABLE_KEY)),
        "The refusal should say the configuration is not loaded, got " + source.messages());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServerWithNoConfigLoadedRefusesToReportValuesItDoesNotHave(TestContext context) {
    final RecordingCommandSource source = operatorSource(context);
    final AtomicReference<MoreDoorsConfig> read = new AtomicReference<>();

    final int result = new ConfigCommandExecutor(Optional::empty).read(source.source(), read::set);

    context.assertTrue(result == 0, "There is nothing to report, so reporting should be refused");
    context.assertTrue(read.get() == null, "Nothing should have been handed to the reader");
    context.assertTrue(
        source.said(english(ConfigCommandExecutor.UNAVAILABLE_KEY)),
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
        source.said(english(ConfigCommandExecutor.NOT_SAVED_KEY)),
        "The refusal should say the write failed, got " + source.messages());
    context.assertTrue(
        service.get().equals(MoreDoorsConfig.DEFAULT),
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
        service.get().equals(MoreDoorsConfig.DEFAULT), "A rejected proposal must change nothing");
    context.complete();
  }

  private static RecordingCommandSource operatorSource(final TestContext context) {
    return RecordingCommandSource.at(context, OperatorGate.OP_PERMISSION_LEVEL);
  }

  private static ServerConfigService serviceThatCannotWrite() {
    return new ServerConfigService(new ConfigPaths(temporaryFile()), config -> {});
  }

  private static ServerConfigService serviceThatCanWrite() {
    return new ServerConfigService(new ConfigPaths(temporaryDirectory()), config -> {});
  }

  private static Path temporaryFile() {
    try {
      return Files.createTempFile("more-doors-unwritable", ".json");
    } catch (final IOException ex) {
      throw new IllegalStateException("Could not create a file to write under", ex);
    }
  }

  private static Path temporaryDirectory() {
    try {
      return Files.createTempDirectory("more-doors-writable");
    } catch (final IOException ex) {
      throw new IllegalStateException("Could not create a directory to write into", ex);
    }
  }

  private static String english(final String translationKey) {
    return Text.translatable(translationKey).getString();
  }
}
