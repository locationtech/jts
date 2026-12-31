package org.locationtech.jts.io.gml2;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.xml.parsers.ParserConfigurationException;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.WKBReader;
import org.xml.sax.SAXException;

import junit.textui.TestRunner;
import test.jts.GeometryTestCase;

public class GMLReaderTest extends GeometryTestCase {
  private static final int DEFAULT_SRID = 9876;
  private static final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), DEFAULT_SRID);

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
