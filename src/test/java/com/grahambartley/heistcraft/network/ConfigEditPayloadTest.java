package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ConfigEditPayloadTest {

  private static Stream<Map<String, String>> edits() {
    final Map<String, String> everything = new HashMap<>();
    for (final ConfigOption<HeistCraftConfig> option : ServerConfigOptions.all()) {
      everything.put(option.id(), "1");
    }
    return Stream.of(
        Map.of(),
        Map.of("locks.keyringCapacity", "20"),
        Map.of("size.minDoorHeight", "6", "locks.locksEnabled", "false"),
        everything);
  }

  private static ConfigEditPayload roundTrip(final ConfigEditPayload payload) {
    final PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
    ConfigEditPayload.CODEC.encode(buffer, payload);
    final ConfigEditPayload decoded = ConfigEditPayload.CODEC.decode(buffer);
    assertEquals(0, buffer.readableBytes());
    return decoded;
  }

  @ParameterizedTest
  @MethodSource("edits")
  @DisplayName("an edit survives the trip to the server unchanged")
  void survivesTheWire(final Map<String, String> changes) {
    assertEquals(changes, roundTrip(new ConfigEditPayload(changes)).changes());
  }

  @Test
  @DisplayName("a missing set of changes is an empty edit rather than a crash")
  void nullIsEmpty() {
    assertEquals(Map.of(), new ConfigEditPayload(null).changes());
  }

  @Test
  @DisplayName("the payload holds its own copy, so the sender cannot change it afterwards")
  void holdsItsOwnCopy() {
    final Map<String, String> changes = new HashMap<>(Map.of("locks.keyringCapacity", "20"));
    final ConfigEditPayload payload = new ConfigEditPayload(changes);

    changes.put("locks.locksEnabled", "false");

    assertEquals(Map.of("locks.keyringCapacity", "20"), payload.changes());
  }

  @Test
  @DisplayName("more changes than there are options is refused on the wire")
  void refusesMoreChangesThanOptions() {
    final Map<String, String> tooMany = new HashMap<>();
    for (int index = 0; index <= ServerConfigOptions.all().size(); index++) {
      tooMany.put("option" + index, "1");
    }

    assertThrows(RuntimeException.class, () -> roundTrip(new ConfigEditPayload(tooMany)));
  }

  @Test
  @DisplayName("the payload names the channel it travels on")
  void namesItsChannel() {
    assertEquals(ConfigEditPayload.ID, new ConfigEditPayload(Map.of()).getId());
  }
}
