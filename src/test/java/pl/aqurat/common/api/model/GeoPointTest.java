package pl.aqurat.common.api.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeoPointTest {

    @Test
    void defaultConstructorInitializesToZero() {
        GeoPoint gp = new GeoPoint();
        assertEquals(0.0, gp.getLatitude());
        assertEquals(0.0, gp.getLongitude());
    }

    @Test
    void twoArgConstructorSetsLonThenLat() {
        GeoPoint gp = new GeoPoint(17.0, 51.1);
        assertEquals(17.0, gp.getLongitude());
        assertEquals(51.1, gp.getLatitude());
    }

    @Test
    void setAndGetLongitude() {
        GeoPoint gp = new GeoPoint();
        gp.setLongitude(21.0);
        assertEquals(21.0, gp.getLongitude());
    }

    @Test
    void setAndGetLatitude() {
        GeoPoint gp = new GeoPoint();
        gp.setLatitude(52.23);
        assertEquals(52.23, gp.getLatitude());
    }

    @Test
    void toStringContainsCoordinates() {
        GeoPoint gp = new GeoPoint(17.0, 51.1);
        String str = gp.toString();
        assertTrue(str.contains("17.0"));
        assertTrue(str.contains("51.1"));
        assertTrue(str.contains("GeoPoint"));
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new GeoPoint().describeContents());
    }
}
