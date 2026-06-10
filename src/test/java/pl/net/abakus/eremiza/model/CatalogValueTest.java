package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.CatalogKind;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class CatalogValueTest {

    @Test
    void setAndGetId() {
        CatalogValue cv = new CatalogValue();
        cv.setId(1L);
        assertEquals(1L, cv.getId());
    }

    @Test
    void setAndGetName() {
        CatalogValue cv = new CatalogValue();
        cv.setName("Pożar");
        assertEquals("Pożar", cv.getName());
    }

    @Test
    void setAndGetCode() {
        CatalogValue cv = new CatalogValue();
        cv.setCode("FIR");
        assertEquals("FIR", cv.getCode());
    }

    @Test
    void setAndGetKind() {
        CatalogValue cv = new CatalogValue();
        cv.setKind(CatalogKind.INCIDENT_KIND);
        assertEquals(CatalogKind.INCIDENT_KIND, cv.getKind());
    }

    @Test
    void setKindToNull() {
        CatalogValue cv = new CatalogValue();
        cv.setKind(null);
        assertNull(cv.getKind());
    }

    @Test
    void setAndGetModified() {
        CatalogValue cv = new CatalogValue();
        Date now = new Date();
        cv.setModified(now);
        assertEquals(now, cv.getModified());
    }

    @Test
    void setAndGetDeleted() {
        CatalogValue cv = new CatalogValue();
        assertFalse(cv.isDeleted());
        cv.setDeleted(true);
        assertTrue(cv.isDeleted());
    }
}
