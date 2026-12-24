package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.config.AutomaticDoorConfig;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.CamouflageConfig;
import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.GateLeverConfig;
import com.grahambartley.heistcraft.config.GoreConfig;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.JobConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.config.SwitchConfig;
import com.grahambartley.heistcraft.config.WantedConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SyncServerConfigPayloadTest {

  private static Stream<HeistCraftConfig> configs() {
    return Stream.of(
        HeistCraftConfig.DEFAULT,
        HeistCraftConfig.DEFAULT
            .withMultiBlock(
                new MultiBlockConfig(
                    MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                    2,
                    MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                    1,
                    false))
            .withSlidingDoors(new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 7)))
            .withLocks(
                new LockConfig(
                    false, false, 3, false, new PickingConfig(new PickDurations(1, 2, 3, 4), true)))
            .withKnocking(
                new KnockingConfig(
                    KnockConfig.DEFAULT.withEnabled(false),
                    DoorbellConfig.DEFAULT.withEnabled(false))),
        HeistCraftConfig.DEFAULT
            .withMultiBlock(new MultiBlockConfig(3, 4, 2, 3, true))
            .withSlidingDoors(new SlidingDoorConfig(true, new AutomaticDoorConfig(true, 2)))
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
            .withLocksmith(new LocksmithConfig(false, false, false, 4))
            .withHeists(
                new HeistConfig(
                    7,
                    250,
                    150,
                    false,
                    45,
                    false,
                    25,
                    new CrewShares(List.of(90, 80, 70, 60, 20)),
                    false))
            .withGuns(new GunConfig(250, false, true))
            .withWanted(new WantedConfig(false, false, 9, 45))
            .withGore(new GoreConfig(false, false))
            .withJobs(new JobConfig(false, 35))
            .withSkills(new SkillConfig(false, 250)));
  }

  private static HeistCraftConfig roundTrip(final HeistCraftConfig config) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    SyncServerConfigPayload.CODEC.encode(buf, new SyncServerConfigPayload(config));
    final HeistCraftConfig decoded = SyncServerConfigPayload.CODEC.decode(buf).config();
    assertEquals(0, buf.readableBytes());
    return decoded;
  }

  @ParameterizedTest
  @MethodSource("configs")
  @DisplayName("a client reads back exactly the config the server wrote")
  void configSurvivesTheWire(final HeistCraftConfig config) {
    assertEquals(config, roundTrip(config));
  }

  @Test
  @DisplayName("the whole payload is consumed, so a following packet is not misread")
  void payloadLeavesNothingOnTheBuffer() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    SyncServerConfigPayload.CODEC.encode(
        buf, new SyncServerConfigPayload(HeistCraftConfig.DEFAULT));

    SyncServerConfigPayload.CODEC.decode(buf);

    assertEquals(0, buf.readableBytes());
  }

  @Test
  @DisplayName("the payload channel is namespaced to this mod")
  void payloadChannelIsNamespaced() {
    assertEquals("heistcraft:sync_server_config", SyncServerConfigPayload.ID.id().toString());
  }
}
