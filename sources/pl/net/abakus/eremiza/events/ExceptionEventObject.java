package pl.net.abakus.eremiza.events;

import java.util.EventObject;

/* JADX INFO: loaded from: classes2.dex */
public class ExceptionEventObject extends EventObject {
    private static final long serialVersionUID = 4565489733200682853L;
    private String customMessage;
    private Exception ex;

    public ExceptionEventObject(Object obj, Exception exc, String str) {
        super(obj);
        this.ex = exc;
        this.customMessage = str;
    }

    public Exception getException() {
        return this.ex;
    }

    public String getCustomMessage() {
        return this.customMessage;
    }
}
