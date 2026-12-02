package com.grahambartley.heistcraft.door;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.ActionResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DoorInteractionPipelineTest {

  private static final DoorInteractionContext CONTEXT =
      new DoorInteractionContext(null, null, null, null, null);

  private static DoorInteractionHandler returning(final ActionResult result) {
    return context -> result;
  }

  @Test
  @DisplayName("a pipeline with no handlers passes so vanilla behaviour is left untouched")
  void emptyPipelinePasses() {
    assertEquals(ActionResult.PASS, DoorInteractionPipeline.of().resolve(CONTEXT));
  }

  @Test
  @DisplayName("every handler passing leaves the interaction unclaimed")
  void allHandlersPassing() {
    final DoorInteractionPipeline pipeline =
        DoorInteractionPipeline.of(returning(ActionResult.PASS), returning(ActionResult.PASS));

    assertEquals(ActionResult.PASS, pipeline.resolve(CONTEXT));
  }

  @ParameterizedTest
  @EnumSource(
      value = ActionResult.class,
      names = {"SUCCESS", "SUCCESS_NO_ITEM_USED", "CONSUME", "CONSUME_PARTIAL", "FAIL"})
  @DisplayName("the first handler returning anything other than PASS claims the interaction")
  void firstNonPassResultWins(final ActionResult claimed) {
    final DoorInteractionPipeline pipeline =
        DoorInteractionPipeline.of(
            returning(ActionResult.PASS), returning(claimed), returning(ActionResult.SUCCESS));

    assertEquals(claimed, pipeline.resolve(CONTEXT));
  }

  @Test
  @DisplayName("handlers run in registration order and stop at the one that claims the interaction")
  void handlersStopAtFirstClaim() {
    final List<String> invoked = new ArrayList<>();
    final DoorInteractionPipeline pipeline =
        DoorInteractionPipeline.of(
            context -> {
              invoked.add("first");
              return ActionResult.PASS;
            },
            context -> {
              invoked.add("second");
              return ActionResult.CONSUME;
            },
            context -> {
              invoked.add("third");
              return ActionResult.SUCCESS;
            });

    pipeline.resolve(CONTEXT);

    assertEquals(List.of("first", "second"), invoked);
  }

  @Test
  @DisplayName("the resolving context is handed to each handler unchanged")
  void contextIsPassedThrough() {
    final List<DoorInteractionContext> seen = new ArrayList<>();
    final DoorInteractionPipeline pipeline =
        DoorInteractionPipeline.of(
            context -> {
              seen.add(context);
              return ActionResult.PASS;
            },
            context -> {
              seen.add(context);
              return ActionResult.SUCCESS;
            });

    pipeline.resolve(CONTEXT);

    assertEquals(2, seen.size());
    assertSame(CONTEXT, seen.get(0));
    assertSame(CONTEXT, seen.get(1));
  }

  @Test
  @DisplayName("the standard pipeline opens doors, so a door with no extra features still works")
  void standardPipelineOpensDoors() {
    assertTrue(
        DoorInteractionPipeline.STANDARD.handlers().stream()
            .anyMatch(OpenDoorHandler.class::isInstance));
  }

  @Test
  @DisplayName("handlers cannot be added after construction")
  void handlersAreImmutable() {
    final DoorInteractionPipeline pipeline =
        DoorInteractionPipeline.of(returning(ActionResult.PASS));

    org.junit.jupiter.api.Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> pipeline.handlers().add(returning(ActionResult.SUCCESS)));
  }
}
