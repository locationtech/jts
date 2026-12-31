package org.locationtech.jts.io.gml2;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.xml.parsers.ParserConfigurationException;

import org.locationtech.jts.geom.CoordinateSequence;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.geom.impl.PackedCoordinateSequenceFactory;
import org.locationtech.jts.io.WKBReader;
import org.xml.sax.SAXException;

import junit.textui.TestRunner;
import test.jts.GeometryTestCase;

public class GMLReaderTest extends GeometryTestCase {
  private static final int DEFAULT_SRID = 9876;
  private static final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), DEFAULT_SRID);
  private static final GeometryFactory packedFactory = new GeometryFactory(PackedCoordinateSequenceFactory.DOUBLE_FACTORY);

  public static void main(String args[]) {
    TestRunner.run(GMLReaderTest.class);
  }

  public GMLReaderTest(String name) { super(name); }

  public void testPoint() {
    checkRead("<gml:Point>"
        + "    <gml:coordinates>45.67,88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)");
  }
  
  public void testPointNoNamespace() {
    checkRead("<Point>"
        + "    <coordinates>45.67,88.56</coordinates>"
        + " </Point>", 
        "POINT (45.67 88.56)");
  }
  
  public void testPointWithCoordSepSpace() {
    checkRead("<gml:Point>"
        + "    <gml:coordinates>45.67, 88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)");
  }

  public void testPointWithCoordSepMultiSpaceAfter() {
    checkRead("<gml:Point>"
        + "    <gml:coordinates>45.67,     88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)");
  }

  public void testPointWithCoordSepMultiSpaceBefore() {
    checkRead("<gml:Point>"
        + "    <gml:coordinates>45.67   ,88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)");
  }

  public void testPointWithCoordSepMultiSpaceBoth() {
    checkRead("<gml:Point>"
        + "    <gml:coordinates>45.67   ,   88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)");
  }

  public void testPointSRIDInt() {
    checkRead("<gml:Point srsName='1234'>"
        + "    <gml:coordinates>45.67,     88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)", 1234);
  }

  public void testPointSRIDHash() {
    checkRead("<gml:Point srsName='some.prefix#4326'>"
        + "    <gml:coordinates>45.67,     88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)",
        4326);
  }

  public void testPointSRIDSlash() {
    checkRead("<gml:Point srsName='http://www.opengis.net/def/crs/EPSG/0/4326'>"
        + "    <gml:coordinates>45.67,     88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)",
        4326);
  }

  public void testPointSRIDColon() {
    checkRead("<gml:Point srsName='urn:ogc:def:crs:EPSG::4326'>"
        + "    <gml:coordinates>45.67,     88.56</gml:coordinates>"
        + " </gml:Point>", 
        "POINT (45.67 88.56)",
        4326);
  }

  public void testLineStringWithCoordSepSpace() {
    checkRead( "<gml:LineString>"
        + "    <gml:coordinates>45.67, 88.56 55.56,89.44</gml:coordinates>"
        + " </gml:LineString >",
        "LINESTRING (45.67 88.56, 55.56 89.44)");
  }

  public void testLineStringWithManySpaces() {
    checkRead( "<gml:LineString>"
        + "    <gml:coordinates>45.67,   88.56    55.56,89.44</gml:coordinates>"
        + " </gml:LineString >",
        "LINESTRING (45.67 88.56, 55.56 89.44)");
  }

  public void testMultiGeometryRoundTrip() {
    checkRoundTrip("GEOMETRYCOLLECTION (POINT (1 2), LINESTRING (0 0, 1 1))");
    checkRoundTrip("GEOMETRYCOLLECTION (POINT (1 2), GEOMETRYCOLLECTION (POINT (3 4)))");
  }

  private void checkRoundTrip(String wkt) {
    checkRead(new GMLWriter().write(read(wkt)), wkt);
  }

  public void testUnsupportedElement() throws Exception {
    checkReadError("<gml:Curve></gml:Curve>", "Unsupported GML element: gml:Curve");
  }

  public void testNestedMultiGeometry() throws Exception {
    assertEquals(1, new GMLReader().read(nest(WKBReader.MAX_DEPTH), geometryFactory).getNumPoints());
    checkReadError(nest(WKBReader.MAX_DEPTH + 1),
        "Geometry nesting depth exceeds maximum of " + WKBReader.MAX_DEPTH);
  }

  public void testSiblingMultiGeometryNotNested() throws Exception {
    StringBuilder gml = new StringBuilder("<gml:MultiGeometry>");
    for (int i = 0; i <= WKBReader.MAX_DEPTH; i++) {
      gml.append(nest(1));
    }
    gml.append("</gml:MultiGeometry>");
    Geometry geom = new GMLReader().read(gml.toString(), geometryFactory);
    assertEquals(WKBReader.MAX_DEPTH + 1, geom.getNumGeometries());
  }

  public void testPointCoord() {
    checkRead("<gml:Point><gml:coord><gml:X>45.67</gml:X><gml:Y>88.56</gml:Y></gml:coord></gml:Point>",
        "POINT (45.67 88.56)");
  }

  public void testCoordinatesInvalidNumber() throws Exception {
    checkReadError("<gml:Point><gml:coordinates>1,abc</gml:coordinates></gml:Point>",
        "Invalid ordinate value: abc");
    checkReadError("<gml:LineString><gml:coordinates>1,2 3x,4</gml:coordinates></gml:LineString>",
        "Invalid ordinate value: 3x");
  }

  public void testCoordInvalidNumber() throws Exception {
    checkReadError("<gml:Point><gml:coord><gml:X>abc</gml:X><gml:Y>2</gml:Y></gml:coord></gml:Point>",
        "Invalid ordinate value: abc");
    checkReadError("<gml:Point><gml:coord><gml:X>1</gml:X><gml:Y>2 3</gml:Y></gml:coord></gml:Point>",
        "Invalid ordinate value: 2 3");
  }

  public void testCoordEmptyOrdinate() throws Exception {
    checkReadError("<gml:Point><gml:coord><gml:X></gml:X><gml:Y>2</gml:Y></gml:coord></gml:Point>",
        "Cannot create an ordinate without text to parse");
    checkReadError("<gml:Point><gml:coord><gml:X>1</gml:X><gml:Y/></gml:coord></gml:Point>",
        "Cannot create an ordinate without text to parse");
  }

  public void testCoordinatesEmptySeparator() throws Exception {
    checkReadError("<gml:Point><gml:coordinates cs=''>1,2</gml:coordinates></gml:Point>",
        "Coordinate separator cannot be empty");
  }

  public void testCoordinatesPackedDimension() throws Exception {
    String gml = "<gml:LineString><gml:coordinates>1,2,3,4,5,6 7,8,9,10,11,12</gml:coordinates></gml:LineString>";
    LineString line = (LineString) new GMLReader().read(gml, packedFactory);
    CoordinateSequence seq = line.getCoordinateSequence();
    assertEquals(6, seq.getDimension());
    assertEquals(6.0, seq.getOrdinate(0, 5));
    assertEquals(12.0, seq.getOrdinate(1, 5));
  }

  public void testCoordinatesDimensionExceedsOrdinates() throws Exception {
    StringBuilder gml = new StringBuilder("<gml:LineString><gml:coordinates>1,2,3,4,5,6,7,8,9,10");
    for (int i = 0; i < 20; i++) {
      gml.append(" 1");
    }
    gml.append("</gml:coordinates></gml:LineString>");
    checkReadError(gml.toString(), "Coordinate dimension exceeds the ordinates provided");
  }

  public void testCoordinatesSeparators() {
    for (String separator : new String[] { "|", "*", "+", "?", "(", "[", "{", "$", "^", "\\", "." }) {
      checkRead("<gml:Point><gml:coordinates decimal=',' cs='" + separator + "'>1,5" + separator + "2</gml:coordinates></gml:Point>",
          "POINT (1.5 2)");
      checkRead("<gml:LineString><gml:coordinates ts='" + separator + "'>1,2" + separator + "3,4</gml:coordinates></gml:LineString>",
          "LINESTRING (1 2, 3 4)");
      checkRead("<gml:Point><gml:coordinates decimal='" + separator + "'>1" + separator + "5,2</gml:coordinates></gml:Point>",
          "POINT (1.5 2)");
    }
  }

  public void testEmptyElement() throws Exception {
    checkReadError("<gml:Point/>", "Cannot create a point without exactly one coordinate");
    checkReadError("<gml:Point><gml:coord/></gml:Point>", "Cannot create a coordinate without atleast one axis");
    checkReadError("<gml:LineString/>",
        "Cannot create a linestring without atleast two coordinates or one coordinate sequence");
    checkReadError("<gml:Polygon/>", "Cannot create a polygon without atleast one linear ring");
    checkReadError("<gml:MultiPoint/>", "Cannot create a multi-point without atleast one point");
    checkReadError("<gml:MultiPoint><gml:pointMember/></gml:MultiPoint>",
        "Geometry Members may only contain one geometry.");
  }

  public void testPointMultipleCoordinates() throws Exception {
    checkReadError("<gml:Point><gml:coordinates>1,2 3,4</gml:coordinates></gml:Point>",
        "Cannot create a point without exactly one coordinate");
  }

  public void testInvalidChildElement() throws Exception {
    String point = "<gml:Point><gml:coordinates>1,2</gml:coordinates></gml:Point>";
    checkReadError("<gml:Point>" + point + "</gml:Point>", "Invalid GML element: gml:Point");
    checkReadError("<gml:Point><gml:coord>" + point + "</gml:coord></gml:Point>", "Invalid GML element: gml:coord");
    checkReadError("<gml:Polygon><gml:outerBoundaryIs>" + point + "</gml:outerBoundaryIs></gml:Polygon>",
        "Invalid GML element: gml:Polygon");
    checkReadError("<gml:MultiLineString><gml:lineStringMember>" + point + "</gml:lineStringMember></gml:MultiLineString>",
        "Invalid GML element: gml:MultiLineString");
  }

  public void testInvalidCoordinateCount() throws Exception {
    checkReadError("<gml:LineString><gml:coordinates>1,2</gml:coordinates></gml:LineString>",
        "Invalid GML element: gml:LineString");
    checkReadError("<gml:LinearRing><gml:coordinates>0,0 1,0 1,1 0,1</gml:coordinates></gml:LinearRing>",
        "Invalid GML element: gml:LinearRing");
  }

  public void testRootNotGeometry() throws Exception {
    checkReadError("<gml:coordinates>1,2</gml:coordinates>", "GML element is not a geometry: gml:coordinates");
    checkReadError("<gml:Box><gml:coordinates>1,2 3,4</gml:coordinates></gml:Box>",
        "GML element is not a geometry: gml:Box");
  }

  private static String nest(int depth) {
    StringBuilder gml = new StringBuilder();
    for (int i = 0; i < depth; i++) {
      gml.append("<gml:MultiGeometry>");
    }
    gml.append("<gml:Point><gml:coordinates>1,2</gml:coordinates></gml:Point>");
    for (int i = 0; i < depth; i++) {
      gml.append("</gml:MultiGeometry>");
    }
    return gml.toString();
  }

  private void checkReadError(String gml, String messageExpected) throws Exception {
    try {
      new GMLReader().read(gml, geometryFactory);
      fail("Expected SAXException");
    } catch (SAXException e) {
      assertEquals(messageExpected, e.getMessage());
    }
  }

  private void checkRead(String gml, String wktExpected) {
    checkRead(gml, wktExpected, DEFAULT_SRID);
  } 
  
  private void checkRead(String gml, String wktExpected, int srid) {
    GMLReader gr = new GMLReader();
    Geometry g = null;
    try {
      g = gr.read(gml, geometryFactory);
    } catch (SAXException | IOException | ParserConfigurationException e) {
      //e.printStackTrace();
      fail(e.getMessage());
    }
    Geometry expected = read(wktExpected);
    checkEqual(expected, g);
    assertEquals("SRID incorrect - ", srid, g.getSRID());
  }

  public void testExternalCoordinatesNotIncluded() throws Exception {
    File coordinates = File.createTempFile("coordinates", ".txt");
    try {
      Files.write(coordinates.toPath(), "5,10".getBytes("UTF-8"));
      String gml = "<!DOCTYPE Point [ <!ENTITY coordinates SYSTEM \"" + coordinates.toURI() + "\"> ]>"
          + "<gml:Point><gml:coordinates>&coordinates;</gml:coordinates></gml:Point>";
      try {
        new GMLReader().read(gml, null);
        fail("external coordinates should not be included");
      }
      catch (SAXException expected) {
      }
    }
    finally {
      coordinates.delete();
    }
  }

  public void testDoctypeIsRejected() throws Exception {
    String gml = "<?xml version=\"1.0\"?>\n<!DOCTYPE foo>\n"
        + "<gml:Point><gml:coordinates>5,10</gml:coordinates></gml:Point>";
    try {
      new GMLReader().read(gml, null);
      fail("expected a DOCTYPE to be rejected");
    }
    catch (Exception e) {
    }
  }
}
