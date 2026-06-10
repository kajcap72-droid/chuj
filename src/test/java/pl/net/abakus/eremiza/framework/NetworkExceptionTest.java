package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NetworkExceptionTest {

    @Test
    void constructorSetsMessageAndStatusCode() {
        NetworkException ex = new NetworkException("Connection failed", 503);
        assertEquals("Connection failed", ex.getMessage());
        assertEquals(503, ex.getStatusCode());
    }

    @Test
    void statusCode400() {
        NetworkException ex = new NetworkException("Bad Request", 400);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void isAnException() {
        NetworkException ex = new NetworkException("error", 500);
        assertInstanceOf(Exception.class, ex);
    }
}
