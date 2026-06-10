package pl.net.abakus.eremiza.events;

import java.util.EventObject;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.model.Status;

/* JADX INFO: loaded from: classes2.dex */
public class StatusEventObject extends EventObject {
    private static final long serialVersionUID = -862621178292041629L;
    private ApiSendStatus sendStatus;
    private Status status;

    public StatusEventObject(Object obj, Status status, ApiSendStatus apiSendStatus) {
        super(obj);
        this.status = status;
        this.sendStatus = apiSendStatus;
    }

    public Status getStatus() {
        return this.status;
    }

    public ApiSendStatus getSendStatus() {
        return this.sendStatus;
    }
}
