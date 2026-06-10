package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;

import java.util.EventListener;

import static org.junit.jupiter.api.Assertions.*;

class EventListenerListTest {

    interface TestListener extends EventListener {
        void onEvent();
    }

    @Test
    void initialListIsEmpty() {
        EventListenerList list = new EventListenerList();
        assertEquals(0, list.getListenerCount());
    }

    @Test
    void addListener() {
        EventListenerList list = new EventListenerList();
        TestListener listener = () -> {};
        list.add(TestListener.class, listener);
        assertEquals(1, list.getListenerCount());
    }

    @Test
    void addMultipleListeners() {
        EventListenerList list = new EventListenerList();
        list.add(TestListener.class, () -> {});
        list.add(TestListener.class, () -> {});
        assertEquals(2, list.getListenerCount());
    }

    @Test
    void removeListener() {
        EventListenerList list = new EventListenerList();
        TestListener listener = () -> {};
        list.add(TestListener.class, listener);
        assertEquals(1, list.getListenerCount());
        list.remove(TestListener.class, listener);
        assertEquals(0, list.getListenerCount());
    }

    @Test
    void removeNullListenerDoesNothing() {
        EventListenerList list = new EventListenerList();
        list.remove(TestListener.class, null);
        assertEquals(0, list.getListenerCount());
    }

    @Test
    void addNullListenerDoesNothing() {
        EventListenerList list = new EventListenerList();
        list.add(TestListener.class, null);
        assertEquals(0, list.getListenerCount());
    }

    @Test
    void getListenerCountByClass() {
        EventListenerList list = new EventListenerList();
        list.add(TestListener.class, () -> {});
        assertEquals(1, list.getListenerCount(TestListener.class));
    }

    @Test
    void getListeners() {
        EventListenerList list = new EventListenerList();
        TestListener listener = () -> {};
        list.add(TestListener.class, listener);
        TestListener[] listeners = list.getListeners(TestListener.class);
        assertEquals(1, listeners.length);
        assertSame(listener, listeners[0]);
    }

    @Test
    void getListenerListReturnsInternalArray() {
        EventListenerList list = new EventListenerList();
        TestListener listener = () -> {};
        list.add(TestListener.class, listener);
        Object[] raw = list.getListenerList();
        assertEquals(2, raw.length);
        assertEquals(TestListener.class, raw[0]);
        assertSame(listener, raw[1]);
    }

    @Test
    void toStringContainsListenerInfo() {
        EventListenerList list = new EventListenerList();
        list.add(TestListener.class, () -> {});
        String str = list.toString();
        assertTrue(str.contains("EventListenerList"));
        assertTrue(str.contains("1 listeners"));
    }
}
