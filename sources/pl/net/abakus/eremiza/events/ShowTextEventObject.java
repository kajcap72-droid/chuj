package pl.net.abakus.eremiza.events;

import java.util.EventObject;

/* JADX INFO: loaded from: classes2.dex */
public class ShowTextEventObject extends EventObject {
    private static final long serialVersionUID = 2555695908893741578L;
    private String textToShow;

    public ShowTextEventObject(Object obj, String str) {
        super(obj);
        this.textToShow = str;
    }

    public String getTextToShow() {
        return this.textToShow;
    }
}
