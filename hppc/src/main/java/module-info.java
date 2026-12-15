/*
 * HPPC
 *
 * Copyright (C) 2010-2026 Carrot Search s.c. and contributors
 * All rights reserved.
 *
 * Refer to the full license file "LICENSE.txt":
 * https://github.com/carrotsearch/hppc/blob/master/LICENSE.txt
 */
module com.carrotsearch.hppc {
  requires java.logging;
  requires static jdk.management;

  exports com.carrotsearch.hppc;
  exports com.carrotsearch.hppc.cursors;
  exports com.carrotsearch.hppc.procedures;
  exports com.carrotsearch.hppc.comparators;
  exports com.carrotsearch.hppc.predicates;
  exports com.carrotsearch.hppc.sorting;
  exports com.carrotsearch.hppc.internals;
}
