package com.grahambartley.heistcraft.loot;

import java.util.function.Supplier;
import net.minecraft.item.Item;

public record WorldLootEntry(Supplier<Item> item, WorldLootKind kind, int weight) {}
