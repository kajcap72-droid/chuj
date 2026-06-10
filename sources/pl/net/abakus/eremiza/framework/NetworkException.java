package pl.net.abakus.eremiza.framework;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkException extends Exception {
    private static final long serialVersionUID = -4999492667939520493L;
    private int statusCode;

    public NetworkException(String str, int i) {
        super(str);
        this.statusCode = i;
    }

    public int getStatusCode() {
        return this.statusCode;
    }
}
