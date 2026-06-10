package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class BaseUserTest {

    @Test
    void defaultConstructorCreatesEmptyUser() {
        BaseUser user = new BaseUser();
        assertEquals(0, user.getId());
        assertNull(user.getLogin());
        assertNull(user.getFirstName());
        assertNull(user.getLastName());
    }

    @Test
    void setAndGetId() {
        BaseUser user = new BaseUser();
        user.setId(42);
        assertEquals(42, user.getId());
    }

    @Test
    void setAndGetLogin() {
        BaseUser user = new BaseUser();
        user.setLogin("jan_kowalski");
        assertEquals("jan_kowalski", user.getLogin());
    }

    @Test
    void setAndGetOrgName() {
        BaseUser user = new BaseUser();
        user.setOrgName("OSP Test");
        assertEquals("OSP Test", user.getOrgName());
    }

    @Test
    void setAndGetFirstName() {
        BaseUser user = new BaseUser();
        user.setFirstName("Jan");
        assertEquals("Jan", user.getFirstName());
    }

    @Test
    void setAndGetLastName() {
        BaseUser user = new BaseUser();
        user.setLastName("Kowalski");
        assertEquals("Kowalski", user.getLastName());
    }

    @Test
    void setAndGetPhoneNumber() {
        BaseUser user = new BaseUser();
        user.setPhoneNumber("123456789");
        assertEquals("123456789", user.getPhoneNumber());
    }

    @Test
    void setAndGetBsisOuName() {
        BaseUser user = new BaseUser();
        user.setBsisOuName("Unit Alpha");
        assertEquals("Unit Alpha", user.getBsisOuName());
    }

    @Test
    void setAndGetAuthorized() {
        BaseUser user = new BaseUser();
        assertFalse(user.getAuthorized());
        user.setAuthorized(true);
        assertTrue(user.getAuthorized());
    }

    @Test
    void setAndGetModified() {
        BaseUser user = new BaseUser();
        Date now = new Date();
        user.setModified(now);
        assertEquals(now, user.getModified());
    }

    @Test
    void setAndGetDeleted() {
        BaseUser user = new BaseUser();
        assertFalse(user.isDeleted());
        user.setDeleted(true);
        assertTrue(user.isDeleted());
    }

    @Test
    void getNameConcatenatesFirstAndLastName() {
        BaseUser user = new BaseUser();
        user.setFirstName("Jan");
        user.setLastName("Kowalski");
        assertEquals("Jan Kowalski", user.getName());
    }

    @Test
    void isValidReturnsTrueWhenModifiedIsSet() {
        BaseUser user = new BaseUser();
        user.setModified(new Date());
        assertTrue(user.isValid());
    }

    @Test
    void isValidReturnsFalseWhenModifiedIsNull() {
        BaseUser user = new BaseUser();
        assertFalse(user.isValid());
    }

    @Test
    void toStringReturnsLogin() {
        BaseUser user = new BaseUser();
        user.setLogin("testuser");
        assertEquals("testuser", user.toString());
    }

    @Test
    void describeContentsReturnsZero() {
        assertEquals(0, new BaseUser().describeContents());
    }
}
