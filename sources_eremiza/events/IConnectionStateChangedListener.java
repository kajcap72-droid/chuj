package pl.net.abakus.eremiza.events;

import java.util.EventListener;

/* JADX INFO: loaded from: classes2.dex */
public interface IConnectionStateChangedListener extends EventListener {
    void onConnectionStateChanged(ConnectionStateChangedEventObject connectionStateChangedEventObject);
}
