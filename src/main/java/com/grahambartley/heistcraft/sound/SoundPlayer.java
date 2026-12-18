package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public final class SoundPlayer {

  private static final SoundPlayer SHARED = playNetworking();

  private static final int STOP_MARGIN = 16;

  private final BiConsumer<ServerPlayerEntity, RangedSoundPayload> sender;
  private final BiConsumer<ServerPlayerEntity, StopSoundS2CPacket> stopper;

  public SoundPlayer(final BiConsumer<ServerPlayerEntity, RangedSoundPayload> sender) {
    this(sender, (listener, packet) -> listener.networkHandler.sendPacket(packet));
  }

  public SoundPlayer(
      final BiConsumer<ServerPlayerEntity, RangedSoundPayload> sender,
      final BiConsumer<ServerPlayerEntity, StopSoundS2CPacket> stopper) {
    this.sender = sender;
    this.stopper = stopper;
  }

  public static SoundPlayer playNetworking() {
    return new SoundPlayer(ServerPlayNetworking::send);
  }

  public static SoundPlayer shared() {
    return SHARED;
  }

  public static boolean hears(final Vec3d listener, final Vec3d source, final int radius) {
    return listener.squaredDistanceTo(source) <= (double) radius * radius;
  }

  public int atBlock(final WorldAccess world, final BlockPos pos, final SoundCue cue) {
    return at(world, null, Vec3d.ofCenter(pos), cue);
  }

  public int atBlockFor(
      final WorldAccess world, final PlayerEntity actor, final BlockPos pos, final SoundCue cue) {
    return at(world, actor, Vec3d.ofCenter(pos), cue);
  }

  public int at(final WorldAccess world, final Vec3d pos, final SoundCue cue) {
    return at(world, null, pos, cue);
  }

  public int atEntity(final PlayerEntity actor, final SoundCue cue) {
    return at(actor.getWorld(), actor, actor.getPos(), cue);
  }

  public void toPlayer(final ServerPlayerEntity player, final SoundCue cue) {
    sender.accept(player, RangedSoundPayload.of(cue, player.getPos()));
  }

  public void toPlayerFrom(final ServerPlayerEntity player, final Vec3d pos, final SoundCue cue) {
    sender.accept(player, RangedSoundPayload.of(cue, pos));
  }

  public void stopAtBlock(final ServerWorld world, final BlockPos pos, final SoundCue cue) {
    final Vec3d source = Vec3d.ofCenter(pos);
    final StopSoundS2CPacket packet = new StopSoundS2CPacket(cue.sound().getId(), cue.category());
    for (final ServerPlayerEntity listener : world.getPlayers()) {
      if (hears(listener.getEyePos(), source, cue.radius() + STOP_MARGIN)) {
        stopper.accept(listener, packet);
      }
    }
  }

  private int at(
      final WorldAccess world, final PlayerEntity actor, final Vec3d pos, final SoundCue cue) {
    if (!(world instanceof ServerWorld server)) {
      if (actor != null && world instanceof World local) {
        local.playSound(
            actor, pos.x, pos.y, pos.z, cue.sound(), cue.category(), cue.volume(), cue.pitch());
      }
      return 0;
    }
    final RangedSoundPayload payload = RangedSoundPayload.of(cue, pos);
    int reached = 0;
    for (final ServerPlayerEntity listener : server.getPlayers()) {
      if (listener != actor && hears(listener.getEyePos(), pos, cue.radius())) {
        sender.accept(listener, payload);
        reached++;
      }
    }
    return reached;
  }
}
