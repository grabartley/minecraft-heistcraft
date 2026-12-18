package com.grahambartley.heistcraft.crew;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;

public sealed interface RoleKit {

  boolean heldBy(Predicate<TagKey<Item>> carries, ToIntFunction<TagKey<Item>> worn);

  record Carried(List<TagKey<Item>> parts) implements RoleKit {

    public Carried {
      parts = List.copyOf(parts);
    }

    @Override
    public boolean heldBy(
        final Predicate<TagKey<Item>> carries, final ToIntFunction<TagKey<Item>> worn) {
      return parts.stream().allMatch(carries);
    }
  }

  record Worn(TagKey<Item> pieces, int count) implements RoleKit {

    @Override
    public boolean heldBy(
        final Predicate<TagKey<Item>> carries, final ToIntFunction<TagKey<Item>> worn) {
      return worn.applyAsInt(pieces) >= count;
    }
  }
}
