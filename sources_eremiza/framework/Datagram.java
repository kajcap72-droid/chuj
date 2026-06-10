package pl.net.abakus.eremiza.framework;

import com.google.gson.GsonBuilder;
import pl.net.abakus.eremiza.framework.HttpConnection;

/* JADX INFO: loaded from: classes2.dex */
public class Datagram {
    private String apiUri;
    private String errorText;
    private OnProcessedListener processedListener;
    private HttpConnection.RequestMethod requestMethod;
    private Object serializableObject;
    private String successText;

    public interface OnProcessedListener {
        void onProcessed(Datagram datagram, ApiSendResponse apiSendResponse);
    }

    public Datagram() {
    }

    public Datagram(HttpConnection.RequestMethod requestMethod, String str, Object obj, String str2, String str3) {
        this(requestMethod, str, obj, str2, str3, null);
    }

    public Datagram(HttpConnection.RequestMethod requestMethod, String str, Object obj, String str2, String str3, OnProcessedListener onProcessedListener) {
        this.requestMethod = requestMethod;
        this.apiUri = str;
        this.serializableObject = obj;
        this.successText = str2;
        this.errorText = str3;
        this.processedListener = onProcessedListener;
    }

    public HttpConnection.RequestMethod getRequestMethod() {
        return this.requestMethod;
    }

    public String getApiUri() {
        return this.apiUri;
    }

    public String getJsonData() {
        if (this.serializableObject != null) {
            return new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().toJson(this.serializableObject);
        }
        return "";
    }

    public Object getSerializableObject() {
        return this.serializableObject;
    }

    public String getSuccessText() {
        return this.successText;
    }

    public void setSuccessText(String str) {
        this.successText = str;
    }

    public String getErrorText() {
        return this.errorText;
    }

    public void setErrorText(String str) {
        this.errorText = str;
    }

    public OnProcessedListener getProcessedListener() {
        return this.processedListener;
    }
}
