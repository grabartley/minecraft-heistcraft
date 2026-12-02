package com.grahambartley.heistcraft.attachment;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import java.util.Objects;

public record DoorAttachmentType<A>(String id, Codec<A> codec) {

  public DoorAttachmentType {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(codec, "codec");
    if (!id.matches("[a-z0-9_]+")) {
      throw new IllegalArgumentException(
          "Attachment type id must be lowercase alphanumeric with underscores, got: " + id);
    }
  }

  public String savedDataId() {
    return HeistCraft.MOD_ID + "_" + id;
  }
}
