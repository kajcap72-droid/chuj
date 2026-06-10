package pl.net.abakus.eremiza.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserSecurityLevelTest {

    @Test
    void defaultConstructorSetsFlagsToFalse() {
        UserSecurityLevel level = new UserSecurityLevel();
        assertFalse(level.getHasCrypt());
        assertFalse(level.getHas2Fa());
    }

    @Test
    void twoArgConstructor() {
        UserSecurityLevel level = new UserSecurityLevel(true, false);
        assertTrue(level.getHasCrypt());
        assertFalse(level.getHas2Fa());
    }

    @Test
    void setAndGetHasCrypt() {
        UserSecurityLevel level = new UserSecurityLevel();
        level.setHasCrypt(true);
        assertTrue(level.getHasCrypt());
    }

    @Test
    void setAndGetHas2Fa() {
        UserSecurityLevel level = new UserSecurityLevel();
        level.setHas2Fa(true);
        assertTrue(level.getHas2Fa());
    }

    @Test
    void bothFlagsTrue() {
        UserSecurityLevel level = new UserSecurityLevel(true, true);
        assertTrue(level.getHasCrypt());
        assertTrue(level.getHas2Fa());
    }
}
