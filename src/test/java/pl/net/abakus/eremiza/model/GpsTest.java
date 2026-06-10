package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class GpsTest {

    @Test
    void defaultConstructorCreatesEmptyGps() {
        Gps gps = new Gps();
        assertEquals(0.0, gps.getLatitude());
        assertEquals(0.0, gps.getLongitude());
        assertNull(gps.getGpsTime());
        assertNull(gps.getSpeed());
        assertNull(gps.getCourse());
        assertNull(gps.getAccuracy());
    }

    @Test
    void setAndGetGpsTime() {
        Gps gps = new Gps();
        Date now = new Date();
        gps.setGpsTime(now);
        assertEquals(now, gps.getGpsTime());
    }

    @Test
    void setAndGetLatitude() {
        Gps gps = new Gps();
        gps.setLatitude(51.1);
        assertEquals(51.1, gps.getLatitude());
    }

    @Test
    void setAndGetLongitude() {
        Gps gps = new Gps();
        gps.setLongitude(17.0);
        assertEquals(17.0, gps.getLongitude());
    }

    @Test
    void setAndGetSpeed() {
        Gps gps = new Gps();
        gps.setSpeed(60.5);
        assertEquals(60.5, gps.getSpeed());
    }

    @Test
    void setAndGetCourse() {
        Gps gps = new Gps();
        gps.setCourse(180);
        assertEquals(180, gps.getCourse());
    }

    @Test
    void setAndGetAccuracy() {
        Gps gps = new Gps();
        gps.setAccuracy(5);
        assertEquals(5, gps.getAccuracy());
    }

    @Test
    void setAndGetBsisId() {
        Gps gps = new Gps();
        gps.setBsisId(42L);
        assertEquals(42L, gps.getBsisId());
    }

    @Test
    void setAndGetBsisName() {
        Gps gps = new Gps();
        gps.setBsisName("Engine 1");
        assertEquals("Engine 1", gps.getBsisName());
    }

    @Test
    void setAndGetBsisOuName() {
        Gps gps = new Gps();
        gps.setBsisOuName("Station Alpha");
        assertEquals("Station Alpha", gps.getBsisOuName());
    }

    @Test
    void setAndGetBsisKind() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.VEHICLE);
        assertEquals(BsisKind.VEHICLE, gps.getBsisKind());
    }

    @Test
    void setBsisKindToNull() {
        Gps gps = new Gps();
        gps.setBsisKind(null);
        assertNull(gps.getBsisKind());
    }

    @Test
    void setAndGetBsisCryptonym() {
        Gps gps = new Gps();
        gps.setBsisCryptonym("GBA01");
        assertEquals("GBA01", gps.getBsisCryptonym());
    }

    @Test
    void setAndGetAlarmStatus() {
        Gps gps = new Gps();
        gps.setAlarmStatus(AlarmNotificationStatus.CONFIRMED);
        assertEquals(AlarmNotificationStatus.CONFIRMED, gps.getAlarmStatus());
    }

    @Test
    void setAndGetCommander() {
        Gps gps = new Gps();
        assertFalse(gps.isCommander());
        gps.setCommander(true);
        assertTrue(gps.isCommander());
    }

    @Test
    void setAndGetDriver() {
        Gps gps = new Gps();
        assertFalse(gps.isDriver());
        gps.setDriver(true);
        assertTrue(gps.isDriver());
    }

    @Test
    void getMarkerShortDescriptionForVehicleWithCryptonym() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.VEHICLE);
        gps.setBsisCryptonym("GBA01");
        assertEquals("01", gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForVehicleWithShortCryptonym() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.VEHICLE);
        gps.setBsisCryptonym("A");
        assertNull(gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForVehicleWithNullCryptonym() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.VEHICLE);
        assertNull(gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForPersonCommanderAndDriver() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.PERSON);
        gps.setCommander(true);
        gps.setDriver(true);
        assertEquals("KD", gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForPersonCommanderOnly() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.PERSON);
        gps.setCommander(true);
        assertEquals("D", gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForPersonDriverOnly() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.PERSON);
        gps.setDriver(true);
        assertEquals("K", gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForPersonRegular() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.PERSON);
        assertEquals("R", gps.getMarkerShortDescription());
    }

    @Test
    void getMarkerShortDescriptionForEquipment() {
        Gps gps = new Gps();
        gps.setBsisKind(BsisKind.EQUIPMENT);
        assertNull(gps.getMarkerShortDescription());
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new Gps().describeContents());
    }
}
