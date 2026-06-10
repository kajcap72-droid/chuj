package pl.net.abakus.eremiza.framework;

import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class ApiSendResponse {
    private JSONObject responseJson;
    private ApiSendStatus sendStatus;

    public ApiSendResponse(int i, JSONObject jSONObject) {
        this.responseJson = jSONObject;
        if (i == 200 || i == 204) {
            this.sendStatus = ApiSendStatus.OK;
            return;
        }
        if (i == 409) {
            this.sendStatus = ApiSendStatus.API_CONFLICT;
            return;
        }
        if (i == 412) {
            this.sendStatus = ApiSendStatus.API_PRECON_FAILED;
            return;
        }
        if (i == 403) {
            this.sendStatus = ApiSendStatus.API_FORBIDDEN;
        } else if (i == 401 || i == 405 || i == 400) {
            this.sendStatus = ApiSendStatus.API_ERROR;
        } else {
            this.sendStatus = ApiSendStatus.NETWORK_ERROR;
        }
    }

    public ApiSendStatus getSendStatus() {
        return this.sendStatus;
    }

    public JSONObject getResponseJson() {
        return this.responseJson;
    }
}
