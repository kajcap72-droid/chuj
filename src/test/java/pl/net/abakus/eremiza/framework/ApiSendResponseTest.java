package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiSendResponseTest {

    @Test
    void statusCode200MapsToOK() {
        ApiSendResponse resp = new ApiSendResponse(200, null);
        assertEquals(ApiSendStatus.OK, resp.getSendStatus());
    }

    @Test
    void statusCode204MapsToOK() {
        ApiSendResponse resp = new ApiSendResponse(204, null);
        assertEquals(ApiSendStatus.OK, resp.getSendStatus());
    }

    @Test
    void statusCode409MapsToApiConflict() {
        ApiSendResponse resp = new ApiSendResponse(409, null);
        assertEquals(ApiSendStatus.API_CONFLICT, resp.getSendStatus());
    }

    @Test
    void statusCode412MapsToApiPreconFailed() {
        ApiSendResponse resp = new ApiSendResponse(412, null);
        assertEquals(ApiSendStatus.API_PRECON_FAILED, resp.getSendStatus());
    }

    @Test
    void statusCode403MapsToApiForbidden() {
        ApiSendResponse resp = new ApiSendResponse(403, null);
        assertEquals(ApiSendStatus.API_FORBIDDEN, resp.getSendStatus());
    }

    @Test
    void statusCode401MapsToApiError() {
        ApiSendResponse resp = new ApiSendResponse(401, null);
        assertEquals(ApiSendStatus.API_ERROR, resp.getSendStatus());
    }

    @Test
    void statusCode405MapsToApiError() {
        ApiSendResponse resp = new ApiSendResponse(405, null);
        assertEquals(ApiSendStatus.API_ERROR, resp.getSendStatus());
    }

    @Test
    void statusCode400MapsToApiError() {
        ApiSendResponse resp = new ApiSendResponse(400, null);
        assertEquals(ApiSendStatus.API_ERROR, resp.getSendStatus());
    }

    @Test
    void statusCode500MapsToNetworkError() {
        ApiSendResponse resp = new ApiSendResponse(500, null);
        assertEquals(ApiSendStatus.NETWORK_ERROR, resp.getSendStatus());
    }

    @Test
    void statusCode503MapsToNetworkError() {
        ApiSendResponse resp = new ApiSendResponse(503, null);
        assertEquals(ApiSendStatus.NETWORK_ERROR, resp.getSendStatus());
    }

    @Test
    void getResponseJsonReturnsNull() {
        ApiSendResponse resp = new ApiSendResponse(200, null);
        assertNull(resp.getResponseJson());
    }
}
