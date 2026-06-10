package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.NoteStatus;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class NoteTest {

    @Test
    void defaultConstructorSetsStatusToNew() {
        Note note = new Note();
        assertEquals(NoteStatus.NEW, note.getStatus());
    }

    @Test
    void setAndGetId() {
        Note note = new Note();
        note.setId(1L);
        assertEquals(1L, note.getId());
    }

    @Test
    void setAndGetRemizaId() {
        Note note = new Note();
        note.setRemizaId(10L);
        assertEquals(10L, note.getRemizaId());
    }

    @Test
    void setAndGetBsisId() {
        Note note = new Note();
        note.setBsisId(5L);
        assertEquals(5L, note.getBsisId());
    }

    @Test
    void setAndGetTitle() {
        Note note = new Note();
        note.setTitle("Important Note");
        assertEquals("Important Note", note.getTitle());
    }

    @Test
    void setAndGetContent() {
        Note note = new Note();
        note.setContent("Note body");
        assertEquals("Note body", note.getContent());
    }

    @Test
    void setAndGetModified() {
        Note note = new Note();
        Date now = new Date();
        note.setModified(now);
        assertEquals(now, note.getModified());
    }

    @Test
    void setAndGetRecVerNo() {
        Note note = new Note();
        note.setRecVerNo(3L);
        assertEquals(3L, note.getRecVerNo());
    }

    @Test
    void setAndGetDeleted() {
        Note note = new Note();
        assertFalse(note.isDeleted());
        note.setDeleted(true);
        assertTrue(note.isDeleted());
    }

    @Test
    void setAndGetStatus() {
        Note note = new Note();
        note.setStatus(NoteStatus.ERROR);
        assertEquals(NoteStatus.ERROR, note.getStatus());
    }

    @Test
    void isValidReturnsTrueWhenBothDatesSet() {
        Note note = new Note();
        note.setAquired(new Date());
        note.setModified(new Date());
        assertTrue(note.isValid());
    }

    @Test
    void isValidReturnsFalseWhenAquiredIsNull() {
        Note note = new Note();
        note.setModified(new Date());
        assertFalse(note.isValid());
    }

    @Test
    void isValidReturnsFalseWhenModifiedIsNull() {
        Note note = new Note();
        note.setAquired(new Date());
        assertFalse(note.isValid());
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new Note().describeContents());
    }
}
