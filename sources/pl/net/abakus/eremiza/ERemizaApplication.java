package pl.net.abakus.eremiza;

import android.app.Application;
import org.mapsforge.core.util.Parameters;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class ERemizaApplication extends Application {
    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        AndroidGraphicFactory.createInstance(this);
        Parameters.SQUARE_FRAME_BUFFER = false;
        try {
            Utils.setExternalFilesDir(getExternalFilesDir(null).getAbsolutePath());
        } catch (Exception e) {
            Utils.setExternalFilesDir(getFilesDir().getAbsolutePath());
            Utils.log(e);
        }
        try {
            HttpConnection.setUserAgentVersion(getString(R.string.app_name).replace(' ', '_') + "/" + getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        } catch (Exception e2) {
            Utils.log(e2);
        }
    }
}
