package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.heistcraft.network.GuardMarksPayload;
import com.grahambartley.heistcraft.network.HeistResultPayload;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.network.SyncServerConfigPayload;
import com.grahambartley.heistcraft.network.VaultBandPayload;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.text.KeybindTextContent;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class ConnectedTestPlayer implements AutoCloseable {

  private static final String PLAYER_NAME = "sync-test-player";
  private static final Identifier CHANNEL_ANNOUNCEMENT = Identifier.ofVanilla("register");

  private static final List<ServerPlayerEntity> TICKING = new ArrayList<>();

  static {
    ServerTickEvents.END_SERVER_TICK.register(server -> tickPlayers());
  }

  private final MinecraftServer server;
  private final ServerPlayerEntity player;
  private final EmbeddedChannel channel;

  private ConnectedTestPlayer(
      final MinecraftServer server,
      final ServerPlayerEntity player,
      final EmbeddedChannel channel) {
    this.server = server;
    this.player = player;
    this.channel = channel;
  }

  public static ConnectedTestPlayer join(final TestContext context) {
    return join(context, PLAYER_NAME);
  }

  public static ConnectedTestPlayer join(final TestContext context, final String name) {
    return join(context, new GameProfile(UUID.randomUUID(), name));
  }

  public static ConnectedTestPlayer join(final TestContext context, final GameProfile profile) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerPlayerEntity player =
        new ServerPlayerEntity(
            server, context.getWorld(), profile, SyncedClientOptions.createDefault());
    final ClientConnection connection = new ClientConnection(NetworkSide.SERVERBOUND);
    final EmbeddedChannel channel = new EmbeddedChannel(connection);

    server
        .getPlayerManager()
        .onPlayerConnect(connection, player, ConnectedClientData.createDefault(profile, false));

    return new ConnectedTestPlayer(server, player, channel);
  }

  public ServerPlayerEntity player() {
    return player;
  }

  public ConnectedTestPlayer listeningTo(final CustomPayload.Id<?> payload) {
    final RegistryByteBuf announcement =
        new RegistryByteBuf(Unpooled.buffer(), server.getRegistryManager());
    announcement.writeIdentifier(CHANNEL_ANNOUNCEMENT);
    announcement.writeBytes(payload.id().toString().getBytes(StandardCharsets.US_ASCII));
    player.networkHandler.onCustomPayload(CustomPayloadC2SPacket.CODEC.decode(announcement));
    return this;
  }

  public List<HeatBand> receivedBands() {
    channel.flushOutbound();
    final List<HeatBand> bands = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof VaultBandPayload payload) {
        bands.add(payload.band());
      }
    }
    return bands;
  }

  public List<HeistResult> receivedHeistResults() {
    channel.flushOutbound();
    final List<HeistResult> results = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof HeistResultPayload payload) {
        results.add(payload.result());
      }
    }
    return results;
  }

  public List<HeistCraftConfig> receivedConfigs() {
    final List<HeistCraftConfig> configs = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof SyncServerConfigPayload payload) {
        configs.add(payload.config());
      }
    }
    return configs;
  }

  public List<RangedSoundPayload> receivedSounds() {
    channel.flushOutbound();
    final List<RangedSoundPayload> sounds = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof RangedSoundPayload payload) {
        sounds.add(payload);
      }
    }
    return sounds;
  }

  public List<GuardMarksPayload> receivedMarks() {
    channel.flushOutbound();
    final List<GuardMarksPayload> marks = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof GuardMarksPayload payload) {
        marks.add(payload);
      }
    }
    return marks;
  }

  public List<GlassCutPayload> receivedGlassCuts() {
    channel.flushOutbound();
    final List<GlassCutPayload> cuts = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof GlassCutPayload payload) {
        cuts.add(payload);
      }
    }
    return cuts;
  }

  public List<Identifier> receivedStops() {
    channel.flushOutbound();
    final List<Identifier> stops = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof StopSoundS2CPacket packet) {
        stops.add(packet.getSoundId());
      }
    }
    return stops;
  }

  public List<String> receivedMessageKeys() {
    final List<String> keys = new ArrayList<>();
    receivedMessages().forEach(message -> collectKeys(message, keys));
    return keys;
  }

  public List<Text> receivedMessages() {
    channel.flushOutbound();
    return channel.outboundMessages().stream()
        .filter(GameMessageS2CPacket.class::isInstance)
        .map(message -> ((GameMessageS2CPacket) message).content())
        .toList();
  }

  public boolean toldOfDeath(final LivingEntity entity) {
    channel.flushOutbound();
    return channel.outboundMessages().stream()
        .filter(EntityStatusS2CPacket.class::isInstance)
        .map(EntityStatusS2CPacket.class::cast)
        .anyMatch(
            packet ->
                packet.getStatus()
                        == EntityStatuses.PLAY_DEATH_SOUND_OR_ADD_PROJECTILE_HIT_PARTICLES
                    && packet.getEntity(entity.getWorld()) == entity);
  }

  public boolean toldOfTrackedValue(final Entity entity, final Object value) {
    channel.flushOutbound();
    return channel.outboundMessages().stream()
        .filter(EntityTrackerUpdateS2CPacket.class::isInstance)
        .map(EntityTrackerUpdateS2CPacket.class::cast)
        .filter(packet -> packet.id() == entity.getId())
        .flatMap(packet -> packet.trackedValues().stream())
        .anyMatch(entry -> value.equals(entry.value()));
  }

  public List<Identifier> receivedSoundIds() {
    channel.flushOutbound();
    return channel.outboundMessages().stream()
        .filter(PlaySoundS2CPacket.class::isInstance)
        .map(message -> ((PlaySoundS2CPacket) message).getSound().value().getId())
        .toList();
  }

  private static void collectKeys(final Text text, final List<String> keys) {
    if (text.getContent() instanceof KeybindTextContent keybind) {
      keys.add(keybind.getKey());
    }
    if (text.getContent() instanceof TranslatableTextContent translatable) {
      keys.add(translatable.getKey());
      for (final Object arg : translatable.getArgs()) {
        if (arg instanceof Text nested) {
          collectKeys(nested, keys);
        }
      }
    }
    for (final Text sibling : text.getSiblings()) {
      collectKeys(sibling, keys);
    }
  }

  public ConnectedTestPlayer standingAt(final TestContext context, final BlockPos relativePos) {
    stand(context, player, relativePos);
    return this;
  }

  public static void stand(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relativePos) {
    final Vec3d feet = Vec3d.ofBottomCenter(context.getAbsolutePos(relativePos));
    player.refreshPositionAndAngles(feet.x, feet.y, feet.z, 0.0f, 0.0f);
    player.setVelocity(Vec3d.ZERO);
    player.setOnGround(true);
  }

  public ConnectedTestPlayer inSurvival() {
    player.changeGameMode(GameMode.SURVIVAL);
    return this;
  }

  public ConnectedTestPlayer ticking() {
    TICKING.add(player);
    return this;
  }

  private static void tickPlayers() {
    TICKING.removeIf(ServerPlayerEntity::isRemoved);
    List.copyOf(TICKING).forEach(ServerPlayerEntity::playerTick);
  }

  public void forgetReceived() {
    channel.flushOutbound();
    channel.outboundMessages().clear();
  }

  public static void finish(final TestContext context, final ServerPlayerEntity player) {
    leave(context.getWorld().getServer().getPlayerManager(), player);
    context.complete();
  }

  public static void leaveWithoutFinishing(
      final TestContext context, final ServerPlayerEntity player) {
    leave(context.getWorld().getServer().getPlayerManager(), player);
  }

  @Override
  public void close() {
    leave(server.getPlayerManager(), player);
  }

  private static void leave(final PlayerManager players, final ServerPlayerEntity player) {
    if (players.getPlayer(player.getUuid()) == player) {
      players.remove(player);
    }
  }
}
