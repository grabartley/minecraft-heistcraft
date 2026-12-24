package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.vault.result.BonusKind;
import com.grahambartley.heistcraft.vault.result.HeistBonus;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistResultPayloadTest {

  @Test
  @DisplayName("a heist result crosses the wire whole")
  void wire() {
    final HeistResultPayload payload =
        new HeistResultPayload(
            new HeistResult(
                Approach.CON,
                true,
                false,
                List.of(Identifier.of("heistcraft", "vault_crown")),
                5400L,
                120,
                List.of(HeistBonus.on(120, BonusKind.PLAN, 15))));
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);

    HeistResultPayload.CODEC.encode(buf, payload);

    assertEquals(payload, HeistResultPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
