/*
 * HPPC
 *
 * Copyright (C) 2010-2026 Carrot Search s.c. and contributors
 * All rights reserved.
 *
 * Refer to the full license file "LICENSE.txt":
 * https://github.com/carrotsearch/hppc/blob/master/LICENSE.txt
 */
package com.carrotsearch.hppc;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.carrotsearch.hppc.cursors.IntCursor;
import com.carrotsearch.hppc.cursors.LongCursor;
import com.carrotsearch.hppc.predicates.IntPredicate;
import com.carrotsearch.hppc.predicates.LongPredicate;
import com.carrotsearch.randomizedtesting.jupiter.RandomizedTest;
import com.carrotsearch.randomizedtesting.jupiter.generators.RandomNumbers;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Regression tests against <code>java.util.BitSet</code>. */
public class BitSetTest extends RandomizedTest {
  /** The word index of this bit is 2^32, which is word 0 once narrowed to an int. */
  private static final long BIT_BEYOND_INT_WORDS = 1L << 38;

  private BitSet hppc;
  private java.util.BitSet jre;

  /* */
  @BeforeEach
  public void before() {
    hppc = new BitSet();
    jre = new java.util.BitSet();
  }

  /** Test to string conversion. */
  @Test
  public void testToString() {
    assertEquals(jre.toString(), hppc.toString());

    for (int i : new int[] {1, 10, 20, 5000}) {
      hppc.set(i);
      jre.set(i);
    }
    assertEquals(jre.toString(), hppc.toString());
  }

  /** Test random insertions into the bitset. */
  @Test
  public void testAgainstJREBitSet(Random rnd) throws Exception {
    final int rounds = 100;
    final int bits = 1000;
    final int bitSpace = bits * 10;

    for (int i = 0; i < rounds; i++) {
      for (int bit = 0; bit < bits; bit++) {
        int index = RandomNumbers.randomIntInRange(rnd, 0, bitSpace - 1);
        jre.set(index);
        hppc.set(index);

        assertEquals(jre.length(), hppc.length());
      }

      assertSame(jre, hppc);
      assertIntLookupContainer(jre, hppc.asIntLookupContainer());
      assertLongLookupContainer(jre, hppc.asLongLookupContainer());
    }
  }

  /** */
  @Test
  public void testHashCodeEquals() {
    BitSet bs1 = new BitSet(200);
    BitSet bs2 = new BitSet(64);
    bs1.set(3);
    bs2.set(3);

    assertEquals(bs1, bs2);
    assertEquals(bs1.hashCode(), bs2.hashCode());
  }

  @Test
  public void testGetAndSetAfterClear() {
    hppc = new BitSet(128);
    hppc.clear();
    assertFalse(hppc.getAndSet(0));
    jre.set(0);
    assertSame(jre, hppc);
    assertTrue(hppc.getAndSet(0));
    assertSame(jre, hppc);
  }

  @Test
  public void testGetAndSetLongAfterLength() {
    hppc = new BitSet(128);
    assertEquals(0, hppc.length());
    assertFalse(hppc.getAndSet(64L));
    jre.set(64);
    assertSame(jre, hppc);
    assertTrue(hppc.getAndSet(64L));
    assertSame(jre, hppc);
  }

  @Test
  public void testFlipAndGetAfterClear() {
    hppc = new BitSet(128);
    hppc.clear();
    assertTrue(hppc.flipAndGet(63));
    jre.set(63);
    assertSame(jre, hppc);
    assertFalse(hppc.flipAndGet(63));
    jre.clear(63);
    assertSame(jre, hppc);
  }

  @Test
  public void testFlipAndGetLongAfterLength() {
    hppc = new BitSet(128);
    assertEquals(0, hppc.length());
    assertTrue(hppc.flipAndGet(64L));
    jre.set(64);
    assertSame(jre, hppc);
    assertFalse(hppc.flipAndGet(64L));
    jre.clear(64);
    assertSame(jre, hppc);
  }

  @Test
  public void testGetBeyondIntWordRange() {
    hppc.set(0);

    assertFalse(hppc.get(BIT_BEYOND_INT_WORDS));
    assertFalse(hppc.get(Long.MAX_VALUE));
    assertFalse(hppc.asLongLookupContainer().contains(BIT_BEYOND_INT_WORDS));
    assertFalse(hppc.asLongLookupContainer().contains(Long.MAX_VALUE));
  }

  @Test
  public void testClearBeyondIntWordRange() {
    hppc.set(0);

    hppc.clear(BIT_BEYOND_INT_WORDS);
    hppc.clear(Long.MAX_VALUE);

    assertTrue(hppc.get(0));
  }

  @Test
  public void testClearRangeStartingBeyondIntWordRange() {
    hppc.set(0);

    hppc.clear(BIT_BEYOND_INT_WORDS, BIT_BEYOND_INT_WORDS + 1);

    assertTrue(hppc.get(0));
  }

  @Test
  public void testClearRangeEndingBeyondIntWordRange() {
    hppc.set(0, 200);

    hppc.clear(64, BIT_BEYOND_INT_WORDS);

    assertEquals(64, hppc.cardinality());
    assertEquals(64, hppc.length());
  }

  @Test
  public void testClearRangeEndingBeyondTheSet() {
    hppc.set(0, 200);

    hppc.clear(64, 1000);

    assertEquals(64, hppc.cardinality());
    assertEquals(64, hppc.length());
  }

  @Test
  public void testNextSetBitBeyondIntWordRange() {
    hppc.set(0);

    assertEquals(-1, hppc.nextSetBit(BIT_BEYOND_INT_WORDS));
    assertEquals(-1, hppc.nextSetBit(Long.MAX_VALUE));
  }

  @Test
  public void testGetAndSetAfterEnsureCapacity() {
    hppc.set(0);
    hppc.ensureCapacity(256);
    long[] buffer = hppc.bits;
    assertFalse(hppc.getAndSet(255));
    jre.set(0);
    jre.set(255);
    assertSame(jre, hppc);
    assertTrue(buffer == hppc.bits);
    assertIntLookupContainer(jre, hppc.asIntLookupContainer());
    assertLongLookupContainer(jre, hppc.asLongLookupContainer());
  }

  /** Assert that the two bitsets are identical. */
  private void assertSame(final java.util.BitSet jre, BitSet hppc) {
    // Cardinality and emptiness status.
    assertEquals(jre.cardinality(), hppc.cardinality());
    assertEquals(jre.isEmpty(), hppc.isEmpty());

    // Check bit-by-bit.
    for (int i = 0; i < jre.size() - 1; i++) assertEquals(jre.get(i), hppc.get(i));

    // Check iterator indices.
    int i = jre.nextSetBit(0);
    int j = hppc.nextSetBit(0);
    BitSetIterator k = hppc.iterator();
    while (i >= 0) {
      assertEquals(i, j);
      assertEquals(i, k.nextSetBit());

      i = jre.nextSetBit(i + 1);
      j = hppc.nextSetBit(j + 1);
    }
    assertEquals(-1, k.nextSetBit());
    assertEquals(-1, j);
  }

  private void assertIntLookupContainer(final java.util.BitSet jre, IntLookupContainer ilc) {
    int i, j;

    // Check adapter to IntLookupContainer
    assertEquals(ilc.size(), jre.cardinality());

    i = jre.nextSetBit(0);
    Iterator<IntCursor> ilcCursor = ilc.iterator();
    while (i >= 0) {
      assertTrue(ilcCursor.hasNext());
      IntCursor c = ilcCursor.next();
      assertEquals(i, c.index);
      assertEquals(i, c.value);

      i = jre.nextSetBit(i + 1);
    }
    assertEquals(-1, i);
    assertFalse(ilcCursor.hasNext());
    try {
      ilcCursor.next();
      fail();
    } catch (NoSuchElementException e) {
      // expected.
    }

    // Check toArray()
    int[] setIndexes = ilc.toArray();
    int[] expected = new int[jre.cardinality()];
    for (j = 0, i = jre.nextSetBit(0); i >= 0; i = jre.nextSetBit(i + 1)) {
      expected[j++] = i;
    }
    assertArrayEquals(expected, setIndexes);

    // Test for-each predicates.
    ilc.forEach(
        new IntPredicate() {
          int i = jre.nextSetBit(0);

          public boolean apply(int setBit) {
            assertEquals(i, setBit);
            i = jre.nextSetBit(i + 1);
            return true;
          }
        });

    // Test contains.
    for (i = 0; i < jre.size() + 65; i++) {
      assertEquals(hppc.get(i), ilc.contains(i));
    }

    // IntLookupContainer must return false, not throw, on negative arguments.
    assertFalse(ilc.contains(-1));
    assertFalse(ilc.contains(Integer.MIN_VALUE));
  }

  private void assertLongLookupContainer(final java.util.BitSet jre, LongLookupContainer llc) {
    int i, j;

    // Check adapter to IntLookupContainer
    assertEquals(llc.size(), jre.cardinality());

    i = jre.nextSetBit(0);
    Iterator<LongCursor> llcCursor = llc.iterator();
    while (i >= 0) {
      assertTrue(llcCursor.hasNext());
      LongCursor c = llcCursor.next();
      assertEquals(i, c.index);
      assertEquals(i, c.value);

      i = jre.nextSetBit(i + 1);
    }
    assertEquals(-1, i);
    assertFalse(llcCursor.hasNext());
    try {
      llcCursor.next();
      fail();
    } catch (NoSuchElementException e) {
      // expected.
    }

    // Check toArray()
    long[] setIndexes = llc.toArray();
    long[] expected = new long[jre.cardinality()];
    for (j = 0, i = jre.nextSetBit(0); i >= 0; i = jre.nextSetBit(i + 1)) {
      expected[j++] = i;
    }
    assertArrayEquals(expected, setIndexes);

    // Test for-each predicates.
    llc.forEach(
        new LongPredicate() {
          int i = jre.nextSetBit(0);

          public boolean apply(long setBit) {
            assertEquals(i, setBit);
            i = jre.nextSetBit(i + 1);
            return true;
          }
        });

    // Test contains.
    for (i = 0; i < jre.size() + 65; i++) {
      assertEquals(hppc.get(i), llc.contains(i));
    }

    // LongLookupContainer must return false, not throw, on negative arguments.
    assertFalse(llc.contains(-1));
    assertFalse(llc.contains(Long.MIN_VALUE));
  }
}
