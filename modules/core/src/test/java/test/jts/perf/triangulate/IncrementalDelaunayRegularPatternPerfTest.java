/*
 * Copyright (c) 2026 Vadim Lazuk.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package test.jts.perf.triangulate;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.triangulate.IncrementalDelaunayTriangulator;
import org.locationtech.jts.triangulate.quadedge.LastFoundQuadEdgeLocator;
import org.locationtech.jts.triangulate.quadedge.QuadEdgeSubdivision;
import org.locationtech.jts.triangulate.quadedge.Vertex;
import org.locationtech.jts.util.Stopwatch;

/**
 * Perf test for incremental Delaunay insertion on a regular pattern
 * (see issue #1246). Regular patterns cause many inserted vertices to lie
 * exactly on existing edges, which makes the subdivision edge
 * deletion path a hot operation.
 *
 * Run manually: java -cp ... test.jts.perf.triangulate.IncrementalDelaunayRegularPatternPerfTest
 */
public class IncrementalDelaunayRegularPatternPerfTest
{
  public static void main(String args[]) {
    IncrementalDelaunayRegularPatternPerfTest test = new IncrementalDelaunayRegularPatternPerfTest();
    test.run();
  }

  private static final double GAP = 40_000_000d;
  private static final double RADIUS_NEAR = 10_000_000d;
  private static final double RADIUS_FAR = 11_000_000d;
  private static final int SIDES = 8;

  public void run()
  {
    run(100);
    run(300);
  }

  public void run(int gridSide)
  {
    List<Vertex> vertices = createGridVertices(gridSide);
    Envelope env = new Envelope();
    for (Vertex v : vertices) {
      env.expandToInclude(v.getCoordinate());
    }
    QuadEdgeSubdivision subdiv = new QuadEdgeSubdivision(env, 20);
    subdiv.setLocator(new LastFoundQuadEdgeLocator(subdiv));
    IncrementalDelaunayTriangulator triangulator = new IncrementalDelaunayTriangulator(subdiv);

    System.out.println("Regular pattern - grid side: " + gridSide
        + "  # vertices: " + vertices.size());
    Stopwatch sw = new Stopwatch();
    triangulator.insertSites(vertices);
    System.out.println("  --  Time: " + sw.getTimeString()
        + "  # edges: " + subdiv.getEdges().size());
  }

  private List<Vertex> createGridVertices(int gridSide)
  {
    LinkedHashSet<Coordinate> coordSet = new LinkedHashSet<>();
    for (int i = 0; i < gridSide; i++) {
      for (int j = 0; j < gridSide; j++) {
        double x = i * GAP;
        double y = j * GAP;
        double radius = ((i + j) % 7 == 0) ? RADIUS_NEAR : RADIUS_FAR;
        for (int k = 0; k < SIDES; k++) {
          double ang = Math.toRadians(k * (360.0 / SIDES));
          coordSet.add(new Coordinate(x + radius * Math.cos(ang),
              y + radius * Math.sin(ang)));
        }
      }
    }
    List<Vertex> vertices = new ArrayList<>();
    for (Coordinate c : coordSet) {
      vertices.add(new Vertex(c.x, c.y));
    }
    return vertices;
  }
}
