package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.NoteStatus;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ChatMessageTest {

    @Test
    void defaultConstructorSetsStatusToNew() {
        ChatMessage msg = new ChatMessage();
        assertEquals(NoteStatus.NEW, msg.getStatus());
    }

    @Test
    void setAndGetId() {
        ChatMessage msg = new ChatMessage();
        msg.setId(42L);
        assertEquals(42L, msg.getId());
    }

    @Test
    void idDefaultsToNull() {
        ChatMessage msg = new ChatMessage();
        assertNull(msg.getId());
    }

    @Test
    void setAndGetRemizaId() {
        ChatMessage msg = new ChatMessage();
        msg.setRemizaId(100L);
        assertEquals(100L, msg.getRemizaId());

        msg.setRemizaId(null);
        assertNull(msg.getRemizaId());
    }

    @Test
    void setAndGetOuId() {
        ChatMessage msg = new ChatMessage();
        msg.setOuId(99L);
        assertEquals(99L, msg.getOuId());
    }

    @Test
    void setAndGetBsisId() {
        ChatMessage msg = new ChatMessage();
        msg.setBsisId(5L);
        assertEquals(5L, msg.getBsisId());
    }

    @Test
    void setAndGetBsisName() {
        ChatMessage msg = new ChatMessage();
        msg.setBsisName("Unit A");
        assertEquals("Unit A", msg.getBsisName());
    }

    @Test
    void setAndGetAquired() {
        ChatMessage msg = new ChatMessage();
        Date now = new Date();
        msg.setAquired(now);
        assertEquals(now, msg.getAquired());
    }

    @Test
    void setAndGetContent() {
        ChatMessage msg = new ChatMessage();
        msg.setContent("Fire at location X");
        assertEquals("Fire at location X", msg.getContent());
    }

    @Test
    void setAndGetRead() {
        ChatMessage msg = new ChatMessage();
        assertFalse(msg.isRead());
        msg.setRead(true);
        assertTrue(msg.isRead());
    }

    @Test
    void setAndGetStatus() {
        ChatMessage msg = new ChatMessage();
        msg.setStatus(NoteStatus.SENT);
        assertEquals(NoteStatus.SENT, msg.getStatus());
    }

    @Test
    void setAndGetModified() {
        ChatMessage msg = new ChatMessage();
        Date now = new Date();
        msg.setModified(now);
        assertEquals(now, msg.getModified());
    }

    @Test
    void setAndGetRecVerNo() {
        ChatMessage msg = new ChatMessage();
        msg.setRecVerNo(7L);
        assertEquals(7L, msg.getRecVerNo());
    }

    @Test
    void setAndGetDeleted() {
        ChatMessage msg = new ChatMessage();
        assertFalse(msg.isDeleted());
        msg.setDeleted(true);
        assertTrue(msg.isDeleted());
    }

    @Test
    void isValidReturnsTrueWhenBothDatesSet() {
        ChatMessage msg = new ChatMessage();
        msg.setAquired(new Date());
        msg.setModified(new Date());
        assertTrue(msg.isValid());
    }

    @Test
    void isValidReturnsFalseWhenAquiredIsNull() {
        ChatMessage msg = new ChatMessage();
        msg.setModified(new Date());
        assertFalse(msg.isValid());
    }

    @Test
    void isValidReturnsFalseWhenModifiedIsNull() {
        ChatMessage msg = new ChatMessage();
        msg.setAquired(new Date());
        assertFalse(msg.isValid());
    }

    @Test
    void isValidReturnsFalseWhenBothNull() {
        ChatMessage msg = new ChatMessage();
        assertFalse(msg.isValid());
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new ChatMessage().describeContents());
    }
}
