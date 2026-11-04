package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorSwingPayloadTest {

  private static BlockState registered(final BlockState state) {
    Block.STATE_IDS.add(state);
    return state;
  }

  @ParameterizedTest
  @EnumSource(Direction.Axis.class)
  @DisplayName("a client reads back every leaf, hinge, angle, pace, and cell of a swing")
  void survivesTheWire(final Direction.Axis axis) {
    final SwingCell cell =
        new SwingCell(
            new BlockPos(-30_000, 70, 12),
            new BlockPos(-30_001, 70, 12),
            registered(
                new BaseDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get())
                    .getDefaultState()
                    .with(DoorBlock.FACING, Direction.WEST)));
    final DoorSwing swing =
        new DoorSwing(
            new BlockPos(-30_000, 70, 12),
            List.of(
                new SwingLeaf(
                    new Hinge(new Vec3d(0.5, 0.0, 0.1875), axis), 0.0f, -90.0f, 10, List.of(cell)),
                new SwingLeaf(
                    new Hinge(new Vec3d(3.5, 0.0, 0.1875), axis),
                    90.0f,
                    0.0f,
                    10,
                    List.of(cell, cell))));
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);

    DoorSwingPayload.CODEC.encode(buf, new DoorSwingPayload(swing));
    final DoorSwingPayload read = DoorSwingPayload.CODEC.decode(buf);

    assertEquals(0, buf.readableBytes());
    assertEquals(swing, read.swing());
  }
}
