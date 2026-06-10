package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.AdmLevel;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AdmTest {

    @Test
    void setAndGetId() {
        Adm adm = new Adm();
        adm.setId(1L);
        assertEquals(1L, adm.getId());
    }

    @Test
    void setAndGetParentId() {
        Adm adm = new Adm();
        adm.setParentId(5L);
        assertEquals(5L, adm.getParentId());
    }

    @Test
    void parentIdCanBeNull() {
        Adm adm = new Adm();
        assertNull(adm.getParentId());
    }

    @Test
    void setAndGetName() {
        Adm adm = new Adm();
        adm.setName("Dolnośląskie");
        assertEquals("Dolnośląskie", adm.getName());
    }

    @Test
    void setAndGetLevel() {
        Adm adm = new Adm();
        adm.setLevel(AdmLevel.VOIVODESHIP);
        assertEquals(AdmLevel.VOIVODESHIP, adm.getLevel());
    }

    @Test
    void setAndGetTeryt() {
        Adm adm = new Adm();
        adm.setTeryt("0201");
        assertEquals("0201", adm.getTeryt());
    }

    @Test
    void setAndGetModified() {
        Adm adm = new Adm();
        Date now = new Date();
        adm.setModified(now);
        assertEquals(now, adm.getModified());
    }

    @Test
    void setAndGetDeleted() {
        Adm adm = new Adm();
        assertFalse(adm.isDeleted());
        adm.setDeleted(true);
        assertTrue(adm.isDeleted());
    }

    @Test
    void toStringReturnsName() {
        Adm adm = new Adm();
        adm.setName("Wrocław");
        assertEquals("Wrocław", adm.toString());
    }
}
