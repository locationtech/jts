/*
 * Copyright (c) 2024 Martin Davis.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.operation.relateng;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.locationtech.jts.algorithm.BoundaryNodeRule;
import org.locationtech.jts.algorithm.LineIntersector;
import org.locationtech.jts.algorithm.PointLocation;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;

/**
 * Determines the boundary points of a linear geometry,
 * using a {@link BoundaryNodeRule}.
 * 
 * @author mdavis
 *
 */
class LinearBoundary {
  
  private Map<Coordinate, Integer> vertexDegree = new HashMap<Coordinate, Integer>();
  private boolean hasBoundary;
  private BoundaryNodeRule boundaryNodeRule;
  
  public LinearBoundary(List<LineString> lines, BoundaryNodeRule bnRule) {
    //assert: dim(geom) == 1
    this.boundaryNodeRule = bnRule;
    vertexDegree = computeBoundaryPoints(lines);
    hasBoundary = checkBoundary(vertexDegree);
  }

  private boolean checkBoundary(Map<Coordinate, Integer> vertexDegree) {
    for (int degree : vertexDegree.values()) {
      if (boundaryNodeRule.isInBoundary(degree)) {
        return true;
      }
    }
    return false;
  }

  public boolean hasBoundary() {
    return hasBoundary;
  }
  
  /**
   * Tests the other endpoints against both segments, since a proper crossing
   * may coincide with a boundary point of another component.
   */
  boolean isCrossingOnBoundary(LineIntersector li) {
    for (Coordinate p : vertexDegree.keySet()) {
      if (li.isIntersection(p)) continue;
      if (PointLocation.isOnSegment(p, li.getEndpoint(0, 0), li.getEndpoint(0, 1))
          && PointLocation.isOnSegment(p, li.getEndpoint(1, 0), li.getEndpoint(1, 1))
          && isBoundary(p))
        return true;
    }
    return false;
  }

  public boolean isBoundary(Coordinate pt) {
    if (! vertexDegree.containsKey(pt))
      return false;
    int degree = vertexDegree.get(pt);
    return boundaryNodeRule.isInBoundary(degree);
  }
  
  private static Map<Coordinate, Integer> computeBoundaryPoints(List<LineString> lines) {
    Map<Coordinate, Integer> vertexDegree = new HashMap<Coordinate, Integer>();
    for (LineString line : lines) {
      if (line.isEmpty())
        continue;
      addEndpoint(line.getCoordinateN(0), vertexDegree);
      addEndpoint(line.getCoordinateN(line.getNumPoints() - 1), vertexDegree);
    }
    return vertexDegree;
  }

  private static void addEndpoint(Coordinate p, Map<Coordinate, Integer> degree) {
    int dim = 0;
    if (degree.containsKey(p)) {
      dim = degree.get(p);
    }
    dim++;
    degree.put(p, dim);
  }

}
