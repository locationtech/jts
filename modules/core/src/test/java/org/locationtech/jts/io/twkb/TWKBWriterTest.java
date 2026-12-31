/*
 * Copyright (c) 2018 James Hughes
 * Copyright (c) 2019 Gabriel Roldan
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.io.twkb;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.geom.CoordinateXYM;
import org.locationtech.jts.geom.CoordinateXYZM;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.impl.PackedCoordinateSequenceFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.twkb.TWKBTestSupport.TWKBTestData;

public class TWKBWriterTest {

    public @Rule TWKBTestSupport testSupport = new TWKBTestSupport();

    private TWKBWriter writer = new TWKBWriter();
    private TWKBReader reader = new TWKBReader();

    public @Test void testEmptyGeometries() throws ParseException {
        check("POINT EMPTY", -1, 0, 0, false, false, "1110");
        check("POINT EMPTY", 0, 0, 0, false, false, "0110");
        check("POINT EMPTY", 1, 0, 0, false, false, "2110");
        check("POINT EMPTY", 5, 0, 0, false, false, "a110");

        check("LINESTRING EMPTY", -1, 0, 0, false, false, "1210");
        check("LINESTRING EMPTY", 0, 0, 0, false, false, "0210");
        check("LINESTRING EMPTY", 1, 0, 0, false, false, "2210");
        check("LINESTRING EMPTY", 5, 0, 0, false, false, "a210");

        check("POLYGON EMPTY", -1, 0, 0, false, false, "1310");
        check("POLYGON EMPTY", 0, 0, 0, false, false, "0310");
        check("POLYGON EMPTY", 1, 0, 0, false, false, "2310");
        check("POLYGON EMPTY", 5, 0, 0, false, false, "a310");

        check("MULTIPOINT EMPTY", -1, 0, 0, false, false, "1410");
        check("MULTIPOINT EMPTY", 0, 0, 0, false, false, "0410");
        check("MULTIPOINT EMPTY", 1, 0, 0, false, false, "2410");
        check("MULTIPOINT EMPTY", 5, 0, 0, false, false, "a410");

        check("MULTILINESTRING EMPTY", -1, 0, 0, false, false, "1510");
        check("MULTILINESTRING EMPTY", 0, 0, 0, false, false, "0510");
        check("MULTILINESTRING EMPTY", 1, 0, 0, false, false, "2510");
        check("MULTILINESTRING EMPTY", 5, 0, 0, false, false, "a510");

        check("MULTIPOLYGON EMPTY", -1, 0, 0, false, false, "1610");
        check("MULTIPOLYGON EMPTY", 0, 0, 0, false, false, "0610");
        check("MULTIPOLYGON EMPTY", 1, 0, 0, false, false, "2610");
        check("MULTIPOLYGON EMPTY", 5, 0, 0, false, false, "a610");

        check("GEOMETRYCOLLECTION EMPTY", -1, 0, 0, false, false, "1710");
        check("GEOMETRYCOLLECTION EMPTY", 0, 0, 0, false, false, "0710");
        check("GEOMETRYCOLLECTION EMPTY", 1, 0, 0, false, false, "2710");
        check("GEOMETRYCOLLECTION EMPTY", 5, 0, 0, false, false, "a710");
    }

    public @Test void testXYPrecision() throws ParseException {
        final String encodeWKT = "POINT (12345678.12345678 0)";

        testXYPrecision(0, encodeWKT, "01009c85e30b00");
        testXYPrecision(1, encodeWKT, "21009ab4de7500");
        testXYPrecision(2, encodeWKT, "4100888ab0990900");
        testXYPrecision(3, encodeWKT, "6100d6e4e0fd5b00");
        testXYPrecision(4, encodeWKT, "8100e6eec7e9970700");
        testXYPrecision(5, encodeWKT, "a100f4d3ce9fee4700");
        testXYPrecision(6, encodeWKT, "c10082c792bccece0500");
        testXYPrecision(7, encodeWKT, "e10090c6b9d990923800");

        testXYPrecision(-1, encodeWKT, "110090da960100");
        testXYPrecision(-2, encodeWKT, "310082890f00");
        testXYPrecision(-3, encodeWKT, "5100f4c00100");
        testXYPrecision(-4, encodeWKT, "7100a61300");
        testXYPrecision(-5, encodeWKT, "9100f60100");
        testXYPrecision(-6, encodeWKT, "b1001800");
        testXYPrecision(-7, encodeWKT, "d1000200");
    }

    private void testXYPrecision(int xyprecision, String encodeWKT, String expectedHex)
            throws ParseException {
        boolean noSize = false;
        boolean noBbox = false;
        int zprecision = 0;
        int mprecision = 0;

        check(encodeWKT, xyprecision, zprecision, mprecision, noSize, noBbox, expectedHex);
    }

    public @Test void testZMPrecision() throws ParseException {
        final String encodeWKT = "POINT ZM (0 0 12345678.12345678 12345678.12345678)";

        testZMPrecision(0, encodeWKT, "01080300009c85e30b9c85e30b");
        testZMPrecision(1, encodeWKT, "01082700009ab4de759ab4de75");
        testZMPrecision(2, encodeWKT, "01084b0000888ab09909888ab09909");
        testZMPrecision(3, encodeWKT, "01086f0000d6e4e0fd5bd6e4e0fd5b");
        testZMPrecision(4, encodeWKT, "0108930000e6eec7e99707e6eec7e99707");
        testZMPrecision(5, encodeWKT, "0108b70000f4d3ce9fee47f4d3ce9fee47");
        testZMPrecision(6, encodeWKT, "0108db000082c792bccece0582c792bccece05");
        testZMPrecision(7, encodeWKT, "0108ff000090c6b9d990923890c6b9d9909238");
    }

    private void testZMPrecision(int zmprecision, String encodeWKT, String expectedHex)
            throws ParseException {
        boolean noSize = false;
        boolean noBbox = false;
        int xyprecision = 0;
        check(encodeWKT, xyprecision, zmprecision, zmprecision, noSize, noBbox, expectedHex);
    }

    public @Test void testIncludeSizeOnEmptyGeometries() throws ParseException {
        final boolean withSize = true;
        final boolean noBbox = false;
        check("POINT EMPTY", -1, 0, 0, withSize, noBbox, "111200");
        check("LINESTRING EMPTY", -1, 0, 0, withSize, noBbox, "121200");
        check("LINESTRING EMPTY", 5, 0, 0, withSize, noBbox, "a21200");
        check("POLYGON EMPTY", 5, 0, 0, withSize, noBbox, "a31200");
        check("MULTIPOINT EMPTY", 0, 0, 0, withSize, noBbox, "041200");
        check("MULTILINESTRING EMPTY", 1, 0, 0, withSize, noBbox, "251200");
        check("MULTIPOLYGON EMPTY", -1, 0, 0, withSize, noBbox, "161200");
        check("GEOMETRYCOLLECTION EMPTY", 0, 0, 0, withSize, noBbox, "071200");
    }

    public @Test void testEmptyGeometriesIncludeBboxIgnored() throws ParseException {
        final boolean withBbox = true;
        check("POINT EMPTY", -1, 0, 0, false, withBbox, "1110");
        check("POINT EMPTY", -1, 0, 0, true, withBbox, "111200");

        check("LINESTRING EMPTY", -1, 0, 0, false, withBbox, "1210");
        check("LINESTRING EMPTY", -1, 0, 0, true, withBbox, "121200");

        check("LINESTRING EMPTY", 5, 0, 0, false, withBbox, "a210");
        check("LINESTRING EMPTY", 5, 0, 0, true, withBbox, "a21200");

        check("POLYGON EMPTY", 5, 0, 0, false, withBbox, "a310");
        check("POLYGON EMPTY", 5, 0, 0, true, withBbox, "a31200");

        check("MULTIPOINT EMPTY", 0, 0, 0, false, withBbox, "0410");
        check("MULTIPOINT EMPTY", 0, 0, 0, true, withBbox, "041200");

        check("MULTILINESTRING EMPTY", 1, 0, 0, false, withBbox, "2510");
        check("MULTILINESTRING EMPTY", 1, 0, 0, true, withBbox, "251200");

        check("MULTIPOLYGON EMPTY", -1, 0, 0, false, withBbox, "1610");
        check("MULTIPOLYGON EMPTY", -1, 0, 0, true, withBbox, "161200");

        check("GEOMETRYCOLLECTION EMPTY", 0, 0, 0, false, withBbox, "0710");
        check("GEOMETRYCOLLECTION EMPTY", 0, 0, 0, true, withBbox, "071200");
    }

    public @Test void testEmptyFirstMember() throws ParseException {
        check("MULTIPOINT Z (EMPTY, (1 2 3))", 0, 0, 0, false, false, "04080101020406");
        check("MULTILINESTRING Z (EMPTY, (1 2 3, 4 5 6))", 0, 0, 0, false, false,
                "050801020002020406060606");
        check("MULTILINESTRING ZM (EMPTY, (1 2 3 4, 4 5 6 7))", 0, 0, 0, false, false,
                "0508030200020204060806060606");
        check("MULTIPOLYGON Z (EMPTY, ((0 0 1, 0 9 1, 9 9 1, 0 0 1)))", 0, 0, 0, false, false,
                "06080102000104000002001200120000111100");
        check("GEOMETRYCOLLECTION Z (POINT Z EMPTY, POINT Z (1 2 3))", 0, 0, 0, false, false,
                "07080102011801010801020406");
    }

    public @Test void testEncodeZ() {
        writer.setEncodeZ(false);
        checkEncodedAs("POINT Z (1 2 3)", "POINT (1 2)");
        checkEncodedAs("POINT ZM (1 2 3 4)", "POINT M (1 2 4)");
        checkEncodedAs("LINESTRING ZM (1 2 3 4, 5 6 7 8)", "LINESTRING M (1 2 4, 5 6 8)");
        checkEncodedAs("MULTIPOINT ZM ((1 2 3 4), (5 6 7 8))", "MULTIPOINT M ((1 2 4), (5 6 8))");
        checkEncodedAs("GEOMETRYCOLLECTION ZM (POINT ZM (1 2 3 4))",
                "GEOMETRYCOLLECTION M (POINT M (1 2 4))");
    }

    public @Test void testEncodeM() {
        writer.setEncodeM(false);
        checkEncodedAs("POINT M (1 2 4)", "POINT (1 2)");
        checkEncodedAs("POINT ZM (1 2 3 4)", "POINT Z (1 2 3)");
        checkEncodedAs("LINESTRING ZM (1 2 3 4, 5 6 7 8)", "LINESTRING Z (1 2 3, 5 6 7)");
    }

    public @Test void testEncodeZMNotPresent() {
        writer.setEncodeZ(true).setEncodeM(true);
        checkEncodedAs("POINT (1 2)", "POINT (1 2)");
    }

    public @Test void testNaNZNotWritten() throws ParseException {
        // by default WKTReader creates Coordinates with Z = NaN for 2D input
        checkDefaultSyntax("POINT (1.5 2)", "POINT (1.5 2)");
        checkDefaultSyntax("LINESTRING (1 2, 3 4)", "LINESTRING (1 2, 3 4)");
        checkDefaultSyntax("POLYGON ((0 0, 0 9, 9 9, 0 0), (1 2, 1 3, 2 3, 1 2))",
                "POLYGON ((0 0, 0 9, 9 9, 0 0), (1 2, 1 3, 2 3, 1 2))");
        checkDefaultSyntax("MULTIPOINT ((1 2), (3 4))", "MULTIPOINT ((1 2), (3 4))");
        checkDefaultSyntax("MULTILINESTRING ((1 2, 3 4), (5 6, 7 8))",
                "MULTILINESTRING ((1 2, 3 4), (5 6, 7 8))");
        checkDefaultSyntax("GEOMETRYCOLLECTION (POINT (1 2), LINESTRING (1 2, 3 4))",
                "GEOMETRYCOLLECTION (POINT (1 2), LINESTRING (1 2, 3 4))");
    }

    public @Test void testCollectionElementWithoutZ() throws ParseException {
        // each element of a collection has its own dimensions
        checkZ("GEOMETRYCOLLECTION (POINT (1 2), POINT (3 4 5))", Double.NaN, 5);
    }

    public @Test void testZPresentInSomePoints() throws ParseException {
        // points without Z are written with Z = 0
        checkZ("LINESTRING (1 2, 3 4 5)", 0, 5);
        checkZ("MULTILINESTRING ((1 2, 3 4), (5 6 7, 8 9 10))", 0, 0, 7, 10);
    }

    public @Test void testNaNMNotWritten() {
        checkEncodedAs("POINT M (1 2 NaN)", "POINT (1 2)");
        checkEncodedAs("POINT ZM (1 2 NaN 4)", "POINT M (1 2 4)");
        checkEncodedAs("POINT ZM (1 2 3 NaN)", "POINT Z (1 2 3)");
    }

    public @Test void testZPresentAfterXYElement() {
        LineString lineXY = (LineString) testSupport.parseWKT("LINESTRING (1 2, 3 4)");
        LineString lineXYZ = (LineString) testSupport.parseWKT("LINESTRING Z (5 6 7, 8 9 10)");
        checkEncodedAs(lineXY.getFactory().createMultiLineString(new LineString[] { lineXY, lineXYZ }),
                testSupport.parseWKT("MULTILINESTRING Z ((1 2 0, 3 4 0), (5 6 7, 8 9 10))"));
    }

    public @Test void testMultiPointMixedDimensions() {
        checkMultiPoint("MULTIPOINT Z ((1 2 0), (3 4 5))",
                new CoordinateXY(1, 2), new Coordinate(3, 4, 5));
        checkMultiPoint("MULTIPOINT ZM ((1 2 3 4), (5 6 7 0))",
                new CoordinateXYZM(1, 2, 3, 4), new Coordinate(5, 6, 7));
        checkMultiPoint("MULTIPOINT ZM ((1 2 0 3), (4 5 6 0))",
                new CoordinateXYM(1, 2, 3), new Coordinate(4, 5, 6));
    }

    private void checkMultiPoint(String expectedWKT, Coordinate... pts) {
        Geometry expected = testSupport.parseWKT(expectedWKT);
        checkEncodedAs(createMultiPoint(new GeometryFactory(), pts), expected);
        checkEncodedAs(createMultiPoint(
                new GeometryFactory(PackedCoordinateSequenceFactory.DOUBLE_FACTORY), pts), expected);
    }

    private static Geometry createMultiPoint(GeometryFactory factory, Coordinate[] pts) {
        Point[] points = new Point[pts.length];
        for (int i = 0; i < pts.length; i++) {
            points[i] = factory.createPoint(pts[i]);
        }
        return factory.createMultiPoint(points);
    }

    private void checkZ(String inputWKT, double... expectedZ) throws ParseException {
        Geometry actual = reader.read(writer.write(new WKTReader().read(inputWKT)));
        Coordinate[] pts = actual.getCoordinates();
        assertEquals(expectedZ.length, pts.length);
        for (int i = 0; i < pts.length; i++) {
            assertEquals(expectedZ[i], pts[i].getZ(), 0.0);
        }
    }

    private void checkDefaultSyntax(String inputWKT, String expectedWKT) throws ParseException {
        checkEncodedAs(new WKTReader().read(inputWKT), testSupport.parseWKT(expectedWKT));
    }

    private void checkEncodedAs(String inputWKT, String expectedWKT) {
        checkEncodedAs(testSupport.parseWKT(inputWKT), testSupport.parseWKT(expectedWKT));
    }

    private void checkEncodedAs(Geometry input, Geometry expectedGeom) {
        for (boolean includeBbox : new boolean[] { false, true }) {
            byte[] expected = new TWKBWriter().setIncludeBbox(includeBbox)
                    .write(expectedGeom);
            byte[] actual = writer.setIncludeBbox(includeBbox)
                    .write(input);
            assertEquals(testSupport.toHexString(expected), testSupport.toHexString(actual));
        }
    }

    public @Test void testPoints() {
        testEncode(testSupport.getPoints());
    }

    public @Test void testMultiPoints() {
        testEncode(testSupport.getMultiPoints());
    }

    public @Test void testLineStrings() {
        testEncode(testSupport.getLineStrings());
    }

    public @Test void testMultiLineStrings() {
        testEncode(testSupport.getMultiLineStrings());
    }

    public @Test void testPolygons() {
        testEncode(testSupport.getPolygons());
    }

    public @Test void testMultiPolygons() {
        testEncode(testSupport.getMultiPolygons());
    }

    public @Test void testGeometryCollections() {
        testEncode(testSupport.getGeometryCollections());
    }

    private void testEncode(List<TWKBTestData> testData) {
        testData.forEach(this::testEncode);
    }

    private void testEncode(TWKBTestData testData) {
        String input = testData.getInputWKT();
        int xyprecision = testData.getXyprecision();
        int zprecision = testData.getZprecision();
        int mprecision = testData.getMprecision();
        boolean includeSize = testData.isIncludeSize();
        boolean includeBbox = testData.isIncludeBbox();
        String expectedTWKB = testData.getExpectedTWKBHex();
        try {
            check(input, xyprecision, zprecision, mprecision, includeSize, includeBbox,
                    expectedTWKB);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private void check(String inputWKT, int xyprecision, int zprecision, int mprecision,
            boolean includeSize, boolean includeBbox, String expectedTWKB) throws ParseException {

        Geometry geom = testSupport.parseWKT(inputWKT);
        byte[] twkb = WKBReader.hexToBytes(expectedTWKB);

        writer.setXYPrecision(xyprecision);
        writer.setZPrecision(zprecision);
        writer.setMPrecision(mprecision);
        writer.setIncludeSize(includeSize);
        writer.setIncludeBbox(includeBbox);
        byte[] written = writer.write(geom);

        boolean isEqualHex = Arrays.equals(twkb, written);

        String expected = expectedTWKB;
        String actual = testSupport.toHexString(written);

        if (!isEqualHex) {
            log("precision[xy: %d, z: %d, m: %d], include size: %s, include bbox: %s", xyprecision,
                    zprecision, mprecision, includeSize, includeBbox);
            log("input   : %s", inputWKT);
            log("expected: %s", expected);
            log("encoded : %s", actual);
            log("decoded encoded : %s", reader.read(written));
            log("----------");
            log("\\set g '%s'", inputWKT);
            log("SELECT :'g' AS input, %d AS xy, %d AS z, %d AS m, %s AS size, %s AS bbox,",
                    xyprecision, zprecision, mprecision, includeSize, includeBbox);
            log("\tST_AsText(ST_GeomFromTWKB( ST_AsTWKB(:'g'::Geometry, %d, %d, %d, %s, %s))) AS expected_wkt,",
                    xyprecision, zprecision, mprecision, includeSize, includeBbox);
            log("\tST_AsTWKB(:'g'::Geometry, %d, %d, %d, %s, %s) AS expected_twkb;", xyprecision,
                    zprecision, mprecision, includeSize, includeBbox);
            assertEquals(expected, actual);
        }
    }

    private void log(String fmt, Object... args) {
        System.err.printf(fmt + "\n", args);
    }
}
