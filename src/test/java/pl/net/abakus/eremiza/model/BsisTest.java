package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.BsisKind;

import static org.junit.jupiter.api.Assertions.*;

class BsisTest {

    @Test
    void setAndGetId() {
        Bsis bsis = new Bsis();
        bsis.setId(1L);
        assertEquals(1L, bsis.getId());
    }

    @Test
    void setAndGetName() {
        Bsis bsis = new Bsis();
        bsis.setName("Vehicle A");
        assertEquals("Vehicle A", bsis.getName());
    }

    @Test
    void setAndGetKind() {
        Bsis bsis = new Bsis();
        bsis.setKind(BsisKind.VEHICLE);
        assertEquals(BsisKind.VEHICLE, bsis.getKind());
    }

    @Test
    void setKindToNull() {
        Bsis bsis = new Bsis();
        bsis.setKind(null);
        assertNull(bsis.getKind());
    }

    @Test
    void setAndGetCryptonym() {
        Bsis bsis = new Bsis();
        bsis.setCryptonym("GBx");
        assertEquals("GBx", bsis.getCryptonym());
    }

    @Test
    void kindCachesEnumFromNumber() {
        Bsis bsis = new Bsis();
        bsis.setKind(BsisKind.PERSON);
        assertEquals(BsisKind.PERSON, bsis.getKind());
        // call again to test caching
        assertEquals(BsisKind.PERSON, bsis.getKind());
    }
}
