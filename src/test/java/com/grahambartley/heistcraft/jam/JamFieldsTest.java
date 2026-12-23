package com.grahambartley.heistcraft.jam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class JamFieldsTest {

  private static final BlockPos HERE = new BlockPos(0, 64, 0);

  @Test
  @DisplayName("where two jams meet, the one that ends last decides")
  void longestWins() {
    final JamFields fields = new JamFields();
    fields.add(new JamField(HERE, 100));
    fields.add(new JamField(HERE.east(4), 250));
    assertEquals(200, fields.left(HERE, 50));
    assertEquals(50, fields.left(HERE.west(5), 50));
    assertEquals(0, fields.left(HERE.west(7), 50));
  }

  @Test
  @DisplayName("a jam that has run out cuts nothing")
  void ranOut() {
    final JamFields fields = new JamFields();
    fields.add(new JamField(HERE, 100));
    assertEquals(0, fields.left(HERE, 100));
  }

  @Test
  @DisplayName("jams survive a save")
  void survivesSave() {
    final JamFields fields = new JamFields();
    fields.add(new JamField(HERE, 100));
    final NbtCompound saved = fields.writeNbt(new NbtCompound(), null);
    assertEquals(List.of(new JamField(HERE, 100)), JamFields.fromNbt(saved, null).all());
  }

  @Test
  @DisplayName("a removed jam is gone")
  void removed() {
    final JamFields fields = new JamFields();
    final JamField field = new JamField(HERE, 100);
    fields.add(field);
    fields.remove(field);
    assertTrue(fields.isEmpty());
  }
}
