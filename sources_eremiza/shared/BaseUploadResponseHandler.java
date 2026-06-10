package pl.net.abakus.eremiza.shared;

import android.content.Context;
import android.os.Handler;
import android.widget.Toast;

import java.io.File;

import pl.net.abakus.eremiza.framework.HttpFileUploadResponse;

/**
 * Shared implementation of HttpFileUploadResponse.
 *
 * Consolidates duplicated uploadResponse() code from:
 * - LoginActivity.uploadResponse()
 * - RegisterActivity.uploadResponse()
 *
 * Both had identical logic:
 *   if (statusCode == 200) {
 *       file.delete();
 *       handler.post(() -> Toast.makeText(context, "Log błędów został przesłany poprawnie", 0).show());
 *   } else {
 *       handler.post(() -> Toast.makeText(context, "UWAGA! Przesyłanie ... (błąd: " + statusCode + ")", 0).show());
 *   }
 */
public class BaseUploadResponseHandler implements HttpFileUploadResponse {

    private final Context context;
    private final Handler handler;

    public BaseUploadResponseHandler(Context context, Handler handler) {
        this.context = context;
        this.handler = handler;
    }

    @Override
    public void uploadResponse(final int statusCode, File file) {
        if (statusCode == 200) {
            file.delete();
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(context, "Log błędów został przesłany poprawnie", 0).show();
                }
            });
        } else {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(context,
                            "UWAGA! Przesyłanie pliku logu błędów nie powiodło się (błąd: " + statusCode + ") SPRÓBUJ PONOWNIE",
                            0).show();
                }
            });
        }
    }
}
