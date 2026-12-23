package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanCommitPayloadTest {

  @Test
  @DisplayName("the leader's choices cross the wire whole")
  void wire() {
    final PlanCommitPayload payload =
        new PlanCommitPayload(
            new BlockPos(-3, 70, 12),
            new PlanChoices(
                Approach.LOUD,
                VaultWay.COAL_CELLAR,
                VaultWay.ROOF_HATCH,
                Map.of(new UUID(0, 1), Role.MUSCLE, new UUID(0, 2), Role.ENGINEER),
                List.of(Identifier.of("heistcraft", "drill"), Identifier.of("spyglass"))));
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);

    PlanCommitPayload.CODEC.encode(buf, payload);

    assertEquals(payload, PlanCommitPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
