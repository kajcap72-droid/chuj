package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void defaultConstructorCreatesEmptyUser() {
        User user = new User();
        assertEquals(0, user.getOrgId());
        assertNull(user.getCcOrgId());
        assertFalse(user.getMobileAccess());
        assertFalse(user.getOrgAdmin());
    }

    @Test
    void setAndGetOrgId() {
        User user = new User();
        user.setOrgId(1L);
        assertEquals(1L, user.getOrgId());
    }

    @Test
    void setAndGetCcOrgId() {
        User user = new User();
        user.setCcOrgId(55L);
        assertEquals(55L, user.getCcOrgId());
    }

    @Test
    void setAndGetBsisId() {
        User user = new User();
        user.setBsisId(10L);
        assertEquals(10L, user.getBsisId());
    }

    @Test
    void setAndGetBsisKind() {
        User user = new User();
        user.setBsisKind(BsisKind.PERSON);
        assertEquals(BsisKind.PERSON, user.getBsisKind());
    }

    @Test
    void setBsisKindToNull() {
        User user = new User();
        user.setBsisKind(null);
        assertNull(user.getBsisKind());
    }

    @Test
    void setAndGetBsisOuId() {
        User user = new User();
        user.setBsisOuId(7L);
        assertEquals(7L, user.getBsisOuId());
    }

    @Test
    void setAndGetBsisName() {
        User user = new User();
        user.setBsisName("Engine 1");
        assertEquals("Engine 1", user.getBsisName());
    }

    @Test
    void setAndGetBsisOuName() {
        User user = new User();
        user.setBsisOuName("Station A");
        assertEquals("Station A", user.getBsisOuName());
    }

    @Test
    void setAndGetBsisOuLatLon() {
        User user = new User();
        user.setBsisOuLatitude(51.1);
        user.setBsisOuLongitude(17.0);
        assertEquals(51.1, user.getBsisOuLatitude());
        assertEquals(17.0, user.getBsisOuLongitude());
    }

    @Test
    void setAndGetPasswordHash() {
        User user = new User();
        user.setPasswordHash("abc123");
        assertEquals("abc123", user.getPasswordHash());
    }

    @Test
    void setAndGetMobileAccess() {
        User user = new User();
        user.setMobileAccess(true);
        assertTrue(user.getMobileAccess());
    }

    @Test
    void setAndGetOrgAdmin() {
        User user = new User();
        user.setOrgAdmin(true);
        assertTrue(user.getOrgAdmin());
    }

    @Test
    void setAndGetOrgEnabled() {
        User user = new User();
        user.setOrgEnabled(true);
        assertTrue(user.getOrgEnabled());
    }

    @Test
    void setAndGet2FaEnabled() {
        User user = new User();
        user.set2FaEnabled(true);
        assertTrue(user.get2FaEnabled());
    }

    @Test
    void setAndGetPassMustChange() {
        User user = new User();
        user.setPassMustChange(true);
        assertTrue(user.getPassMustChange());
    }

    @Test
    void setAndGetPassChangeDays() {
        User user = new User();
        user.setPassChangeDays(30);
        assertEquals(30, user.getPassChangeDays());
    }

    @Test
    void setAndGetLoggedIn() {
        User user = new User();
        assertFalse(user.getLoggedIn());
        user.setLoggedIn(true);
        assertTrue(user.getLoggedIn());
    }

    @Test
    void hasPermissionReturnsTrueWhenPermissionInList() {
        User user = new User();
        user.setPermissionList(Arrays.asList(
                Permission.ALARM_REPORT.getNumber(),
                Permission.GALLERY_ADD.getNumber()
        ));
        assertTrue(user.hasPermission(Permission.ALARM_REPORT));
        assertTrue(user.hasPermission(Permission.GALLERY_ADD));
    }

    @Test
    void hasPermissionReturnsFalseWhenPermissionNotInList() {
        User user = new User();
        user.setPermissionList(Arrays.asList(
                Permission.ALARM_REPORT.getNumber()
        ));
        assertFalse(user.hasPermission(Permission.GALLERY_ADD));
    }

    @Test
    void hasPermissionReturnsFalseWhenListIsNull() {
        User user = new User();
        assertFalse(user.hasPermission(Permission.ALARM_REPORT));
    }

    @Test
    void hasPermissionReturnsFalseWhenListIsEmpty() {
        User user = new User();
        user.setPermissionList(Collections.emptyList());
        assertFalse(user.hasPermission(Permission.ALARM_REPORT));
    }

    @Test
    void setAndGetPermissionList() {
        User user = new User();
        List<Integer> perms = Arrays.asList(1, 2, 3);
        user.setPermissionList(perms);
        assertEquals(perms, user.getPermissionList());
    }
}
