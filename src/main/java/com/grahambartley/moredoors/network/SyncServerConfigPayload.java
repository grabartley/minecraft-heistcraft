package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncServerConfigPayload(MoreDoorsConfig config) implements CustomPayload {

  public static final CustomPayload.Id<SyncServerConfigPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "sync_server_config"));

  public static final PacketCodec<PacketByteBuf, SyncServerConfigPayload> CODEC =
      PacketCodec.of(SyncServerConfigPayload::write, SyncServerConfigPayload::read);

  public SyncServerConfigPayload {
    config = config == null ? MoreDoorsConfig.DEFAULT : config;
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }

  private void write(final PacketByteBuf buf) {
    final MultiBlockConfig multiBlock = config.multiBlock();
    buf.writeVarInt(multiBlock.maxDoorHeight());
    buf.writeVarInt(multiBlock.maxDoorWidth());
    buf.writeBoolean(multiBlock.splitWideDoorsIntoDoubleDoors());
    buf.writeBoolean(config.slidingDoors().slidingDoorsEnabled());
    buf.writeBoolean(config.locks().locksEnabled());
    buf.writeBoolean(config.locks().lockpickingEnabled());
    buf.writeBoolean(config.knocking().knockingEnabled());
    buf.writeBoolean(config.knocking().doorbellsEnabled());
  }

  private static SyncServerConfigPayload read(final PacketByteBuf buf) {
    final MultiBlockConfig multiBlock =
        new MultiBlockConfig(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    final SlidingDoorConfig slidingDoors = new SlidingDoorConfig(buf.readBoolean());
    final LockConfig locks = new LockConfig(buf.readBoolean(), buf.readBoolean());
    final KnockingConfig knocking = new KnockingConfig(buf.readBoolean(), buf.readBoolean());
    return new SyncServerConfigPayload(
        new MoreDoorsConfig(multiBlock, slidingDoors, locks, knocking));
  }
}
