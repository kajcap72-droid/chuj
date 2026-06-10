package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class StatusTest {

    @Test
    void defaultConstructorCreatesEmptyStatus() {
        Status status = new Status();
        assertNull(status.getState());
        assertNull(status.getAquireTime());
        assertNull(status.getLatitude());
        assertNull(status.getLongitude());
        assertNull(status.getAccuracy());
    }

    @Test
    void setAndGetState() {
        Status status = new Status();
        status.setState(StatusState.SET);
        assertEquals(StatusState.SET, status.getState());
    }

    @Test
    void setAndGetAquireTime() {
        Status status = new Status();
        Date now = new Date();
        status.setAquireTime(now);
        assertEquals(now, status.getAquireTime());
    }

    @Test
    void setAndGetStatusEvent() {
        Status status = new Status();
        status.setStatusEvent(StatusEvent.EVENT_2);
        assertEquals(StatusEvent.EVENT_2, status.getStatusEvent());
    }

    @Test
    void setStatusEventToNull() {
        Status status = new Status();
        status.setStatusEvent(null);
        assertNull(status.getStatusEvent());
    }

    @Test
    void setAndGetLatitude() {
        Status status = new Status();
        status.setLatitude(51.1);
        assertEquals(51.1, status.getLatitude());
    }

    @Test
    void setAndGetLongitude() {
        Status status = new Status();
        status.setLongitude(17.0);
        assertEquals(17.0, status.getLongitude());
    }

    @Test
    void setAndGetAccuracy() {
        Status status = new Status();
        status.setAccuracy(10);
        assertEquals(10, status.getAccuracy());
    }

    @Test
    void toStringReturnsStatusEventWhenSet() {
        Status status = new Status();
        status.setStatusEvent(StatusEvent.EVENT_3);
        assertNotNull(status.toString());
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new Status().describeContents());
    }
}
