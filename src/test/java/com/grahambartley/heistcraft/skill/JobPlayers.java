package com.grahambartley.heistcraft.skill;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

public final class JobPlayers {

  private static final BlockBox WARD = new BlockBox(0, 0, 0, 10, 10, 10);
  private static final BlockPos INSIDE = new BlockPos(5, 5, 5);
  private static final BlockPos OUTSIDE = new BlockPos(5, 30, 5);

  private JobPlayers() {}

  public static ServerPlayerEntity knowing(final String skill, final int rank, final Ground on) {
    final ServerPlayerEntity player = SkilledPlayers.knowing(skill, rank);
    final UUID id = UUID.randomUUID();
    final ServerWorld world = player.getServerWorld();
    final MinecraftServer server = mock(MinecraftServer.class);
    final PersistentStateManager saved = mock(PersistentStateManager.class);
    final VaultSites sites = new VaultSites();
    sites.put(
        VaultSite.fresh(new ChunkPos(0, 0), VaultTypes.BANK, WARD, List.of(WARD), BlockPos.ORIGIN));
    final WantedRecords records = new WantedRecords();
    records.keep(
        new BountyParty(
            UUID.randomUUID(),
            on == Ground.HUNTED ? id : UUID.randomUUID(),
            List.of(UUID.randomUUID()),
            GlobalPos.create(World.OVERWORLD, OUTSIDE),
            0));
    when(player.getUuid()).thenReturn(id);
    walkTo(player, on);
    when(player.getServer()).thenReturn(server);
    when(server.getOverworld()).thenReturn(world);
    when(world.getPersistentStateManager()).thenReturn(saved);
    when(saved.getOrCreate(any(), eq("heistcraft_vault_sites"))).thenReturn(sites);
    when(saved.getOrCreate(any(), eq("heistcraft_wanted"))).thenReturn(records);
    return player;
  }

  public static void walkTo(final ServerPlayerEntity player, final Ground on) {
    when(player.getBlockPos()).thenReturn(on == Ground.JOB ? INSIDE : OUTSIDE);
  }

  public enum Ground {
    JOB,
    HUNTED,
    WILD
  }
}
