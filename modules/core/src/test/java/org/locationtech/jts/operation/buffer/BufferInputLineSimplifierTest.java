/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.operation.buffer;

import junit.framework.TestCase;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.WKTReader;

/** Tests endpoint preservation in buffer input simplification. */
public class BufferInputLineSimplifierTest extends TestCase {

  private final WKTReader reader = new WKTReader();

  public void testBufferDoesNotCreateHole() throws Exception {
    checkBuffer("LINESTRING (56 -70, 97 -19, 127 -49, 127 -50)", 0.01);
  }

  public void testBufferDoesNotCreateHoleWithSmallerSimplifyFactor() throws Exception {
    checkBuffer("LINESTRING (56 -70, 97 -19, 127 -49.9, 127 -50)", 0.001);
  }

  private void checkBuffer(String wkt, double simplifyFactor) throws Exception {
    Geometry line = reader.read(wkt);
    BufferParameters parameters = new BufferParameters();
    parameters.setSimplifyFactor(simplifyFactor);
    checkNoHoles(line, parameters);
    checkNoHoles(line.reverse(), parameters);
  }

  private void checkNoHoles(Geometry line, BufferParameters parameters) {
    Geometry result = BufferOp.bufferOp(line, 100, parameters);
    assertTrue(result instanceof Polygon);
    assertTrue(result.isValid());
    assertEquals(0, ((Polygon) result).getNumInteriorRing());
    assertTrue(result.covers(line));
  }

  public void testOpenLineEndSegmentsPreserved() throws Exception {
    Geometry line = reader.read("LINESTRING (56 -70, 97 -19, 127 -49, 127 -50)");
    checkEndSegments(line.getCoordinates(), 1);
    checkEndSegments(line.getCoordinates(), -1);
    checkEndSegments(line.reverse().getCoordinates(), 1);
    checkEndSegments(line.reverse().getCoordinates(), -1);
  }

  private void checkEndSegments(Coordinate[] input, double tolerance) {
    Coordinate[] result = BufferInputLineSimplifier.simplify(input, tolerance);
    assertTrue(result.length >= 2);
    assertTrue(input[0].equals2D(result[0]));
    assertTrue(input[1].equals2D(result[1]));
    assertTrue(input[input.length - 2].equals2D(result[result.length - 2]));
    assertTrue(input[input.length - 1].equals2D(result[result.length - 1]));
  }

  public void testShortLinesPreserved() {
    Coordinate[][] lines = {
      {},
      { new Coordinate(0, 0) },
      { new Coordinate(0, 0), new Coordinate(1, 0) },
      { new Coordinate(0, 0), new Coordinate(1, -0.1), new Coordinate(2, 0) }
    };
    for (Coordinate[] input : lines) {
      Coordinate[] result = BufferInputLineSimplifier.simplify(input, 1);
      assertEquals(input.length, result.length);
      for (int i = 0; i < input.length; i++) {
        assertTrue(input[i].equals2D(result[i]));
      }
    }
  }

  public void testOpenLineInteriorStillSimplified() throws Exception {
    Coordinate[] input = reader.read("LINESTRING (0 0, 1 0, 2 -0.1, 3 0, 4 0)").getCoordinates();
    Coordinate[] result = BufferInputLineSimplifier.simplify(input, 0.2);
    assertEquals(4, result.length);
    assertTrue(input[1].equals2D(result[1]));
    assertTrue(input[3].equals2D(result[2]));
    checkEndSegments(input, 0.2);
  }

  public void testRingEndSegmentsCanStillBeSimplified() throws Exception {
    Coordinate[] input = reader.read(
        "LINEARRING (0 0, 5 -0.1, 10 0, 10 10, 0 10, -0.1 5, 0 0)").getCoordinates();
    Coordinate[] result = BufferInputLineSimplifier.simplify(input, 0.2);
    assertEquals(5, result.length);
    assertTrue(result[0].equals2D(result[result.length - 1]));
    assertTrue(new Coordinate(10, 0).equals2D(result[1]));
    assertTrue(new Coordinate(0, 10).equals2D(result[result.length - 2]));
  }
}
