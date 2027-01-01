/*
 * Copyright (c) 2016 Vivid Solutions.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.operation.valid;

import java.util.ArrayList;
import java.util.List;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.util.GeometricShapeFactory;

import junit.textui.TestRunner;
import test.jts.GeometryTestCase;

/**
 * @version 1.7
 */
public class IsValidTest extends GeometryTestCase {

  private PrecisionModel precisionModel = new PrecisionModel();
  private GeometryFactory geometryFactory = new GeometryFactory(precisionModel, 0);
  private GeometricShapeFactory shapeFactory = new GeometricShapeFactory(geometryFactory);
  WKTReader reader = new WKTReader(geometryFactory);

  public static void main(String args[]) {
    TestRunner.run(IsValidTest.class);
  }

  public IsValidTest(String name) { super(name); }

  public void testInvalidCoordinate() throws Exception
  {
    Coordinate badCoord = new Coordinate(1.0, Double.NaN);
    Coordinate[] pts = { new Coordinate(0.0, 0.0), badCoord };
    Geometry line = geometryFactory.createLineString(pts);
    IsValidOp isValidOp = new IsValidOp(line);
    boolean valid = isValidOp.isValid();
    TopologyValidationError err = isValidOp.getValidationError();
    Coordinate errCoord = err.getCoordinate();

    assertEquals(TopologyValidationError.INVALID_COORDINATE, err.getErrorType());
    assertTrue(Double.isNaN(errCoord.y));
    assertEquals(false, valid);
  }

  public void testZeroAreaPolygon() {
    checkInvalid( "POLYGON((0 0, 0 0, 0 0, 0 0, 0 0))");
  }

  public void testValidSimplePolygon() {
    checkValid( "POLYGON ((10 89, 90 89, 90 10, 10 10, 10 89))");
  }

  public void testInvalidSimplePolygonRingSelfIntersection() {
    checkInvalid( TopologyValidationError.SELF_INTERSECTION,
        "POLYGON ((10 90, 90 10, 90 90, 10 10, 10 90))");
  }

  public void testInvalidPolygonInverted() {
    checkInvalid( TopologyValidationError.RING_SELF_INTERSECTION,
        "POLYGON ((70 250, 40 500, 100 400, 70 250, 80 350, 60 350, 70 250))");
  }

  public void testInvalidPolygonSelfCrossing() {
    checkInvalid( TopologyValidationError.SELF_INTERSECTION,
        "POLYGON ((70 250, 70 500, 80 400, 40 400, 70 250))");
  }

  public void testSimplePolygonHole() {
    checkValid(
          "POLYGON ((10 90, 90 90, 90 10, 10 10, 10 90), (60 20, 20 70, 90 90, 60 20))");
  }

  public void testPolygonTouchingHoleAtVertex() {
    checkValid(
          "POLYGON ((240 260, 40 260, 40 80, 240 80, 240 260), (140 180, 40 260, 140 240, 140 180))");
  }

  public void testPolygonMultipleHolesTouchAtSamePoint() {
    checkValid(
          "POLYGON ((10 90, 90 90, 90 10, 10 10, 10 90), (40 80, 60 80, 50 50, 40 80), (20 60, 20 40, 50 50, 20 60), (40 20, 60 20, 50 50, 40 20))");
  }

  public void testPolygonHoleOutsideShellAllTouch() {
    checkInvalid(TopologyValidationError.HOLE_OUTSIDE_SHELL,
          "POLYGON ((10 10, 30 10, 30 50, 70 50, 70 10, 90 10, 90 90, 10 90, 10 10), (50 50, 30 10, 70 10, 50 50))");
  }

  public void testPolygonHoleOutsideShellDoubleTouch() {
    checkInvalid(TopologyValidationError.HOLE_OUTSIDE_SHELL,
          "POLYGON ((10 90, 90 90, 90 10, 10 10, 10 90), (20 80, 80 80, 80 20, 20 20, 20 80), (90 70, 150 50, 90 20, 110 40, 90 70))");
  }

  public void testPolygonNestedHolesAllTouch() {
    checkInvalid(TopologyValidationError.NESTED_HOLES,
          "POLYGON ((10 90, 90 90, 90 10, 10 10, 10 90), (20 80, 80 80, 80 20, 20 20, 20 80), (50 80, 80 50, 50 20, 20 50, 50 80))");
  }

  public void testInvalidPolygonHoleProperIntersection() {
    checkInvalid( TopologyValidationError.SELF_INTERSECTION, 
        "POLYGON ((10 90, 50 50, 10 10, 10 90), (20 50, 60 70, 60 30, 20 50))");
  }

  public void testInvalidPolygonDisconnectedInterior() {
    checkInvalid( TopologyValidationError.DISCONNECTED_INTERIOR,
          "POLYGON ((10 90, 90 90, 90 10, 10 10, 10 90), (20 80, 30 80, 20 20, 20 80), (80 30, 20 20, 80 20, 80 30), (80 80, 30 80, 80 30, 80 80))");
  }

  public void testValidMultiPolygonTouchAtVertices() {
    checkValid(
          "MULTIPOLYGON (((10 10, 10 90, 90 90, 90 10, 80 80, 50 20, 20 80, 10 10)), ((90 10, 10 10, 50 20, 90 10)))");
  }

  public void testInvalidMultiPolygonHoleOverlapCrossing() {
    checkInvalid( TopologyValidationError.SELF_INTERSECTION,
        "MULTIPOLYGON (((20 380, 420 380, 420 20, 20 20, 20 380), (220 340, 180 240, 60 200, 140 100, 340 60, 300 240, 220 340)), ((60 200, 340 60, 220 340, 60 200)))");
  }

  public void testValidMultiPolygonTouchAtVerticesSegments() {
    checkValid(
          "MULTIPOLYGON (((60 40, 90 10, 90 90, 10 90, 10 10, 40 40, 60 40)), ((50 40, 20 20, 80 20, 50 40)))");
  }

  public void testInvalidMultiPolygonNestedAllTouchAtVertices() {
    checkInvalid( TopologyValidationError.NESTED_SHELLS,
          "MULTIPOLYGON (((10 10, 20 30, 10 90, 90 90, 80 30, 90 10, 50 20, 10 10)), ((80 30, 20 30, 50 20, 80 30)))");
  }

  public void testValidMultiPolygonHoleTouchVertices()  {
    checkValid(
          "MULTIPOLYGON (((20 380, 420 380, 420 20, 20 20, 20 380), (220 340, 80 320, 60 200, 140 100, 340 60, 300 240, 220 340)), ((60 200, 340 60, 220 340, 60 200)))");
  }
  
  public void testLineString() {
    checkInvalid( "LINESTRING(0 0, 0 0)");
  }
  
  public void testLinearRingTriangle() {
    checkValid( "LINEARRING (100 100, 150 200, 200 100, 100 100)");
  }

  public void testLinearRingSelfCrossing() {
    checkInvalid( TopologyValidationError.RING_SELF_INTERSECTION,
          "LINEARRING (150 100, 300 300, 100 300, 350 100, 150 100)");
  }

  public void testLinearRingSelfCrossing2() {
    checkInvalid( TopologyValidationError.RING_SELF_INTERSECTION,
          "LINEARRING (0 0, 100 100, 100 0, 0 100, 0 0)");
  }

  /**
   * The bottom edge is crossed twice.
   * The crossing reported must be the one found using the index.
   */
  public void testInvalidPolygonTwoCrossingsLocation() {
    Geometry geom = read("POLYGON ((0 0, 100 0, 100 50, 95 10, 90 50, 85 -10, 80 50, 75 10, 70 50, 65 10, 60 50, 55 10, 50 50, 45 10, 40 50, 35 10, 30 50, 25 -10, 20 50, 15 10, 10 50, 0 50, 0 0))");
    TopologyValidationError err = new IsValidOp(geom).getValidationError();
    assertEquals( TopologyValidationError.SELF_INTERSECTION, err.getErrorType() );
    checkEqualXY( new Coordinate(24.1667, 0), err.getCoordinate(), 0.0001);
  }

  /**
   * A hole touches the shell at (0 2) and (0 8).
   * The touch reported must be the one found using the index.
   */
  public void testInvalidPolygonTwoTouchesLocation() {
    Geometry geom = read("POLYGON ((0 0, 0 10, 10 10, 10 0, 0 0), (5 5, 5 3, 3 2, 0 2, 1 5, 0 8, 3 7, 5 7, 5 5), (9 5, 8 3, 7 4, 4 3, 4 7, 6 9, 10 8, 9 5))");
    TopologyValidationError err = new IsValidOp(geom).getValidationError();
    assertEquals( TopologyValidationError.DISCONNECTED_INTERIOR, err.getErrorType() );
    checkEqualXY( new Coordinate(0, 2), err.getCoordinate());
  }

  /**
   * Tests that repeated points at nodes are handled correctly.
   * 
   * See https://github.com/locationtech/jts/issues/843
   */
  public void testPolygonHoleWithRepeatedShellPointTouch() {
    checkValid( "POLYGON ((90 10, 10 10, 50 90, 50 90, 90 10), (50 90, 60 30, 40 30, 50 90))");
  }
  
  public void testPolygonHoleWithRepeatedShellPointTouchMultiple() {
    checkValid( "POLYGON ((90 10, 10 10, 50 90, 50 90, 50 90, 50 90, 90 10), (50 90, 60 30, 40 30, 50 90))");
  }
  
  public void testPolygonHoleWithRepeatedTouchEndPoint() {
    checkValid( "POLYGON ((90 10, 10 10, 50 90, 90 10, 90 10), (90 10, 40 30, 60 50, 90 10))");
  }
  
  public void testPolygonHoleWithRepeatedHolePointTouch() {
    checkValid( "POLYGON ((50 90, 10 10, 90 10, 50 90), (50 90, 50 90, 60 40, 60 40, 40 40, 50 90))");
  }

  public void testPolygonHolesInConcaveShell() {
    checkValid( "POLYGON ((10 10, 10 90, 40 90, 40 30, 60 30, 60 90, 90 90, 90 10, 10 10), (15 70, 25 70, 25 80, 15 80, 15 70), (70 50, 80 50, 80 60, 70 60, 70 50), (45 15, 55 15, 55 25, 45 25, 45 15), (40 50, 30 45, 30 55, 40 50))");
  }

  public void testPolygonHoleOutsideShellInConcavity() {
    checkInvalid(TopologyValidationError.HOLE_OUTSIDE_SHELL,
        "POLYGON ((10 10, 10 90, 40 90, 40 30, 60 30, 60 90, 90 90, 90 10, 10 10), (45 60, 55 60, 55 80, 45 80, 45 60))");
  }

  public void testPolygonHoleOutsideShellInConcavityTouch() {
    checkInvalid(TopologyValidationError.HOLE_OUTSIDE_SHELL,
        "POLYGON ((10 10, 10 90, 40 90, 40 30, 60 30, 60 90, 90 90, 90 10, 10 10), (15 70, 25 70, 25 80, 15 80, 15 70), (70 50, 80 50, 80 60, 70 60, 70 50), (40 50, 50 45, 50 55, 40 50))");
  }
  
  //=============================================
  
  private void checkValid(String wkt) {
    checkValid(true, wkt);
  }
 
  
  private void checkValid(boolean isExpectedValid, String wkt) {
    Geometry geom = read(wkt);
    boolean isValid = geom.isValid();
    assertEquals( isExpectedValid, isValid );
    // force the indexed hole check to also run
    Geometry withExtraHoles = withExtraHoles(geom);
    if (withExtraHoles != null)
      assertEquals( isExpectedValid, withExtraHoles.isValid() );
  }

  private void checkInvalid(String wkt) {
    checkValid(false, wkt);
  }
  
  private void checkInvalid(int exepctedErrType, String wkt) {
    Geometry geom = read(wkt);
    IsValidOp validOp = new IsValidOp(geom);
    TopologyValidationError err = validOp.getValidationError();
    assertEquals( exepctedErrType, err.getErrorType() );
    // force the indexed hole check to also run
    Geometry withExtraHoles = withExtraHoles(geom);
    if (withExtraHoles != null)
      assertEquals( exepctedErrType, new IsValidOp(withExtraHoles).getValidationError().getErrorType() );
  }
  
  private Geometry withExtraHoles(Geometry geom) {
    //-- add enough tiny holes in the middle of the geometry to trigger the indexed hole check
    if (! (geom instanceof Polygon) || ((Polygon) geom).getNumInteriorRing() == 0)
      return null;
    Polygon poly = (Polygon) geom;
    Point center = poly.getInteriorPoint();
    double size = center.distance(poly.getBoundary()) / 1e6;
    List<LinearRing> holes = new ArrayList<>();
    for (int i = 0; i < poly.getNumInteriorRing(); i++)
      holes.add(poly.getInteriorRingN(i));
    shapeFactory.setSize(size);
    for (int i = 0; i < 100; i++) {
      shapeFactory.setCentre(new Coordinate(center.getX() + (2 * i - 100) * size, center.getY()));
      holes.add(shapeFactory.createCircle().getExteriorRing());
    }
    return geometryFactory.createPolygon(poly.getExteriorRing(), GeometryFactory.toLinearRingArray(holes));
  }
}
