package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PlanSheetPayloadTest {

  private static final UUID ADA = new UUID(0, 1);

  private static Stream<Optional<PlanChoices>> plans() {
    return Stream.of(
        Optional.empty(),
        Optional.of(
            new PlanChoices(
                Approach.CON,
                VaultWay.SEA_DOOR,
                VaultWay.MAIN,
                Map.of(ADA, Role.WHEELMAN),
                List.of(Identifier.of("heistcraft", "drill")))));
  }

  @ParameterizedTest
  @MethodSource("plans")
  @DisplayName("the plan sheet crosses the wire whole")
  void wire(final Optional<PlanChoices> committed) {
    final PlanSheetPayload payload =
        new PlanSheetPayload(
            new PlanSheet(
                new BlockPos(3, 64, -7),
                VaultTypes.CUSTOMS_HOUSE,
                true,
                false,
                true,
                15,
                List.of(VaultWay.MAIN, VaultWay.SEA_DOOR),
                List.of(new PlanSheet.Member(ADA, "Ada")),
                committed));
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);

    PlanSheetPayload.CODEC.encode(buf, payload);

    assertEquals(payload, PlanSheetPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
