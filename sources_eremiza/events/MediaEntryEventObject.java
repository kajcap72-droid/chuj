package pl.net.abakus.eremiza.events;

import java.util.EventObject;
import pl.net.abakus.eremiza.model.MediaEntry;

/* JADX INFO: loaded from: classes2.dex */
public class MediaEntryEventObject extends EventObject {
    private static final long serialVersionUID = -4662187592439248440L;
    private MediaEntry mediaEntry;
    private boolean processed;

    public MediaEntryEventObject(Object obj, MediaEntry mediaEntry, boolean z) {
        super(obj);
        this.mediaEntry = mediaEntry;
        this.processed = z;
    }

    public MediaEntry getMediaEntry() {
        return this.mediaEntry;
    }

    public boolean isProcessed() {
        return this.processed;
    }
}
