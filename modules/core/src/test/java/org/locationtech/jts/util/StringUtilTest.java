/*
 * Copyright (c) 2026 Jody Garnett.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.util;

import java.util.Arrays;

import junit.framework.TestCase;

public class StringUtilTest extends TestCase {

  public void testSplit() {
    checkSplit("a,b", ",", "a", "b");
    checkSplit(",a,,b,", ",", "", "a", "", "b");
    checkSplit("a--b-c", "--", "a", "b-c");
    checkSplit("a", ",", "a");
    checkSplit("", ",");
  }

  public void testSplitEmptySeparator() {
    try {
      StringUtil.split("a,b", "");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Separator cannot be empty", e.getMessage());
    }
  }

  private static void checkSplit(String s, String separator, String... expected) {
    assertEquals(Arrays.asList(expected), Arrays.asList(StringUtil.split(s, separator)));
  }
}
