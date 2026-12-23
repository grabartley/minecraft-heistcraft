package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PlanAnswerPayloadTest {

  private static Stream<Optional<PlanRefusal>> answers() {
    return Stream.concat(
        Stream.of(Optional.empty()), Arrays.stream(PlanRefusal.values()).map(Optional::of));
  }

  @ParameterizedTest
  @MethodSource("answers")
  @DisplayName("the answer to a commit crosses the wire whole")
  void wire(final Optional<PlanRefusal> refusal) {
    final PlanAnswerPayload payload = new PlanAnswerPayload(refusal);
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);

    PlanAnswerPayload.CODEC.encode(buf, payload);

    assertEquals(payload, PlanAnswerPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
