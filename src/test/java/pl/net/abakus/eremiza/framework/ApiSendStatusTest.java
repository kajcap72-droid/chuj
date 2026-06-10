package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiSendStatusTest {

    @Test
    void valuesExist() {
        assertEquals(6, ApiSendStatus.values().length);
    }

    @Test
    void allEnumConstantsExist() {
        assertNotNull(ApiSendStatus.OK);
        assertNotNull(ApiSendStatus.NETWORK_ERROR);
        assertNotNull(ApiSendStatus.API_ERROR);
        assertNotNull(ApiSendStatus.API_CONFLICT);
        assertNotNull(ApiSendStatus.API_FORBIDDEN);
        assertNotNull(ApiSendStatus.API_PRECON_FAILED);
    }

    @Test
    void valueOfWorks() {
        assertEquals(ApiSendStatus.OK, ApiSendStatus.valueOf("OK"));
        assertEquals(ApiSendStatus.NETWORK_ERROR, ApiSendStatus.valueOf("NETWORK_ERROR"));
    }
}
