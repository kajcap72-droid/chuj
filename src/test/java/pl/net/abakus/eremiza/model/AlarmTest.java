package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AlarmTest {

    @Test
    void defaultConstructorCreatesEmptyAlarm() {
        Alarm alarm = new Alarm();
        assertNull(alarm.getId());
        assertNull(alarm.getKind());
        assertNull(alarm.getLatitude());
        assertNull(alarm.getLongitude());
    }

    @Test
    void setAndGetId() {
        Alarm alarm = new Alarm();
        alarm.setId(1L);
        assertEquals(1L, alarm.getId());
    }

    @Test
    void setAndGetOuId() {
        Alarm alarm = new Alarm();
        alarm.setOuId(42L);
        assertEquals(42L, alarm.getOuId());
    }

    @Test
    void setAndGetBsisId() {
        Alarm alarm = new Alarm();
        alarm.setBsisId(10L);
        assertEquals(10L, alarm.getBsisId());
    }

    @Test
    void setAndGetKind() {
        Alarm alarm = new Alarm();
        alarm.setKind(AlarmKind.MOBILE);
        assertEquals(AlarmKind.MOBILE, alarm.getKind());
    }

    @Test
    void setAndGetAquired() {
        Alarm alarm = new Alarm();
        Date now = new Date();
        alarm.setAquired(now);
        assertEquals(now, alarm.getAquired());
    }

    @Test
    void setAndGetExpiration() {
        Alarm alarm = new Alarm();
        Date date = new Date();
        alarm.setExpiration(date);
        assertEquals(date, alarm.getExpiration());
    }

    @Test
    void setAndGetLatLon() {
        Alarm alarm = new Alarm();
        alarm.setLatitude(51.1);
        alarm.setLongitude(17.0);
        assertEquals(51.1, alarm.getLatitude());
        assertEquals(17.0, alarm.getLongitude());
    }

    @Test
    void setAndGetStatus() {
        Alarm alarm = new Alarm();
        alarm.setStatus(AlarmNotificationStatus.CONFIRMED);
        assertEquals(AlarmNotificationStatus.CONFIRMED, alarm.getStatus());
    }

    @Test
    void setAndGetLocAccuracy() {
        Alarm alarm = new Alarm();
        alarm.setLocAccuracy(LocationAccuracy.STREET);
        assertEquals(LocationAccuracy.STREET, alarm.getLocAccuracy());
    }

    @Test
    void setAndGetDeliveredConfirmedDeclined() {
        Alarm alarm = new Alarm();
        alarm.setDelivered(5);
        alarm.setConfirmed(3);
        alarm.setDeclined(1);
        assertEquals(5, alarm.getDelivered());
        assertEquals(3, alarm.getConfirmed());
        assertEquals(1, alarm.getDeclined());
    }

    @Test
    void setAndGetCommanders() {
        Alarm alarm = new Alarm();
        alarm.setCommanders(2);
        assertEquals(2, alarm.getCommanders());
    }

    @Test
    void setAndGetDrivers() {
        Alarm alarm = new Alarm();
        alarm.setDrivers(3);
        assertEquals(3, alarm.getDrivers());
    }

    @Test
    void setAndGetDriversCatC() {
        Alarm alarm = new Alarm();
        alarm.setDriversCatC(1);
        assertEquals(1, alarm.getDriversCatC());
    }

    @Test
    void setAndGetFirstAid() {
        Alarm alarm = new Alarm();
        alarm.setFirstAid(4);
        assertEquals(4, alarm.getFirstAid());
    }

    @Test
    void setAndGetTimeCost() {
        Alarm alarm = new Alarm();
        alarm.setTimeCost(120L);
        assertEquals(120L, alarm.getTimeCost());
    }

    @Test
    void setAndGetModified() {
        Alarm alarm = new Alarm();
        Date now = new Date();
        alarm.setModified(now);
        assertEquals(now, alarm.getModified());
    }

    @Test
    void setAndGetDeleted() {
        Alarm alarm = new Alarm();
        assertFalse(alarm.isDeleted());
        alarm.setDeleted(true);
        assertTrue(alarm.isDeleted());
    }

    @Test
    void setAndGetRecVerNo() {
        Alarm alarm = new Alarm();
        alarm.setRecVerNo(5L);
        assertEquals(5L, alarm.getRecVerNo());
    }

    @Test
    void setAndGetStringFields() {
        Alarm alarm = new Alarm();
        alarm.setOuName("Station A");
        alarm.setBsisName("Engine 1");
        alarm.setDispatchedBsisName("Dispatched");
        alarm.setLocality("Wrocław");
        alarm.setStreet("Główna");
        alarm.setAddrPoint("12");
        alarm.setApartment("3");
        alarm.setAdmTeryt("0201");
        alarm.setSubKind("Pożar lasu");
        alarm.setDescription("Large fire");

        assertEquals("Station A", alarm.getOuName());
        assertEquals("Engine 1", alarm.getBsisName());
        assertEquals("Dispatched", alarm.getDispatchedBsisName());
        assertEquals("Wrocław", alarm.getLocality());
        assertEquals("Główna", alarm.getStreet());
        assertEquals("12", alarm.getAddrPoint());
        assertEquals("3", alarm.getApartment());
        assertEquals("0201", alarm.getAdmTeryt());
        assertEquals("Pożar lasu", alarm.getSubKind());
        assertEquals("Large fire", alarm.getDescription());
    }

    @Test
    void getLatLongReturnsNullWhenLatitudeIsNull() {
        Alarm alarm = new Alarm();
        alarm.setLocAccuracy(LocationAccuracy.STREET);
        assertNull(alarm.getLatLong());
    }

    @Test
    void getLatLongReturnsNullWhenLatitudeIsZero() {
        Alarm alarm = new Alarm();
        alarm.setLatitude(0.0);
        alarm.setLongitude(17.0);
        alarm.setLocAccuracy(LocationAccuracy.STREET);
        assertNull(alarm.getLatLong());
    }

    @Test
    void getLatLongReturnsNullForCountryAccuracy() {
        Alarm alarm = new Alarm();
        alarm.setLatitude(51.1);
        alarm.setLongitude(17.0);
        alarm.setLocAccuracy(LocationAccuracy.COUNTRY);
        assertNull(alarm.getLatLong());
    }

    @Test
    void getLatLongReturnsNullForVoivodeshipAccuracy() {
        Alarm alarm = new Alarm();
        alarm.setLatitude(51.1);
        alarm.setLongitude(17.0);
        alarm.setLocAccuracy(LocationAccuracy.VOIVODESHIP);
        assertNull(alarm.getLatLong());
    }

    @Test
    void getLatLongReturnsValueForStreetAccuracy() {
        Alarm alarm = new Alarm();
        alarm.setLatitude(51.1);
        alarm.setLongitude(17.0);
        alarm.setLocAccuracy(LocationAccuracy.STREET);
        assertNotNull(alarm.getLatLong());
        assertEquals(51.1, alarm.getLatLong().latitude);
        assertEquals(17.0, alarm.getLatLong().longitude);
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new Alarm().describeContents());
    }
}
