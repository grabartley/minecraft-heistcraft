package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DetonatorLinkTest {

  private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000293");

  @Test
  @DisplayName("a detonator links up to five bombs within 64 blocks")
  void constants() {
    assertEquals(5, DetonatorLink.MOST_BOMBS);
    assertEquals(64.0, DetonatorLink.RANGE);
  }

  @Test
  @DisplayName("a fresh link has its own id and no bombs")
  void fresh() {
    final DetonatorLink one = DetonatorLink.fresh();
    final DetonatorLink two = DetonatorLink.fresh();

    assertEquals(0, one.linked());
    assertEquals(5, one.room());
    assertNotEquals(one.id(), two.id());
  }

  @ParameterizedTest
  @CsvSource({"-3, 0", "0, 0", "5, 5", "9, 5"})
  @DisplayName("the linked count stays between none and five")
  void linkedIsClamped(final int given, final int kept) {
    assertEquals(kept, new DetonatorLink(ID, given).linked());
  }

  @ParameterizedTest
  @CsvSource({"0, 8, 5", "3, 1, 1", "3, 4, 2", "5, 1, 0", "2, -1, 0"})
  @DisplayName("a detonator takes only as many bombs as it has room for")
  void takesOnlyWhatFits(final int linked, final int offered, final int taken) {
    assertEquals(taken, new DetonatorLink(ID, linked).taking(offered));
  }

  @Test
  @DisplayName("linking more bombs keeps the id and fills up to five")
  void withLinked() {
    assertEquals(new DetonatorLink(ID, 3), new DetonatorLink(ID, 1).withLinked(2));
    assertEquals(new DetonatorLink(ID, 5), new DetonatorLink(ID, 4).withLinked(6));
  }

  @Test
  @DisplayName("firing frees one slot for each bomb that went off")
  void fired() {
    assertEquals(new DetonatorLink(ID, 2), new DetonatorLink(ID, 5).fired(3));
    assertEquals(new DetonatorLink(ID, 0), new DetonatorLink(ID, 1).fired(4));
    assertEquals(new DetonatorLink(ID, 4), new DetonatorLink(ID, 4).fired(-2));
  }

  @Test
  @DisplayName("a link is saved and read back unchanged")
  void codecRoundTrips() {
    final DetonatorLink link = new DetonatorLink(ID, 4);

    assertEquals(
        link,
        DetonatorLink.CODEC
            .parse(
                JsonOps.INSTANCE,
                DetonatorLink.CODEC.encodeStart(JsonOps.INSTANCE, link).getOrThrow())
            .getOrThrow());
  }

  @Test
  @DisplayName("a saved link with more than five bombs is refused")
  void codecRefusesTooMany() {
    final var saved =
        DetonatorLink.CODEC
            .encodeStart(JsonOps.INSTANCE, new DetonatorLink(ID, 5))
            .getOrThrow()
            .getAsJsonObject();
    saved.addProperty("linked", 6);

    assertTrue(DetonatorLink.CODEC.parse(JsonOps.INSTANCE, saved).error().isPresent());
  }

  @Test
  @DisplayName("a link crosses the wire unchanged")
  void packetRoundTrips() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    final DetonatorLink link = new DetonatorLink(ID, 3);

    DetonatorLink.PACKET_CODEC.encode(buf, link);

    assertEquals(link, DetonatorLink.PACKET_CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }
}
