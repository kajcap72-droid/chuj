package pl.net.abakus.eremiza.events;

import java.util.EventObject;

/* JADX INFO: loaded from: classes2.dex */
public class ConnectionStateChangedEventObject extends EventObject {
    private static final long serialVersionUID = -8178383471428878950L;
    private boolean connected;

    public ConnectionStateChangedEventObject(Object obj, boolean z) {
        super(obj);
        this.connected = z;
    }

    public boolean isConnected() {
        return this.connected;
    }
}
