package pl.net.abakus.eremiza.framework;

/* JADX INFO: loaded from: classes2.dex */
public class ApiGetResponse {
    private String error;
    private ApiSendStatus result;

    public ApiGetResponse() {
    }

    public ApiGetResponse(ApiSendStatus apiSendStatus) {
        this(apiSendStatus, null);
    }

    public ApiGetResponse(ApiSendStatus apiSendStatus, String str) {
        this.result = apiSendStatus;
        this.error = str;
    }

    public ApiSendStatus getResult() {
        return this.result;
    }

    public void setResult(ApiSendStatus apiSendStatus) {
        this.result = apiSendStatus;
    }

    public void setResult(int i) {
        if (i == 200 || i == 204) {
            this.result = ApiSendStatus.OK;
            return;
        }
        if (i == 409) {
            this.result = ApiSendStatus.API_CONFLICT;
            return;
        }
        if (i == 412) {
            this.result = ApiSendStatus.API_PRECON_FAILED;
            return;
        }
        if (i == 403) {
            this.result = ApiSendStatus.API_FORBIDDEN;
        } else if (i == 401 || i == 405 || i == 400) {
            this.result = ApiSendStatus.API_ERROR;
        } else {
            this.result = ApiSendStatus.NETWORK_ERROR;
        }
    }

    public String getError() {
        return this.error;
    }

    public void setError(String str) {
        this.error = str;
    }
}
