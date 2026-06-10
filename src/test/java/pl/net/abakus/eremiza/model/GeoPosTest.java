package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeoPosTest {

    @Test
    void defaultConstructorInitializesFieldsToDefaults() {
        GeoPos pos = new GeoPos();
        assertEquals(0.0, pos.getLatitude());
        assertEquals(0.0, pos.getLongitude());
        assertNull(pos.getDescription());
    }

    @Test
    void twoArgConstructorSetsLatLonAndEmptyDescription() {
        GeoPos pos = new GeoPos(51.1, 17.0);
        assertEquals(51.1, pos.getLatitude());
        assertEquals(17.0, pos.getLongitude());
        assertEquals("", pos.getDescription());
    }

    @Test
    void threeArgConstructorSetsAllFields() {
        GeoPos pos = new GeoPos(52.23, 21.01, "Warsaw");
        assertEquals(52.23, pos.getLatitude());
        assertEquals(21.01, pos.getLongitude());
        assertEquals("Warsaw", pos.getDescription());
    }

    @Test
    void settersAndGetters() {
        GeoPos pos = new GeoPos();
        pos.setLatitude(50.0);
        pos.setLongitude(20.0);
        pos.setDescription("Kraków");

        assertEquals(50.0, pos.getLatitude());
        assertEquals(20.0, pos.getLongitude());
        assertEquals("Kraków", pos.getDescription());
    }

    @Test
    void locationEqualsReturnsTrueForSameCoordinates() {
        GeoPos a = new GeoPos(51.1, 17.0);
        GeoPos b = new GeoPos(51.1, 17.0);
        assertTrue(a.locationEquals(b));
    }

    @Test
    void locationEqualsReturnsFalseForDifferentLatitude() {
        GeoPos a = new GeoPos(51.1, 17.0);
        GeoPos b = new GeoPos(52.0, 17.0);
        assertFalse(a.locationEquals(b));
    }

    @Test
    void locationEqualsReturnsFalseForDifferentLongitude() {
        GeoPos a = new GeoPos(51.1, 17.0);
        GeoPos b = new GeoPos(51.1, 18.0);
        assertFalse(a.locationEquals(b));
    }

    @Test
    void locationEqualsReturnsFalseForNull() {
        GeoPos a = new GeoPos(51.1, 17.0);
        assertFalse(a.locationEquals(null));
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new GeoPos().describeContents());
    }
}
