package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CrewMateTest {

  @ParameterizedTest
  @EnumSource(CrewState.class)
  @DisplayName("a crewmate crosses the wire unchanged")
  void wire(final CrewState state) {
    final CrewMate mate = new CrewMate(new UUID(4, 5), "Ada", state);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());

    CrewMate.PACKET_CODEC.encode(buf, mate);

    assertEquals(mate, CrewMate.PACKET_CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
