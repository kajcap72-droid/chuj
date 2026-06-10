package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConnectivityTest {

    @Test
    void wifiConnectionIsFast() {
        assertTrue(Connectivity.isConnectionFast(1, 0));
    }

    @Test
    void wifiConnectionIsFastRegardlessOfSubtype() {
        assertTrue(Connectivity.isConnectionFast(1, 99));
    }

    @Test
    void mobileEvdoAIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 5));
    }

    @Test
    void mobileEvdoBIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 6));
    }

    @Test
    void mobileHsdpaIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 8));
    }

    @Test
    void mobileHsupaIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 9));
    }

    @Test
    void mobileHspaIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 10));
    }

    @Test
    void mobileUmtsIsFast() {
        assertTrue(Connectivity.isConnectionFast(0, 3));
    }

    @Test
    void mobileGprsIsSlow() {
        assertFalse(Connectivity.isConnectionFast(0, 1));
    }

    @Test
    void mobileEdgeIsSlow() {
        assertFalse(Connectivity.isConnectionFast(0, 2));
    }

    @Test
    void mobileCdmaIsSlow() {
        assertFalse(Connectivity.isConnectionFast(0, 4));
    }

    @Test
    void mobile1xrttIsSlow() {
        assertFalse(Connectivity.isConnectionFast(0, 7));
    }

    @Test
    void unknownNetworkTypeIsSlow() {
        assertFalse(Connectivity.isConnectionFast(2, 0));
    }

    @Test
    void unknownMobileSubtypeIsSlow() {
        assertFalse(Connectivity.isConnectionFast(0, 99));
    }

    @Test
    void getNetworkInfoReturnsNullForNullContext() {
        assertNull(Connectivity.getNetworkInfo(null));
    }
}
