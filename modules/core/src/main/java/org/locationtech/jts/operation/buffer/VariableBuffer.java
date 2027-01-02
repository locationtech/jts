/*
 * Copyright (c) 2019 Martin Davis.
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

import java.util.ArrayList;
import java.util.List;

import org.locationtech.jts.algorithm.Angle;
import org.locationtech.jts.algorithm.Orientation;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateList;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineSegment;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Polygon;

/**
 * Creates a buffer polygon with a varying buffer distance 
 * at each vertex along a line.
 * Vertex distances may be zero.
 * <p>
 * Only single linestrings are supported as input, since buffer widths 
 * are typically specified individually for each line.
 * 
 * @author Martin Davis
 *
 */
public class VariableBuffer {

  private static final int MIN_CAP_SEG_LEN_FACTOR = 4;

  /**
   * Creates a buffer polygon along a line with the buffer distance interpolated
   * between a start distance and an end distance.
   *  
   * @param line the line to buffer
   * @param startDistance the buffer width at the start of the line
   * @param endDistance the buffer width at the end of the line
   * @return the variable-distance buffer polygon
   */
  public static Geometry buffer(Geometry line, double startDistance,
      double endDistance) {
    double[] distance = interpolate((LineString) line,
        startDistance, endDistance);
    VariableBuffer vb = new VariableBuffer(line, distance);
    return vb.getResult();
  }

  /**
   * Creates a buffer polygon along a line with the buffer distance interpolated
   * between a start distance, a middle distance and an end distance.
   * The middle distance is attained at
   * the vertex at or just past the half-length of the line.
   * For smooth buffering of a {@link LinearRing} (or the rings of a {@link Polygon})
   * the start distance and end distance should be equal.
   *  
   * @param line the line to buffer
   * @param startDistance the buffer width at the start of the line
   * @param midDistance the buffer width at the middle vertex of the line
   * @param endDistance the buffer width at the end of the line
   * @return the variable-distance buffer polygon
   */
  public static Geometry buffer(Geometry line, double startDistance,
      double midDistance,
      double endDistance) {
    double[] distance = interpolate((LineString) line,
        startDistance, midDistance, endDistance);
    VariableBuffer vb = new VariableBuffer(line, distance);
    return vb.getResult();
  }

  /**
   * Creates a buffer polygon along a line with the distance specified
   * at each vertex.
   * 
   * @param line the line to buffer
   * @param distance the buffer distance for each vertex of the line
   * @return the variable-distance buffer polygon
   */
  public static Geometry buffer(Geometry line, double[] distance) {
    VariableBuffer vb = new VariableBuffer(line, distance);
    return vb.getResult();
  }

  /**
   * Computes a list of values for the points along a line by
   * interpolating between values for the start and end point.
   * The interpolation is
   * based on the distance of each point along the line
   * relative to the total line length.
   * 
   * @param line the line to interpolate along
   * @param startValue the start value 
   * @param endValue the end value
   * @return the array of interpolated values
   */
  private static double[] interpolate(LineString line, 
      double startValue,
      double endValue) {
    startValue = Math.abs(startValue);
    endValue = Math.abs(endValue);
    double[] values = new double[line.getNumPoints()];
    values[0] = startValue;
    values[values.length - 1] = endValue;

    double totalLen = line.getLength();
    Coordinate[] pts = line.getCoordinates();
    double currLen = 0;
    for (int i = 1; i < values.length - 1; i++) {
      double segLen = pts[i].distance(pts[i - 1]);
      currLen += segLen;
      double lenFrac = currLen / totalLen;
      double delta = lenFrac * (endValue - startValue);
      values[i] = startValue + delta;
    }
    return values;
  }
  
  /**
   * Computes a list of values for the points along a line by
   * interpolating between values for the start, middle and end points.
   * The interpolation is
   * based on the distance of each point along the line
   * relative to the total line length.
   * The middle distance is attained at
   * the vertex at or just past the half-length of the line.
   * 
   * @param line the line to interpolate along
   * @param startValue the start value 
   * @param midValue the start value 
   * @param endValue the end value
   * @return the array of interpolated values
   */
  private static double[] interpolate(LineString line, 
      double startValue,
      double midValue,
      double endValue) 
  {
    startValue = Math.abs(startValue);
    midValue = Math.abs(midValue);
    endValue = Math.abs(endValue);
    
    double[] values = new double[line.getNumPoints()];
    values[0] = startValue;
    values[values.length - 1] = endValue;

    Coordinate[] pts = line.getCoordinates();
    double lineLen = line.getLength();
    int midIndex = indexAtLength(pts, lineLen / 2 );
    
    double delMidStart = midValue - startValue;
    double delEndMid = endValue - midValue;
    
    double lenSM = length(pts, 0, midIndex);
    double currLen = 0;
    for (int i = 1; i <= midIndex; i++) {
      double segLen = pts[i].distance(pts[i - 1]);
      currLen += segLen;
      double lenFrac = currLen / lenSM;
      double val = startValue + lenFrac * delMidStart;
      values[i] = val;
    }
    
    double lenME = length(pts, midIndex, pts.length - 1);
    currLen = 0;
    for (int i = midIndex + 1; i < values.length - 1; i++) {
      double segLen = pts[i].distance(pts[i - 1]);
      currLen += segLen;
      double lenFrac = currLen / lenME;
      double val = midValue + lenFrac * delEndMid;       
      values[i] = val;
    }
    return values;
  }
  
  private static int indexAtLength(Coordinate[] pts, double targetLen) {
    double len  = 0;
    for (int i = 1; i < pts.length; i++) {
      len += pts[i].distance(pts[i-1]);
      if (len > targetLen)
        return i;
    }
    return pts.length - 1;
  }

  private static double length(Coordinate[] pts, int i1, int i2) {
    double len = 0;
    for (int i = i1 + 1; i <= i2; i++) {
      len += pts[i].distance(pts[i-1]);
    }
    return len;
  }

  private LineString line;
  private double[] distance;
  private GeometryFactory geomFactory;
  private int quadrantSegs = BufferParameters.DEFAULT_QUADRANT_SEGMENTS;

  /**
   * Creates a generator for a variable-distance line buffer.
   * 
   * @param line the linestring to buffer
   * @param distance the buffer distance for each vertex of the line
   */
  public VariableBuffer(Geometry line, double[] distance) {
    this.line = (LineString) line;
    this.distance = distance;
    geomFactory = line.getFactory();
    
    if (distance.length != this.line.getNumPoints()) {
      throw new IllegalArgumentException("Number of distances is not equal to number of vertices");
    }
  }

  /**
   * Computes the variable buffer polygon.
   * 
   * @return a buffer polygon
   */
  public Geometry getResult() {
    Coordinate[] pts = line.getCoordinates();
    Geometry result = bufferSegments(pts, distance);
    // A cap rounded to a line can still contribute area. Only collapse
    // shared flat caps if the union retraces an edge at the join.
    double[] widths = null;
    for (int i = 1; i < pts.length - 1; i++) {
      if (distance[i] == 0 || !isFlat(pts[i], distance[i]))
        continue;
      if (widths == null) {
        if (result.isValid())
          return result;
        widths = distance.clone();
      }
      widths[i] = 0;
    }
    return widths == null ? result : bufferSegments(pts, widths);
  }

  private Geometry bufferSegments(Coordinate[] pts, double[] widths) {
    List<Geometry> parts = new ArrayList<Geometry>();
    // construct segment buffers
    for (int i = 1; i < pts.length; i++) {
      double dist0 = widths[i - 1];
      double dist1 = widths[i];
      if (dist0 > 0 || dist1 > 0) {
        Polygon poly = segmentBuffer(pts[i - 1], pts[i], dist0, dist1);
        if (poly != null)
          parts.add(poly);
      }
    }

    GeometryCollection partsGeom = geomFactory
        .createGeometryCollection(GeometryFactory.toGeometryArray(parts));
    Geometry buffer = partsGeom.union();
    
    //-- ensure an empty polygon is returned if needed
    if (buffer.isEmpty()) {
      return geomFactory.createPolygon();
    }
    return buffer;
  }

  private static boolean isFlat(Coordinate p, double r) {
    return (p.y + r == p.y && p.y - r == p.y)
        || (p.x + r == p.x && p.x - r == p.x);
  }

  /**
   * Computes a variable buffer polygon for a single segment,
   * with the given endpoints and buffer distances.
   * The individual segment buffers are unioned
   * to form the final buffer.
   * If one distance is zero, the end cap at that 
   * segment end is the endpoint of the segment.
   * If both distances are zero, no polygon is returned.
   * 
   * @param p0 the segment start point
   * @param p1 the segment end point
   * @param dist0 the buffer distance at the start point
   * @param dist1 the buffer distance at the end point
   * @return the segment buffer, or null if void
   */
  private Polygon segmentBuffer(Coordinate p0, Coordinate p1,
      double dist0, double dist1) {
    /**
     * Skip buffer polygon if both distances are zero
     */
    if (dist0 <= 0 && dist1 <= 0)
      return null;
    
    /**
     * Generation algorithm requires increasing distance, so flip if needed
     */
    if (dist0 > dist1) {
      return segmentBufferOriented(p1, p0, dist1, dist0);
    }
    return segmentBufferOriented(p0, p1, dist0, dist1);
  }   
    
  private Polygon segmentBufferOriented(Coordinate p0, Coordinate p1,
      double dist0, double dist1) {
    //-- Assert: dist0 <= dist1
    
    //-- Construct both tangents before rounding either offset to world coordinates.
    double angle = Angle.angle(p0, p1);
    double alpha = Math.asin((dist1 - dist0) / p0.distance(p1));
    
    //-- If one circle contains the other, only the larger circle contributes.
    if (Double.isNaN(alpha))
      return circle(p1, dist1);
    
    double offset = Math.PI / 2 + alpha;
    LineSegment left = outerTangent(p0, dist0, p1, dist1, angle + offset);
    LineSegment right = outerTangent(p0, dist0, p1, dist1, angle - offset);
    
    CoordinateList coords = new CoordinateList();
    //-- end cap
    addCap(p1, dist1, left.p1, right.p1, angle, offset, coords);
    //-- start cap
    addCap(p0, dist0, right.p0, left.p0, angle + Math.PI, Math.PI - offset, coords);
    
    coords.closeRing();
    //-- A positive radius may round to a single point at both tangents.
    if (coords.size() < 4)
      return null;
    
    Coordinate[] pts = coords.toCoordinateArray();
    Polygon polygon = geomFactory.createPolygon(pts);
//System.out.println(polygon);
    return polygon;
  }

  /**
   * Returns a circular polygon.
   * 
   * @param center the circle center point
   * @param radius the radius 
   * @return a polygon, or null if the radius is 0
   */
  private Polygon circle(Coordinate center, double radius) {
    if (radius <= 0) 
      return null;
    int nPts = 4 * quadrantSegs; 
    Coordinate[] pts = new Coordinate[nPts + 1];
    double angInc = Math.PI / 2 / quadrantSegs;
    for (int i = 0; i < nPts; i++) {
      pts[i] = projectPolar(center, radius, i * angInc);
    }
    pts[pts.length - 1] = pts[0].copy();
    return geomFactory.createPolygon(pts);
  }

  /**
   * Adds a clockwise cap around the point p.
   * <p>
   * The vertices in caps are generated at fixed angles around a point.
   * This allows caps at the same point to share vertices,
   * which reduces artifacts when the segment buffers are merged.
   * 
   * @param p the centre point of the cap
   * @param r the cap radius
   * @param t1 the starting point of the cap
   * @param t2 the ending point of the cap
   * @param axis the outward direction of the cap
   * @param halfAngle the angle from the axis to either tangent radius
   * @param coords the coordinate list to add to
   */
  private void addCap(Coordinate p, double r, Coordinate t1, Coordinate t2,
      double axis, double halfAngle, CoordinateList coords) {
    //-- if radius is zero just copy the vertex
    if (r == 0) {
      coords.add(p.copy(), false);
      return;
    }
    
    // The middle sample rises r * (1 - cos(step)) above the chord
    // joining its neighbours. If rounding can erase this rise, use a
    // coarser common angular grid, including for the tangent endpoints.
    double grid = Math.max(Math.ulp(p.x), Math.ulp(p.y));
    if (r * (1 - Math.cos(capAngle(1))) <= grid) {
      if (isFlat(p, r)) {
        coords.add(t1, false);
        coords.add(t2, false);
        return;
      }
      double step = capAngle(1);
      while (step < Math.PI / 2 && r * (1 - Math.cos(step)) <= grid)
        step *= 2;
      int first = (int) Math.round((axis + halfAngle) / step);
      int last = (int) Math.round((axis - halfAngle) / step);
      for (int i = first; i >= last; i--)
        coords.add(projectPolar(p, r, i * step), false);
      return;
    }
    coords.add(t1, false);
    
    double angStart = Angle.angle(p, t1);
    double angEnd = Angle.angle(p, t2);
    if (angStart < angEnd)
      angStart += 2 * Math.PI;
    
    int indexStart = capAngleIndex(angStart);
    int indexEnd = capAngleIndex(angEnd);
    
    double capSegLen = r * 2 * Math.sin(Math.PI / 4 / quadrantSegs);
    double minSegLen = capSegLen / MIN_CAP_SEG_LEN_FACTOR;
    
    for (int i = indexStart; i >= indexEnd; i--) {
      //-- use negative increment to create points CW
      double ang = capAngle(i);
      Coordinate capPt = projectPolar(p, r, ang);
      
      boolean isCapPointHighQuality = true;
      /**
       * Due to the fixed locations of the cap points, 
       * a start or end cap point might create
       * a "reversed" segment to the next tangent point.
       * This causes an unwanted narrow spike in the buffer curve,
       * which can cause holes in the final buffer polygon.
       * These checks remove these points.
       */
      if (i == indexStart 
          && Orientation.CLOCKWISE != Orientation.index(p, t1, capPt)) {
        isCapPointHighQuality = false;
      }
      else if (i == indexEnd 
          && Orientation.COUNTERCLOCKWISE != Orientation.index(p, t2, capPt)) {
        isCapPointHighQuality = false;
      }

      /**
       * Remove short segments between the cap and the tangent segments.
       */
      if (capPt.distance(t1) < minSegLen) {
        isCapPointHighQuality = false;
      }
      else if (capPt.distance(t2) < minSegLen) {
        isCapPointHighQuality = false;
      }
      
      if (isCapPointHighQuality) {
        coords.add(capPt, false );
      }
    }
    
    coords.add(t2, false);
  }  
  
  /**
   * Computes the actual angle for a cap angle index.
   * 
   * @param index the cap angle index
   * @return the angle
   */
  private double capAngle(int index) {
    double capSegAng = Math.PI / 2 / quadrantSegs;
    return index * capSegAng;
  }

  /**
   * Computes the canonical cap point index for a given angle.
   * The angle is rounded down to the next lower index.
   * <p>
   * In order to reduce the number of points created by overlapping end caps,
   * cap points are generated at the same locations around a circle.
   * The index is the index of the points around the circle, 
   * with 0 being the point at (1,0).
   * The total number of points around the circle is <code>4 * quadrantSegs</code>.
   *  
   * @param ang the angle 
   * @return the index for the angle.
   */
  private int capAngleIndex(double ang) {
    double capSegAng = Math.PI / 2 / quadrantSegs;
    int index = (int) (ang / capSegAng);
    return index;
  }

  /**
   * Computes the two circumference points defining the outer tangent line
   * between two circles.
   */
  private static LineSegment outerTangent(Coordinate c1, double r1,
      Coordinate c2, double r2, double angle) {
    double dx = Math.cos(angle);
    double dy = Math.sin(angle);
    return new LineSegment(c1.x + r1 * dx, c1.y + r1 * dy,
        c2.x + r2 * dx, c2.y + r2 * dy);
  }


  private static Coordinate projectPolar(Coordinate p, double r, double ang) {
    double x = p.getX() + r * snapTrig(Math.cos(ang));
    double y = p.getY() + r * snapTrig(Math.sin(ang));
    return new Coordinate(x, y);
  }
  
  private static final double SNAP_TRIG_TOL = 1e-6;
  
  /**
   * Snap trig values to integer values for better consistency.
   * 
   * @param x the result of a trigonometric function
   * @return x snapped to the integer interval
   */
  private static double snapTrig(double x) {
    if (x > (1 - SNAP_TRIG_TOL)) return 1;
    if (x < (-1 + SNAP_TRIG_TOL)) return -1;
    if (Math.abs(x) < SNAP_TRIG_TOL) return 0;
    return x;
  }
}
