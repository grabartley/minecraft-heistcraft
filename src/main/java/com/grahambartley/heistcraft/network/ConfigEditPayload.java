package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ConfigEditPayload(Map<String, String> changes) implements CustomPayload {

  public static final int LONGEST_NAME = 64;
  public static final int LONGEST_VALUE = 32;

  public static final CustomPayload.Id<ConfigEditPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "config_edit"));

  public static final PacketCodec<PacketByteBuf, ConfigEditPayload> CODEC =
      PacketCodecs.<PacketByteBuf, String, String, Map<String, String>>map(
              HashMap::new,
              PacketCodecs.string(LONGEST_NAME),
              PacketCodecs.string(LONGEST_VALUE),
              ServerConfigOptions.all().size())
          .xmap(ConfigEditPayload::new, ConfigEditPayload::changes);

  public ConfigEditPayload {
    changes = changes == null ? Map.of() : Map.copyOf(changes);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
