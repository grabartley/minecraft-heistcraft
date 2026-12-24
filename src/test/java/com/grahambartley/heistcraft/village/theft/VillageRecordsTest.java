package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VillageRecordsTest {

  private static final UUID ANNA = new UUID(0L, 1L);
  private static final UUID BEN = new UUID(0L, 2L);
  private static final Village VILLAGE = new Village(7L, new BlockBox(0, 60, 0, 99, 79, 49));
  private static final Village NEIGHBOUR = new Village(8L, new BlockBox(120, 60, 0, 160, 79, 49));
  private static final Vec3d BETWEEN = new Vec3d(110, 70, 20);
  private static final Vec3d FAR = new Vec3d(400, 70, 20);

  private static VillageRecords grudges() {
    final VillageRecords records = new VillageRecords();
    records.change(VILLAGE, record -> record.change(ANNA, grudge -> grudge.plus(25)));
    records.change(NEIGHBOUR, record -> record.change(ANNA, grudge -> grudge.plus(75)));
    return records;
  }

  @Test
  @DisplayName("someone near two villages holds the worse grudge, and someone far away none")
  void grudgeAt() {
    final VillageRecords records = grudges();
    assertEquals(75, records.grudgeAt(BETWEEN, ANNA));
    assertEquals(25, records.grudgeAt(new Vec3d(10, 70, 20), ANNA));
    assertEquals(0, records.grudgeAt(FAR, ANNA));
    assertEquals(0, records.grudgeAt(BETWEEN, BEN));
  }

  @Test
  @DisplayName("grudges and the golem's rest survive a restart")
  void saved() {
    final VillageRecords records = grudges();
    records.change(VILLAGE, VillageRecord::golemCame);
    final VillageRecords loaded =
        VillageRecords.read(records.writeNbt(new NbtCompound(), null), null);
    assertEquals(records.of(VILLAGE), loaded.of(VILLAGE));
    assertEquals(records.of(NEIGHBOUR), loaded.of(NEIGHBOUR));
  }

  @Test
  @DisplayName("a village with nothing to remember is dropped")
  void dropped() {
    final VillageRecords records = grudges();
    records.change(VILLAGE, record -> record.forgetting(ANNA));
    assertEquals(List.of(records.of(NEIGHBOUR)), List.copyOf(records.all()));
  }
}
