package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.function.IntFunction;
import net.minecraft.block.Block;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.function.ValueLists;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public record DoorSwingPayload(DoorSwing swing) implements CustomPayload {

  public static final CustomPayload.Id<DoorSwingPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "door_swing"));

  private static final IntFunction<Direction.Axis> AXIS_BY_INDEX =
      ValueLists.createIdToValueFunction(
          Direction.Axis::ordinal, Direction.Axis.values(), ValueLists.OutOfBoundsHandling.ZERO);

  private static final PacketCodec<RegistryByteBuf, Vec3d> PIVOT =
      PacketCodecs.VECTOR3F
          .<RegistryByteBuf>cast()
          .xmap(
              vector -> new Vec3d(vector.x(), vector.y(), vector.z()),
              pivot -> new Vector3f((float) pivot.x, (float) pivot.y, (float) pivot.z));

  private static final PacketCodec<RegistryByteBuf, SwingCell> CELL =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          SwingCell::drawnAt,
          BlockPos.PACKET_CODEC,
          SwingCell::livePos,
          PacketCodecs.entryOf(Block.STATE_IDS),
          SwingCell::state,
          SwingCell::new);

  private static final PacketCodec<RegistryByteBuf, Hinge> HINGE =
      PacketCodec.tuple(
          PIVOT,
          Hinge::pivot,
          PacketCodecs.indexed(AXIS_BY_INDEX, Direction.Axis::ordinal),
          Hinge::axis,
          Hinge::new);

  private static final PacketCodec<RegistryByteBuf, SwingLeaf> LEAF =
      PacketCodec.tuple(
          HINGE,
          SwingLeaf::hinge,
          PacketCodecs.FLOAT,
          SwingLeaf::fromDegrees,
          PacketCodecs.FLOAT,
          SwingLeaf::toDegrees,
          PacketCodecs.VAR_INT,
          SwingLeaf::ticks,
          CELL.collect(PacketCodecs.toList()),
          SwingLeaf::cells,
          SwingLeaf::new);

  private static final PacketCodec<RegistryByteBuf, DoorSwing> SWING =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          DoorSwing::key,
          LEAF.collect(PacketCodecs.toList()),
          DoorSwing::leaves,
          DoorSwing::new);

  public static final PacketCodec<RegistryByteBuf, DoorSwingPayload> CODEC =
      SWING.xmap(DoorSwingPayload::new, DoorSwingPayload::swing);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
