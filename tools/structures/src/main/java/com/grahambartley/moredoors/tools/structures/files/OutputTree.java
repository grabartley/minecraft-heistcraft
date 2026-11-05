package com.grahambartley.moredoors.tools.structures.files;

import com.grahambartley.moredoors.tools.structures.nbt.NbtWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class OutputTree {

  private final Path root;
  private final Set<String> written = new TreeSet<>();

  public OutputTree(final Path root) {
    this.root = root;
  }

  public Path root() {
    return root;
  }

  public Set<String> written() {
    return Set.copyOf(written);
  }

  public void json(final String relative, final String text) {
    final byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
    final Path file = file(relative);
    if (!Files.exists(file) || !Arrays.equals(read(file), bytes)) {
      write(file, bytes);
    }
  }

  public void nbt(final String relative, final Map<String, Object> rootTag) {
    final byte[] payload = NbtWriter.bytes(rootTag);
    final Path file = file(relative);
    if (!Files.exists(file) || !Arrays.equals(uncompressed(file), payload)) {
      write(file, compressed(payload));
    }
  }

  public static byte[] uncompressed(final Path file) {
    try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
      return in.readAllBytes();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private Path file(final String relative) {
    written.add(relative);
    return root.resolve(relative);
  }

  private static byte[] compressed(final byte[] payload) {
    final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    try (OutputStream out = new GZIPOutputStream(buffer)) {
      out.write(payload);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return buffer.toByteArray();
  }

  private static byte[] read(final Path file) {
    try {
      return Files.readAllBytes(file);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void write(final Path file, final byte[] bytes) {
    try {
      Files.createDirectories(file.getParent());
      Files.write(file, bytes);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
