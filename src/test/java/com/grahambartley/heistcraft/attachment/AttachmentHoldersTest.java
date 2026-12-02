package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AttachmentHoldersTest {

  @Test
  @DisplayName("doors and trapdoors hold attachments, and other blocks do not")
  void doorsAndTrapdoorsHoldAttachments() {
    assertTrue(
        AttachmentHolders.holds(new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())));
    assertTrue(
        AttachmentHolders.holds(
            new TrapdoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())));
    assertFalse(AttachmentHolders.holds(new Block(AbstractBlock.Settings.create())));
  }
}
