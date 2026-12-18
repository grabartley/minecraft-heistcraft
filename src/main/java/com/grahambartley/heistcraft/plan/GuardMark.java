package com.grahambartley.heistcraft.plan;

import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public record GuardMark(int entityId, RegistryKey<World> dimension, UUID marker, long expiresAt) {}
