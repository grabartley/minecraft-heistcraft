package com.grahambartley.heistcraft.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.util.math.BlockPos;

public sealed interface DoorStructureLink {

  Codec<DoorStructureLink> CODEC =
      Codec.either(
              DoorStructure.CODEC.fieldOf("structure").codec(),
              BlockPos.CODEC.fieldOf("controller").codec())
          .xmap(
              either -> either.map(Controller::new, Member::new),
              link ->
                  link instanceof Controller controller
                      ? Either.left(controller.structure())
                      : Either.right(((Member) link).controller()));

  record Controller(DoorStructure structure) implements DoorStructureLink {}

  record Member(BlockPos controller) implements DoorStructureLink {}
}
