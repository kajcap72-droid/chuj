package pl.net.abakus.eremiza.framework;

import android.util.Base64;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import okhttp3.OkHttpClient;
import okhttp3.OkUrlFactory;

/* JADX INFO: loaded from: classes2.dex */
public class HttpFileUpload implements Runnable {
    private static final int MaxBufferSize = 1048576;
    private String auth;
    private URL connectURL;
    private File file;
    private String fileName;
    private HttpFileUploadResponse response;

    public HttpFileUpload(String str, File file, String str2, HttpFileUploadResponse httpFileUploadResponse) {
        try {
            this.file = file;
            this.fileName = str2;
            this.response = httpFileUploadResponse;
            this.connectURL = new URL(str);
        } catch (Exception e) {
            Utils.log(e, "Błąd inicjalizacji HttpFileUpload: ");
        }
    }

    public HttpFileUpload(String str, File file, String str2, String str3, String str4, HttpFileUploadResponse httpFileUploadResponse) {
        this(str, file, str2, httpFileUploadResponse);
        String str5 = str3 + ":" + str4;
        this.auth = str5;
        this.auth = Base64.encodeToString(str5.getBytes(), 2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r2v1 */
    /* JADX WARN: Type inference failed for: r2v10 */
    /* JADX WARN: Type inference failed for: r2v11 */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v13 */
    /* JADX WARN: Type inference failed for: r2v14 */
    /* JADX WARN: Type inference failed for: r2v15 */
    /* JADX WARN: Type inference failed for: r2v19, types: [java.io.DataOutputStream] */
    /* JADX WARN: Type inference failed for: r2v2 */
    /* JADX WARN: Type inference failed for: r2v20 */
    /* JADX WARN: Type inference failed for: r2v21 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v23 */
    /* JADX WARN: Type inference failed for: r2v24 */
    /* JADX WARN: Type inference failed for: r2v3 */
    /* JADX WARN: Type inference failed for: r2v4 */
    /* JADX WARN: Type inference failed for: r2v5, types: [java.io.DataOutputStream] */
    /* JADX WARN: Type inference failed for: r2v6, types: [java.io.DataOutputStream] */
    /* JADX WARN: Type inference failed for: r2v7, types: [java.io.DataOutputStream] */
    /* JADX WARN: Type inference failed for: r2v8 */
    /* JADX WARN: Type inference failed for: r2v9, types: [java.io.DataOutputStream] */
    @Override // java.lang.Runnable
    public void run() throws Throwable {
        ?? dataOutputStream = "Basic ";
        FileInputStream fileInputStream = null;
        fileInputStream = null;
        fileInputStream = null;
        fileInputStream = null;
        try {
            try {
                try {
                    FileInputStream fileInputStream2 = new FileInputStream(this.file);
                    try {
                        HttpURLConnection httpURLConnectionOpen = new OkUrlFactory(new OkHttpClient()).open(this.connectURL);
                        httpURLConnectionOpen.setDoInput(true);
                        httpURLConnectionOpen.setDoOutput(true);
                        httpURLConnectionOpen.setUseCaches(false);
                        httpURLConnectionOpen.setRequestMethod("POST");
                        httpURLConnectionOpen.setRequestProperty("Connection", "Keep-Alive");
                        httpURLConnectionOpen.setRequestProperty("Content-Type", "multipart/form-data;boundary=*****");
                        httpURLConnectionOpen.setRequestProperty("Authorization", "Basic " + this.auth);
                        dataOutputStream = new DataOutputStream(httpURLConnectionOpen.getOutputStream());
                        try {
                            dataOutputStream.writeBytes("--*****\r\n");
                            dataOutputStream.writeBytes("Content-Disposition: form-data; name=\"userfile\";filename=\"" + this.fileName + "\"\r\n");
                            dataOutputStream.writeBytes("\r\n");
                            int iMin = Math.min(fileInputStream2.available(), 1048576);
                            byte[] bArr = new byte[iMin];
                            int i = fileInputStream2.read(bArr, 0, iMin);
                            while (i > 0) {
                                dataOutputStream.write(bArr, 0, iMin);
                                iMin = Math.min(fileInputStream2.available(), 1048576);
                                i = fileInputStream2.read(bArr, 0, iMin);
                            }
                            dataOutputStream.writeBytes("\r\n");
                            dataOutputStream.writeBytes("--*****--\r\n");
                            this.response.uploadResponse(httpURLConnectionOpen.getResponseCode(), this.file);
                            try {
                                fileInputStream2.close();
                            } catch (Exception e) {
                                Utils.log(e, "Błąd zamykania strumienia pliku: ");
                            }
                            dataOutputStream.flush();
                            dataOutputStream = dataOutputStream;
                            fileInputStream = bArr;
                        } catch (MalformedURLException e2) {
                            e = e2;
                            fileInputStream = fileInputStream2;
                            dataOutputStream = dataOutputStream;
                            Utils.log(e, "Send exception log URL error: ");
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                } catch (Exception e3) {
                                    Utils.log(e3, "Błąd zamykania strumienia po URL error: ");
                                }
                            }
                            if (dataOutputStream != 0) {
                                dataOutputStream.flush();
                                dataOutputStream = dataOutputStream;
                                fileInputStream = fileInputStream;
                            }
                        } catch (Exception e4) {
                            e = e4;
                            fileInputStream = fileInputStream2;
                            dataOutputStream = dataOutputStream;
                            this.response.uploadResponse(-1, this.file);
                            Utils.log(e, "Send exception log IO error: ");
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                } catch (Exception e5) {
                                    Utils.log(e5, "Błąd zamykania strumienia po IO error: ");
                                }
                            }
                            if (dataOutputStream != 0) {
                                dataOutputStream.flush();
                                dataOutputStream = dataOutputStream;
                                fileInputStream = fileInputStream;
                            }
                        } catch (Throwable th) {
                            th = th;
                            fileInputStream = fileInputStream2;
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                } catch (Exception e6) {
                                    Utils.log(e6, "Błąd zamykania strumienia w finally: ");
                                }
                            }
                            if (dataOutputStream == 0) {
                                throw th;
                            }
                            try {
                                dataOutputStream.flush();
                                dataOutputStream.close();
                                throw th;
                            } catch (Exception e7) {
                                Utils.log(e7, "Błąd zamykania DataOutputStream: ");
                                throw th;
                            }
                        }
                    } catch (MalformedURLException e8) {
                        e = e8;
                        dataOutputStream = 0;
                    } catch (Exception e9) {
                        e = e9;
                        dataOutputStream = 0;
                    } catch (Throwable th2) {
                        th = th2;
                        dataOutputStream = 0;
                    }
                } catch (Throwable th3) {
                    th = th3;
                }
            } catch (MalformedURLException e10) {
                e = e10;
                dataOutputStream = 0;
            } catch (Exception e11) {
                e = e11;
                dataOutputStream = 0;
            } catch (Throwable th4) {
                th = th4;
                dataOutputStream = 0;
            }
            dataOutputStream.close();
        } catch (Exception e12) {
            Utils.log(e12, "Błąd wysyłania pliku: ");
        }
    }
}
