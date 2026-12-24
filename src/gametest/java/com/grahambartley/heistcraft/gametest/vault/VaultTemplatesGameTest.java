package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.world.StaffRooms;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.Resource;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultTemplatesGameTest implements FabricGameTest {

  private static final String BATCH = "vault-templates";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String FOLDER = "structure/vault";
  private static final int LEAST_TEMPLATES = 80;
  private static final int LEAST_ROOMS = 12;
  private static final String MARKER = "heistcraft:vault_marker";
  private static final String SEALED_DOOR = "heistcraft:sealed_door_seed";
  private static final String NO_POOL = "minecraft:empty";

  private static NbtCompound read(final Resource resource) throws IOException {
    try (InputStream in = resource.getInputStream()) {
      return NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes());
    }
  }

  private static void paletteIsReal(
      final TestContext context, final Identifier id, final NbtList palette) {
    for (final NbtElement element : palette) {
      final NbtCompound entry = (NbtCompound) element;
      final Identifier name = Identifier.of(entry.getString("Name"));
      context.assertTrue(Registries.BLOCK.containsId(name), id + " names no block " + name);
      final Block block = Registries.BLOCK.get(name);
      final NbtCompound properties = entry.getCompound("Properties");
      for (final String key : properties.getKeys()) {
        final Property<?> property = block.getStateManager().getProperty(key);
        context.assertTrue(property != null, id + ": " + name + " has no property " + key);
        context.assertTrue(
            property.parse(properties.getString(key)).isPresent(),
            id + ": " + name + " " + key + " has no value " + properties.getString(key));
      }
    }
  }

  private static void blocksFitAndPoolsExist(
      final TestContext context, final Identifier id, final NbtCompound template) {
    final int size = template.getList("palette", NbtElement.COMPOUND_TYPE).size();
    final NbtList extent = template.getList("size", NbtElement.INT_TYPE);
    for (final NbtElement element : template.getList("blocks", NbtElement.COMPOUND_TYPE)) {
      final NbtCompound block = (NbtCompound) element;
      context.assertTrue(block.getInt("state") < size, id + " points past its palette");
      final NbtList pos = block.getList("pos", NbtElement.INT_TYPE);
      for (int axis = 0; axis < 3; axis++) {
        context.assertTrue(
            pos.getInt(axis) >= 0 && pos.getInt(axis) < extent.getInt(axis),
            id + " has a block outside its size");
      }
      final String pool = block.getCompound("nbt").getString("pool");
      if (!pool.isEmpty() && !pool.equals(NO_POOL)) {
        context.assertTrue(
            context
                .getWorld()
                .getRegistryManager()
                .get(RegistryKeys.TEMPLATE_POOL)
                .containsId(Identifier.of(pool)),
            id + " names no pool " + pool);
      }
    }
  }

  private static Map<Identifier, Resource> shipped(final TestContext context) {
    return context
        .getWorld()
        .getServer()
        .getResourceManager()
        .findResources(
            FOLDER,
            id -> id.getNamespace().equals(HeistCraft.MOD_ID) && id.getPath().endsWith(".nbt"));
  }

  private static List<BlockPos> startsOfStaffRooms(final NbtCompound template) {
    final NbtList palette = template.getList("palette", NbtElement.COMPOUND_TYPE);
    final List<BlockPos> starts = new ArrayList<>();
    for (final NbtElement element : template.getList("blocks", NbtElement.COMPOUND_TYPE)) {
      final NbtCompound block = (NbtCompound) element;
      final NbtCompound state = palette.getCompound(block.getInt("state"));
      final NbtCompound properties = state.getCompound("Properties");
      final NbtList at = block.getList("pos", NbtElement.INT_TYPE);
      final BlockPos pos = new BlockPos(at.getInt(0), at.getInt(1), at.getInt(2));
      if (state.getString("Name").equals(MARKER)
          && properties.getString("kind").equals("barracks")) {
        starts.add(pos);
      } else if (state.getString("Name").equals(SEALED_DOOR)) {
        starts.add(pos.offset(Direction.byName(properties.getString("facing"))));
      }
    }
    return starts;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void everyBarracksAndVaultRoomClosesOff(TestContext context) {
    final int[] rooms = {0};
    shipped(context)
        .forEach(
            (id, resource) -> {
              try {
                final List<BlockPos> starts = startsOfStaffRooms(read(resource));
                rooms[0] += starts.size();
                final List<StaffRoom> closed = starts.isEmpty() ? List.of() : closed(context, id);
                for (final BlockPos start : starts) {
                  context.assertTrue(
                      closed.stream().anyMatch(room -> room.contains(start)),
                      id + " has a room that does not close off at " + start.toShortString());
                }
              } catch (final IOException failure) {
                throw new IllegalStateException("Cannot read " + id, failure);
              }
            });
    context.assertTrue(rooms[0] >= LEAST_ROOMS, "Only found " + rooms[0] + " staff rooms");
    context.complete();
  }

  private static NbtCompound state(final String block) {
    final NbtCompound state = new NbtCompound();
    state.putString("Name", block);
    return state;
  }

  private static List<StaffRoom> roomWithAJigsaw(final String finalState) {
    final NbtList palette = new NbtList();
    palette.add(state("minecraft:stone"));
    palette.add(state("minecraft:jigsaw"));
    final NbtCompound marker = state(MARKER);
    final NbtCompound kind = new NbtCompound();
    kind.putString("kind", "barracks");
    marker.put("Properties", kind);
    palette.add(marker);
    final NbtList blocks = new NbtList();
    for (final BlockPos pos : BlockPos.iterate(0, 0, 0, 2, 2, 2)) {
      final boolean jigsaw = pos.equals(new BlockPos(1, 1, 0));
      final NbtCompound block = new NbtCompound();
      block.put("pos", ints(pos.getX(), pos.getY(), pos.getZ()));
      block.putInt("state", jigsaw ? 1 : pos.equals(new BlockPos(1, 1, 1)) ? 2 : 0);
      if (jigsaw) {
        final NbtCompound nbt = new NbtCompound();
        nbt.putString("final_state", finalState);
        block.put("nbt", nbt);
      }
      blocks.add(block);
    }
    final NbtCompound piece = new NbtCompound();
    piece.put("size", ints(3, 3, 3));
    piece.put("palette", palette);
    piece.put("blocks", blocks);
    final StructureTemplate template = new StructureTemplate();
    template.readNbt(Registries.BLOCK.getReadOnlyWrapper(), piece);
    return StaffRooms.placed(template, BlockPos.ORIGIN, BlockRotation.NONE);
  }

  private static NbtList ints(final int... values) {
    final NbtList list = new NbtList();
    for (final int value : values) {
      list.add(NbtInt.of(value));
    }
    return list;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aJigsawThatNamesNoBlockLeavesItsRoomOut(TestContext context) {
    context.assertTrue(
        roomWithAJigsaw("minecraft:stone").size() == 1, "A good jigsaw shuts the room");
    context.assertTrue(
        roomWithAJigsaw("minecraft:no_such_block").isEmpty(),
        "A broken jigsaw leaves a gap, so the room does not close off");
    context.assertTrue(roomWithAJigsaw("").isEmpty(), "So does an empty one");
    context.complete();
  }

  private static List<StaffRoom> closed(final TestContext context, final Identifier id) {
    final String path = id.getPath();
    final Identifier name =
        id.withPath(path.substring("structure/".length(), path.length() - ".nbt".length()));
    return StaffRooms.placed(
        context.getWorld().getStructureTemplateManager().getTemplateOrBlank(name),
        BlockPos.ORIGIN,
        BlockRotation.NONE);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void everyTemplateUsesRealBlocksAndPools(TestContext context) {
    final Map<Identifier, Resource> found = shipped(context);
    context.assertTrue(found.size() >= LEAST_TEMPLATES, "Only found " + found.size());
    found.forEach(
        (id, resource) -> {
          try {
            final NbtCompound template = read(resource);
            paletteIsReal(context, id, template.getList("palette", NbtElement.COMPOUND_TYPE));
            blocksFitAndPoolsExist(context, id, template);
          } catch (final IOException failure) {
            throw new IllegalStateException("Cannot read " + id, failure);
          }
        });
    context.complete();
  }
}
