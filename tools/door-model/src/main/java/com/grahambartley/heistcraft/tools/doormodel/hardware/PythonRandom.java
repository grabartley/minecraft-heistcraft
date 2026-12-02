package com.grahambartley.heistcraft.tools.doormodel.hardware;

import java.util.List;

public final class PythonRandom {

  private static final int N = 624;
  private static final int M = 397;

  private final int[] mt = new int[N];
  private int index;

  public PythonRandom(final long seed) {
    initByArray(words(Math.abs(seed)));
  }

  public double random() {
    final long a = Integer.toUnsignedLong(next()) >>> 5;
    final long b = Integer.toUnsignedLong(next()) >>> 6;
    return (a * 67108864.0 + b) * (1.0 / 9007199254740992.0);
  }

  public int getrandbits(final int k) {
    if (k <= 0 || k > 32) {
      throw new IllegalArgumentException("Only 1 to 32 bits are supported, not " + k);
    }
    return (int) (Integer.toUnsignedLong(next()) >>> (32 - k));
  }

  public int randbelow(final int n) {
    final int k = 32 - Integer.numberOfLeadingZeros(n);
    int r = getrandbits(k);
    while (r >= n) {
      r = getrandbits(k);
    }
    return r;
  }

  public <T> T choice(final List<T> items) {
    return items.get(randbelow(items.size()));
  }

  private static int[] words(final long value) {
    if (value == 0) {
      return new int[] {0};
    }
    final int high = (int) (value >>> 32);
    return high == 0 ? new int[] {(int) value} : new int[] {(int) value, high};
  }

  private void initGenrand(final int seed) {
    mt[0] = seed;
    for (int i = 1; i < N; i++) {
      mt[i] = 1812433253 * (mt[i - 1] ^ (mt[i - 1] >>> 30)) + i;
    }
    index = N;
  }

  private void initByArray(final int[] key) {
    initGenrand(19650218);
    int i = 1;
    int j = 0;
    for (int k = Math.max(N, key.length); k > 0; k--) {
      mt[i] = (mt[i] ^ ((mt[i - 1] ^ (mt[i - 1] >>> 30)) * 1664525)) + key[j] + j;
      i++;
      j++;
      if (i >= N) {
        mt[0] = mt[N - 1];
        i = 1;
      }
      if (j >= key.length) {
        j = 0;
      }
    }
    for (int k = N - 1; k > 0; k--) {
      mt[i] = (mt[i] ^ ((mt[i - 1] ^ (mt[i - 1] >>> 30)) * 1566083941)) - i;
      i++;
      if (i >= N) {
        mt[0] = mt[N - 1];
        i = 1;
      }
    }
    mt[0] = 0x80000000;
  }

  private int next() {
    if (index >= N) {
      twist();
    }
    int y = mt[index++];
    y ^= y >>> 11;
    y ^= (y << 7) & 0x9d2c5680;
    y ^= (y << 15) & 0xefc60000;
    y ^= y >>> 18;
    return y;
  }

  private void twist() {
    for (int k = 0; k < N; k++) {
      final int y = (mt[k] & 0x80000000) | (mt[(k + 1) % N] & 0x7fffffff);
      mt[k] = mt[(k + M) % N] ^ (y >>> 1) ^ ((y & 1) != 0 ? 0x9908b0df : 0);
    }
    index = 0;
  }
}
