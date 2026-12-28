/*
 * Copyright (c) 2026 Andrea Aime.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.noding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.locationtech.jts.algorithm.RobustLineIntersector;
import org.locationtech.jts.geom.Coordinate;

import junit.framework.TestCase;
import junit.textui.TestRunner;

public class MCIndexNoderTest extends TestCase {

  public static void main(String args[]) {
    TestRunner.run(MCIndexNoderTest.class);
  }

  public MCIndexNoderTest(String name) { super(name); }

  public void testIntersectionsSmall() {
    checkGridIntersections(3);
  }

  public void testIntersectionsLarge() {
    checkGridIntersections(40);
  }

  public void testStopsWhenDoneSmall() {
    checkPairs(3, 1, 1);
  }

  public void testStopsWhenDoneLarge() {
    checkPairs(40, 1, 1);
  }

  public void testPairsComparedOnceSmall() {
    checkPairs(3, Integer.MAX_VALUE, 9);
  }

  public void testPairsComparedOnceLarge() {
    checkPairs(40, Integer.MAX_VALUE, 1600);
  }

  @SuppressWarnings("unchecked")
  private void checkGridIntersections(int size) {
    List<Coordinate> expected = new ArrayList<Coordinate>();
    for (int x = 0; x < size; x++) {
      for (int y = 0; y < size; y++) {
        expected.add(new Coordinate(x, y));
      }
    }
    NodingIntersectionFinder finder
      = NodingIntersectionFinder.createAllIntersectionsFinder(new RobustLineIntersector());
    new MCIndexNoder(finder).computeNodes(grid(size));

    List<Coordinate> actual = new ArrayList<Coordinate>(finder.getIntersections());
    Collections.sort(actual);
    assertEquals(expected, actual);
  }

  private void checkPairs(int size, int maxPairs, int expected) {
    PairCounter counter = new PairCounter(maxPairs);
    new MCIndexNoder(counter).computeNodes(grid(size));
    assertEquals(expected, counter.numPairs);
  }

  /**
   * Creates horizontal lines followed by vertical lines, which cross at integer points.
   */
  private static List<SegmentString> grid(int size) {
    List<SegmentString> lines = new ArrayList<SegmentString>();
    for (int y = 0; y < size; y++) {
      lines.add(line(-0.5, y, size, y));
    }
    for (int x = 0; x < size; x++) {
      lines.add(line(x, -0.5, x, size));
    }
    return lines;
  }

  private static SegmentString line(double x0, double y0, double x1, double y1) {
    Coordinate[] pts = { new Coordinate(x0, y0), new Coordinate(x1, y1) };
    return new BasicSegmentString(pts, null);
  }

  private static class PairCounter implements SegmentIntersector {
    private final int maxPairs;
    int numPairs = 0;

    PairCounter(int maxPairs) {
      this.maxPairs = maxPairs;
    }

    @Override
    public void processIntersections(SegmentString e0, int segIndex0, SegmentString e1, int segIndex1) {
      numPairs++;
    }

    @Override
    public boolean isDone() {
      return numPairs >= maxPairs;
    }
  }
}
