package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    @Test
    void isStringNullOrEmptyReturnsTrueForNull() {
        assertTrue(Utils.isStringNullOrEmpty(null));
    }

    @Test
    void isStringNullOrEmptyReturnsTrueForEmpty() {
        assertTrue(Utils.isStringNullOrEmpty(""));
    }

    @Test
    void isStringNullOrEmptyReturnsFalseForNonEmpty() {
        assertFalse(Utils.isStringNullOrEmpty("hello"));
    }

    @Test
    void isStringNullOrEmptyReturnsFalseForWhitespace() {
        assertFalse(Utils.isStringNullOrEmpty(" "));
    }

    @Test
    void roundToOnePlaceRoundsDown() {
        assertEquals(1.2, Utils.round(1.24, 1));
    }

    @Test
    void roundToOnePlaceRoundsUp() {
        assertEquals(1.3, Utils.round(1.25, 1));
    }

    @Test
    void roundToZeroPlaces() {
        assertEquals(2.0, Utils.round(1.5, 0));
    }

    @Test
    void roundToTwoPlaces() {
        assertEquals(3.14, Utils.round(3.14159, 2));
    }
}
