package com.grahambartley.heistcraft.plan;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.math.BlockBox;

public record CasedRoom(int index, String name, BlockBox box, List<RoomMark> marks) {

  public static final Codec<CasedRoom> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("index").forGetter(CasedRoom::index),
                      Codec.STRING.fieldOf("name").forGetter(CasedRoom::name),
                      BlockBox.CODEC.fieldOf("box").forGetter(CasedRoom::box),
                      RoomMark.CODEC.listOf().fieldOf("marks").forGetter(CasedRoom::marks))
                  .apply(instance, CasedRoom::new));

  public CasedRoom {
    marks = List.copyOf(marks);
  }

  public List<RoomMark> marks(final RoomMarkKind kind) {
    return marks.stream().filter(mark -> mark.kind() == kind).toList();
  }

  public long count(final RoomMarkKind kind) {
    return marks.stream().filter(mark -> mark.kind() == kind).count();
  }
}
