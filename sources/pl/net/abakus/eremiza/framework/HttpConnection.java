package pl.net.abakus.eremiza.framework;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import okhttp3.OkHttpClient;
import okhttp3.OkUrlFactory;

/* JADX INFO: loaded from: classes2.dex */
public class HttpConnection {
    private static String userAgentVersion;
    private HttpURLConnection conn;
    private String response;
    private int statusCode = TypedValues.Position.TYPE_PERCENT_WIDTH;

    public enum RequestMethod {
        GET,
        POST,
        OPTIONS,
        HEAD,
        PUT,
        DELETE,
        TRACE
    }

    public static void setUserAgentVersion(String str) {
        userAgentVersion = str;
    }

    public void open(String str, RequestMethod requestMethod) throws IOException {
        open(str, requestMethod, Constants.SOCKET_TIMEOUT_MS);
    }

    public void open(String str, RequestMethod requestMethod, int i) throws IOException {
        HttpURLConnection httpURLConnectionOpen = new OkUrlFactory(new OkHttpClient()).open(new URL(str));
        this.conn = httpURLConnectionOpen;
        httpURLConnectionOpen.setReadTimeout(i);
        this.conn.setConnectTimeout(i);
        this.conn.setUseCaches(false);
        this.conn.setDoInput(true);
        this.conn.setDoOutput(requestMethod != RequestMethod.GET);
        this.conn.setRequestMethod(requestMethod.toString());
        this.conn.setRequestProperty("Connection", "close");
        if (Utils.isStringNullOrEmptyOrWhitespace(userAgentVersion)) {
            return;
        }
        this.conn.setRequestProperty("User-Agent", userAgentVersion + " " + System.getProperty("http.agent"));
    }

    public boolean execute() throws IOException {
        HttpURLConnection httpURLConnection = this.conn;
        if (httpURLConnection == null) {
            return false;
        }
        httpURLConnection.setFixedLengthStreamingMode(0);
        this.conn.connect();
        int responseCode = this.conn.getResponseCode();
        this.statusCode = responseCode;
        return responseCode == 200 || responseCode == 204;
    }

    public void close() {
        HttpURLConnection httpURLConnection = this.conn;
        if (httpURLConnection != null) {
            try {
                httpURLConnection.disconnect();
            } catch (Exception e) {
                Utils.log(e, "Błąd zamykania połączenia HTTP: ");
            }
        }
    }

    public void setHeader(String str, String str2) {
        HttpURLConnection httpURLConnection = this.conn;
        if (httpURLConnection != null) {
            httpURLConnection.setRequestProperty(str, str2);
        }
    }

    public int getResponseCode() {
        return this.statusCode;
    }

    public String getResponse() throws IOException {
        InputStream inputStream;
        HttpURLConnection httpURLConnection = this.conn;
        if (httpURLConnection != null && this.response == null) {
            int i = this.statusCode;
            if (i == 200 || i == 204) {
                inputStream = httpURLConnection.getInputStream();
            } else {
                inputStream = httpURLConnection.getErrorStream();
            }
            this.response = Utils.convertStreamToString(inputStream);
        }
        return this.response;
    }

    public boolean send(String str) throws IOException {
        if (this.conn == null || str == null) {
            return false;
        }
        byte[] bytes = str.getBytes("UTF-8");
        this.conn.setFixedLengthStreamingMode(bytes.length);
        this.conn.connect();
        OutputStream outputStream = this.conn.getOutputStream();
        try {
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);
            bufferedOutputStream.write(bytes);
            bufferedOutputStream.flush();
            bufferedOutputStream.close();
            int responseCode = this.conn.getResponseCode();
            this.statusCode = responseCode;
            return responseCode == 200 || responseCode == 204;
        } finally {
            try {
                outputStream.close();
            } catch (Exception e) {
                Utils.log(e, "Błąd zamykania strumienia wyjściowego HTTP: ");
            }
        }
    }

    public boolean send(File file) throws IOException {
        if (this.conn == null || file == null || !file.exists()) {
            return false;
        }
        this.conn.connect();
        OutputStream outputStream = this.conn.getOutputStream();
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);
            BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream);
            Utils.copyStream(bufferedInputStream, bufferedOutputStream);
            bufferedOutputStream.close();
            bufferedInputStream.close();
            int responseCode = this.conn.getResponseCode();
            this.statusCode = responseCode;
            return responseCode == 200 || responseCode == 204;
        } finally {
            try {
                outputStream.close();
                fileInputStream.close();
            } catch (Exception e) {
                Utils.log(e, "Błąd zamykania strumieni HTTP send: ");
            }
        }
    }
}
