package com.grahambartley.heistcraft.gametest;

import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.WorldSettings;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;

public final class TestSettings {

  private final List<Choice<?>> choices;

  private TestSettings(final List<Choice<?>> choices) {
    this.choices = List.copyOf(choices);
  }

  public static <T> TestSettings of(final Setting<T> setting, final T value) {
    return new TestSettings(List.of(new Choice<>(setting, value)));
  }

  public static TestSettings asTheyAre(final List<? extends Setting<?>> settings) {
    final List<Choice<?>> choices = new ArrayList<>();
    settings.forEach(setting -> choices.add(Choice.asItIs(setting)));
    return new TestSettings(choices);
  }

  public <T> TestSettings and(final Setting<T> setting, final T value) {
    final List<Choice<?>> all = new ArrayList<>(choices);
    all.add(new Choice<>(setting, value));
    return new TestSettings(all);
  }

  public Restore apply(final ServerWorld world) {
    final Restore restore = new Restore();
    try {
      choices.forEach(choice -> restore.first(choice.apply(world)));
    } catch (final IllegalStateException refused) {
      restore.close();
      throw refused;
    }
    return restore;
  }

  public void during(final TestContext context, final Runnable body) {
    returning(
        context,
        () -> {
          body.run();
          return null;
        });
  }

  public <T> T returning(final TestContext context, final Supplier<T> body) {
    try (Restore restore = apply(context.getWorld())) {
      return body.get();
    }
  }

  public static <T> void set(final ServerWorld world, final Setting<T> setting, final T value) {
    WorldSettings.set(world.getServer(), setting, value)
        .ifPresent(
            reason -> {
              throw new IllegalStateException(
                  setting.id() + " refused " + value + ": " + reason.getString());
            });
  }

  private record Choice<T>(Setting<T> setting, T value) {

    private static <T> Choice<T> asItIs(final Setting<T> setting) {
      return new Choice<>(setting, WorldSettings.value(setting));
    }

    private Runnable apply(final ServerWorld world) {
      final T before = WorldSettings.value(setting);
      set(world, setting, value);
      return () -> set(world, setting, before);
    }
  }

  public static final class Restore implements AutoCloseable {

    private final Deque<Runnable> undo = new ArrayDeque<>();

    private Restore() {}

    private void first(final Runnable step) {
      undo.push(step);
    }

    @Override
    public void close() {
      while (!undo.isEmpty()) {
        undo.pop().run();
      }
    }
  }
}
