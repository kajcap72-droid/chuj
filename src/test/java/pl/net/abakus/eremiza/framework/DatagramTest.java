package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatagramTest {

    @Test
    void defaultConstructorCreatesEmptyDatagram() {
        Datagram dg = new Datagram();
        assertNull(dg.getRequestMethod());
        assertNull(dg.getApiUri());
        assertNull(dg.getSuccessText());
        assertNull(dg.getErrorText());
        assertNull(dg.getSerializableObject());
        assertNull(dg.getProcessedListener());
    }

    @Test
    void fiveArgConstructor() {
        Object obj = "test";
        Datagram dg = new Datagram(
                HttpConnection.RequestMethod.POST,
                "/api/test",
                obj,
                "Success",
                "Error"
        );
        assertEquals(HttpConnection.RequestMethod.POST, dg.getRequestMethod());
        assertEquals("/api/test", dg.getApiUri());
        assertSame(obj, dg.getSerializableObject());
        assertEquals("Success", dg.getSuccessText());
        assertEquals("Error", dg.getErrorText());
        assertNull(dg.getProcessedListener());
    }

    @Test
    void sixArgConstructorWithListener() {
        Datagram.OnProcessedListener listener = (d, r) -> {};
        Datagram dg = new Datagram(
                HttpConnection.RequestMethod.GET,
                "/api/data",
                null,
                "OK",
                "Fail",
                listener
        );
        assertSame(listener, dg.getProcessedListener());
    }

    @Test
    void getJsonDataReturnsEmptyStringWhenObjectIsNull() {
        Datagram dg = new Datagram(
                HttpConnection.RequestMethod.POST,
                "/api/test",
                null,
                "OK",
                "Error"
        );
        assertEquals("", dg.getJsonData());
    }

    @Test
    void getJsonDataReturnsJsonWhenObjectIsSet() {
        Datagram dg = new Datagram(
                HttpConnection.RequestMethod.POST,
                "/api/test",
                "data",
                "OK",
                "Error"
        );
        assertNotNull(dg.getJsonData());
        assertFalse(dg.getJsonData().isEmpty());
    }

    @Test
    void setAndGetSuccessText() {
        Datagram dg = new Datagram();
        dg.setSuccessText("Updated");
        assertEquals("Updated", dg.getSuccessText());
    }

    @Test
    void setAndGetErrorText() {
        Datagram dg = new Datagram();
        dg.setErrorText("Failed");
        assertEquals("Failed", dg.getErrorText());
    }
}
