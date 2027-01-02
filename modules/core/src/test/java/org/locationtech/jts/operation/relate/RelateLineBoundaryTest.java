/*
 * Copyright (c) 2026 Velpula Ganga Vardhan.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.operation.relate;

import org.locationtech.jts.algorithm.BoundaryNodeRule;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.IntersectionMatrix;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.locationtech.jts.operation.relateng.RelateNG;
import org.locationtech.jts.operation.relateng.RelatePredicate;

import test.jts.GeometryTestCase;

/**
 * Tests proper line crossings which round to boundary nodes.
 */
public class RelateLineBoundaryTest extends GeometryTestCase {

  public RelateLineBoundaryTest(String name) {
    super(name);
  }

  public void testSharedEndpointJTS1237() throws ParseException {
    // Original EWKB from GEOS #1530. Rounding the input can remove the crossing.
    WKBReader reader = new WKBReader();
    Geometry a = reader.read(WKBReader.hexToBytes(
        "0102000020A2100000030000005163B45884333540352259FDE66A5140"
        + "6043FEC3BA333540C0BFF081E66A5140831D215B88333540107B41F4E66A5140"));
    Geometry b = reader.read(WKBReader.hexToBytes(
        "0102000020A210000002000000685E205B88333540B7363CF4E66A5140"
        + "831D215B88333540107B41F4E66A5140"));
    checkOrders(a, b, "0F1F00102");
    Geometry multi = a.getFactory().createMultiLineString(new LineString[] {
        (LineString) a,
        (LineString) read("LINESTRING (-2 -2, -1 -1)") });
    checkOrders(multi, b, "0F1F00102");
    checkRule(a, b, BoundaryNodeRule.ENDPOINT_BOUNDARY_RULE, "0F1F00102");
    checkRule(a, b, BoundaryNodeRule.MONOVALENT_ENDPOINT_BOUNDARY_RULE, "0F1F00102");
    checkRule(a, b, BoundaryNodeRule.MULTIVALENT_ENDPOINT_BOUNDARY_RULE, "0F1FFF1F2");
  }

  public void testProperCrossingNearSharedEndpoint() {
    // At x = 1 the crossing is 1/6 ULP above the shared endpoint.
    checkOrders(read("LINESTRING (0.5 0.5000000000000001, 1.25 1.25, 1 1)"),
        read("LINESTRING (1 2, 1 1)"), "0F1F00102");
  }

  public void testCrossingAtActualBoundary() {
    // Each crossing segment passes through a boundary point of another component.
    checkOrders(read("MULTILINESTRING ((-1 0, 1 0), (0 0, 1 1))"),
        read("MULTILINESTRING ((0 -1, 0 1), (0 0, -1 -1))"), "FF1F00102");
  }

  public void testSingleSnappedEndpointJTS270() {
    checkOrders(read("LINESTRING (0 0, -10 0.0000000000000012)"),
        read("LINESTRING (-9.999143275740073 -0.1308959557133398, -10 0.0000000000001054)"),
        "FF10F0102");
  }

  public void testEndpointOnly() {
    checkOrders(read("LINESTRING (0 0, 1 1, 2 0)"), read("LINESTRING (2 0, 3 1)"), "FF1F00102");
  }

  private void checkRule(Geometry a, Geometry b, BoundaryNodeRule rule, String expected) {
    assertEquals(expected, RelateOp.relate(a, b, rule).toString());
    assertEquals(expected, RelateNG.relate(a, b, rule).toString());
  }

  private void checkOrders(Geometry a, Geometry b, String expected) {
    String transpose = new IntersectionMatrix(expected).transpose().toString();
    for (Geometry x : new Geometry[] { a, a.reverse() }) {
      for (Geometry y : new Geometry[] { b, b.reverse() }) {
        checkPair(x, y, expected);
        checkPair(y, x, transpose);
      }
    }
  }

  private void checkPair(Geometry a, Geometry b, String expected) {
    checkRule(a, b, BoundaryNodeRule.MOD2_BOUNDARY_RULE, expected);
    IntersectionMatrix im = new IntersectionMatrix(expected);
    assertEquals(expected, a.relate(b).toString());
    assertEquals(im.isIntersects(), a.intersects(b));
    assertEquals(im.isCrosses(1, 1), a.crosses(b));
    assertEquals(im.isTouches(1, 1), a.touches(b));
    assertEquals(im.isIntersects(), RelateNG.relate(a, b, RelatePredicate.intersects()));
    assertEquals(im.isCrosses(1, 1), RelateNG.relate(a, b, RelatePredicate.crosses()));
    assertEquals(im.isTouches(1, 1), RelateNG.relate(a, b, RelatePredicate.touches()));
    assertEquals(im.isCrosses(1, 1), RelateNG.prepare(a).evaluate(b, RelatePredicate.crosses()));
  }
}
