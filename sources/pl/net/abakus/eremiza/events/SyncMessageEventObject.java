package pl.net.abakus.eremiza.events;

import java.util.EventObject;
import pl.net.abakus.eremiza.model.SyncMessage;

/* JADX INFO: loaded from: classes2.dex */
public class SyncMessageEventObject extends EventObject {
    private static final long serialVersionUID = 6524088628861910882L;
    private SyncMessage syncMessage;

    public SyncMessageEventObject(Object obj, SyncMessage syncMessage) {
        super(obj);
        this.syncMessage = syncMessage;
    }

    public SyncMessage getSyncMessage() {
        return this.syncMessage;
    }
}
