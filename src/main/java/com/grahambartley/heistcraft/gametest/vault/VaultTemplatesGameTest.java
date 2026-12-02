package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.Resource;
import net.minecraft.state.property.Property;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;

public final class VaultTemplatesGameTest implements FabricGameTest {

  private static final String BATCH = "vault-templates";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String FOLDER = "structure/vault";
  private static final int LEAST_TEMPLATES = 80;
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void everyTemplateUsesRealBlocksAndPools(TestContext context) {
    final Map<Identifier, Resource> found =
        context
            .getWorld()
            .getServer()
            .getResourceManager()
            .findResources(
                FOLDER,
                id -> id.getNamespace().equals(HeistCraft.MOD_ID) && id.getPath().endsWith(".nbt"));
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
