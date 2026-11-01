package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.config.AutomaticDoorConfig;
import com.grahambartley.moredoors.config.BuiltInLockConfig;
import com.grahambartley.moredoors.config.CamouflageConfig;
import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.GateLeverConfig;
import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.KnockConfig;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LocksmithConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import com.grahambartley.moredoors.config.SwitchConfig;
import com.grahambartley.moredoors.lock.LockMetal;
import io.netty.buffer.Unpooled;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SyncServerConfigPayloadTest {

  private static Stream<MoreDoorsConfig> configs() {
    return Stream.of(
        MoreDoorsConfig.DEFAULT,
        MoreDoorsConfig.DEFAULT
            .withMultiBlock(
                new MultiBlockConfig(
                    MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                    2,
                    MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                    1,
                    false))
            .withSlidingDoors(new SlidingDoorConfig(false, 20, new AutomaticDoorConfig(false, 7)))
            .withLocks(
                new LockConfig(
                    false, false, 3, false, new PickingConfig(new PickDurations(1, 2, 3, 4), true)))
            .withKnocking(
                new KnockingConfig(
                    KnockConfig.DEFAULT.withEnabled(false),
                    DoorbellConfig.DEFAULT.withEnabled(false))),
        MoreDoorsConfig.DEFAULT
            .withMultiBlock(new MultiBlockConfig(3, 4, 2, 3, true))
            .withSlidingDoors(new SlidingDoorConfig(true, 7, new AutomaticDoorConfig(true, 2)))
            .withLocks(
                new LockConfig(
                    true,
                    false,
                    40,
                    true,
                    new PickingConfig(new PickDurations(80, 90, 100, 110), true)))
            .withKnocking(
                new KnockingConfig(
                    new KnockConfig(false, 3, 25), new DoorbellConfig(true, 60, 90, 0)))
            .withAdvancements(new AdvancementConfig(0, 1000))
            .withLoot(new LootConfig(false, 7, true, false))
            .withCamouflage(new CamouflageConfig(false, true, false))
            .withHatches(HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false))
            .withBuiltInLocks(
                new BuiltInLockConfig(
                    false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9))
            .withGateLevers(new GateLeverConfig(false, 24))
            .withSwitches(new SwitchConfig(false, 40, false, false))
            .withAlarms(new AlarmConfig(false, 12, 60, 400, 0, false))
            .withLocksmith(new LocksmithConfig(false, false, false, 4)));
  }

  private static MoreDoorsConfig roundTrip(final MoreDoorsConfig config) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    SyncServerConfigPayload.CODEC.encode(buf, new SyncServerConfigPayload(config));
    final MoreDoorsConfig decoded = SyncServerConfigPayload.CODEC.decode(buf).config();
    assertEquals(0, buf.readableBytes());
    return decoded;
  }

  @ParameterizedTest
  @MethodSource("configs")
  @DisplayName("a client reads back exactly the config the server wrote")
  void configSurvivesTheWire(final MoreDoorsConfig config) {
    assertEquals(config, roundTrip(config));
  }

  @Test
  @DisplayName("the whole payload is consumed, so a following packet is not misread")
  void payloadLeavesNothingOnTheBuffer() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    SyncServerConfigPayload.CODEC.encode(buf, new SyncServerConfigPayload(MoreDoorsConfig.DEFAULT));

    SyncServerConfigPayload.CODEC.decode(buf);

    assertEquals(0, buf.readableBytes());
  }

  @Test
  @DisplayName("the payload channel is namespaced to this mod")
  void payloadChannelIsNamespaced() {
    assertEquals("more-doors:sync_server_config", SyncServerConfigPayload.ID.id().toString());
  }
}
