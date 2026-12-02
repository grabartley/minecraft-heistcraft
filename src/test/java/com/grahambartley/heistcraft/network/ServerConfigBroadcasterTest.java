package com.grahambartley.heistcraft.network;

import static com.grahambartley.heistcraft.config.ConfigFixtures.SLIDING_OFF;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ServerConfigBroadcasterTest {

  private final List<Map.Entry<ServerPlayerEntity, HeistCraftConfig>> sent = new ArrayList<>();

  private final BiConsumer<ServerPlayerEntity, HeistCraftConfig> recorder =
      (player, config) -> sent.add(Map.entry(player, config));

  private final ServerConfigBroadcaster broadcaster = new ServerConfigBroadcaster(recorder);

  private ServerPlayerEntity player() {
    return mock(ServerPlayerEntity.class);
  }

  @Test
  @DisplayName("a joining player is sent the config as it stands")
  void joiningPlayerIsSentTheCurrentConfig() {
    final ServerPlayerEntity player = player();

    broadcaster.sendTo(player, SLIDING_OFF);

    assertEquals(List.of(Map.entry(player, SLIDING_OFF)), sent);
  }

  @Test
  @DisplayName("a change reaches every player on the server, not just the one who made it")
  void changeReachesEveryPlayer() {
    final ServerPlayerEntity first = player();
    final ServerPlayerEntity second = player();
    final ServerPlayerEntity third = player();

    broadcaster.broadcast(List.of(first, second, third), SLIDING_OFF);

    assertEquals(
        List.of(
            Map.entry(first, SLIDING_OFF),
            Map.entry(second, SLIDING_OFF),
            Map.entry(third, SLIDING_OFF)),
        sent);
  }

  @Test
  @DisplayName("each player is told exactly once per change")
  void eachPlayerIsToldOncePerChange() {
    final ServerPlayerEntity player = player();

    broadcaster.broadcast(List.of(player), HeistCraftConfig.DEFAULT);
    broadcaster.broadcast(List.of(player), SLIDING_OFF);

    assertEquals(
        List.of(Map.entry(player, HeistCraftConfig.DEFAULT), Map.entry(player, SLIDING_OFF)), sent);
  }

  @Test
  @DisplayName("a change on an empty server sends nothing")
  void emptyServerSendsNothing() {
    broadcaster.broadcast(List.of(), SLIDING_OFF);

    assertEquals(List.of(), sent);
  }
}
