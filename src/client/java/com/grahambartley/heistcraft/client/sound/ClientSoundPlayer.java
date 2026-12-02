package com.grahambartley.heistcraft.client.sound;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

public final class ClientSoundPlayer {

  private final Consumer<SoundInstance> engine;
  private final Supplier<Vec3d> listener;

  public ClientSoundPlayer(final Consumer<SoundInstance> engine, final Supplier<Vec3d> listener) {
    this.engine = engine;
    this.listener = listener;
  }

  public static ClientSoundPlayer of(final MinecraftClient client) {
    return new ClientSoundPlayer(
        sound -> client.getSoundManager().play(sound),
        () -> client.gameRenderer.getCamera().getPos());
  }

  public void playRanged(final RangedSoundPayload payload) {
    engine.accept(new RangedSoundInstance(payload, listener));
  }

  public void playInterface(final SoundEvent sound, final float pitch, final float volume) {
    engine.accept(PositionedSoundInstance.master(sound, pitch, volume));
  }
}
