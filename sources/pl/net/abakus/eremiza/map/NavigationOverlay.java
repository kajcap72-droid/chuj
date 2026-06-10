package pl.net.abakus.eremiza.map;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import java.util.Locale;
import java.util.Random;
import org.mapsforge.core.graphics.GraphicFactory;
import org.mapsforge.core.graphics.Paint;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.map.layer.overlay.Polyline;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationOverlay extends Polyline implements LocationListener {
    private int distance;
    private TextView distanceTextView;
    private boolean gpsEnabled;
    private boolean hasLocationPermission;
    private LocationManager locationManager;
    private boolean navigationEnabled;
    private boolean networkEnabled;
    private long nextTimeCostMillis;
    private String timeCost;

    @Override // android.location.LocationListener
    public void onStatusChanged(String str, int i, Bundle bundle) {
    }

    public NavigationOverlay(Context context, Paint paint, GraphicFactory graphicFactory, TextView textView) {
        super(paint, graphicFactory);
        this.distanceTextView = textView;
        textView.setTextColor(SupportMenu.CATEGORY_MASK);
        this.distanceTextView.setShadowLayer(2.0f, 1.0f, 1.0f, -1);
        this.locationManager = (LocationManager) context.getSystemService("location");
        this.hasLocationPermission = ContextCompat.checkSelfPermission(context, "android.permission.ACCESS_FINE_LOCATION") == 0;
    }

    public void setStartPoint(LatLong latLong) {
        if (getLatLongs().size() > 0) {
            getLatLongs().set(0, latLong);
        } else {
            getLatLongs().add(latLong);
        }
        if (getLatLongs().size() == 2 && getLatLongs().get(0).compareTo(getLatLongs().get(1)) != 0) {
            int iCalculateDistance = Utils.calculateDistance(getLatLongs().get(0), getLatLongs().get(1));
            this.distance = iCalculateDistance;
            if (iCalculateDistance > 1000) {
                this.distanceTextView.setText(String.format(Locale.getDefault(), "%.2f", Float.valueOf(this.distance / 1000.0f)) + "km" + (Utils.isStringNullOrEmpty(this.timeCost) ? "" : "\n" + this.timeCost));
            } else {
                this.distanceTextView.setText(Integer.toString(this.distance) + "m" + (Utils.isStringNullOrEmpty(this.timeCost) ? "" : "\n" + this.timeCost));
            }
            requestRedraw();
            if (System.currentTimeMillis() > this.nextTimeCostMillis) {
                this.nextTimeCostMillis = System.currentTimeMillis() + ((long) getRandom(40, 60));
                new GetTimeCostTask().execute(new Void[0]);
                return;
            }
            return;
        }
        this.distanceTextView.setText("");
    }

    public void setDestinationPoint(LatLong latLong) {
        if (getLatLongs().size() > 1) {
            getLatLongs().set(1, latLong);
        } else {
            getLatLongs().add(latLong);
        }
        if (getLatLongs().size() == 2 && getLatLongs().get(0).compareTo(getLatLongs().get(1)) != 0) {
            int iCalculateDistance = Utils.calculateDistance(getLatLongs().get(0), getLatLongs().get(1));
            this.distance = iCalculateDistance;
            if (iCalculateDistance > 1000) {
                this.distanceTextView.setText(String.format(Locale.getDefault(), "%.2f", Float.valueOf(this.distance / 1000.0f)) + "km" + (Utils.isStringNullOrEmpty(this.timeCost) ? "" : "\n" + this.timeCost));
            } else {
                this.distanceTextView.setText(Integer.toString(this.distance) + "m" + (Utils.isStringNullOrEmpty(this.timeCost) ? "" : "\n" + this.timeCost));
            }
            requestRedraw();
            if (System.currentTimeMillis() > this.nextTimeCostMillis) {
                this.nextTimeCostMillis = System.currentTimeMillis() + ((long) getRandom(40, 60));
                new GetTimeCostTask().execute(new Void[0]);
                return;
            }
            return;
        }
        this.distanceTextView.setText("");
    }

    public synchronized void disableNavigation() {
        if (this.navigationEnabled) {
            this.navigationEnabled = false;
            if (this.hasLocationPermission) {
                try {
                    this.locationManager.removeUpdates(this);
                } catch (SecurityException e) {
                    Utils.log(e);
                }
            }
            this.distanceTextView.setText("");
        }
    }

    public synchronized boolean enableNavigation() {
        return enableBestAvailableProvider();
    }

    @Override // android.location.LocationListener
    public void onLocationChanged(Location location) {
        setStartPoint(LocationOverlay.locationToLatLong(location));
    }

    @Override // android.location.LocationListener
    public void onProviderDisabled(String str) throws Throwable {
        if (("gps".equals(str) && this.gpsEnabled) || ("network".equals(str) && this.networkEnabled)) {
            enableBestAvailableProvider();
        }
    }

    @Override // android.location.LocationListener
    public void onProviderEnabled(String str) throws Throwable {
        enableBestAvailableProvider();
    }

    /* JADX WARN: Removed duplicated region for block: B:36:0x0070  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x0079  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private synchronized boolean enableBestAvailableProvider() throws java.lang.Throwable {
        /*
            r14 = this;
            monitor-enter(r14)
            r14.disableNavigation()     // Catch: java.lang.Throwable -> L7c
            boolean r0 = r14.hasLocationPermission     // Catch: java.lang.Throwable -> L7c
            r1 = 0
            if (r0 == 0) goto L5f
            android.location.LocationManager r0 = r14.locationManager     // Catch: java.lang.Throwable -> L7c
            java.util.List r0 = r0.getProviders(r1)     // Catch: java.lang.Throwable -> L7c
            java.lang.String r2 = "gps"
            boolean r2 = r0.contains(r2)     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L7c
            if (r2 == 0) goto L2d
            android.location.LocationManager r2 = r14.locationManager     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L7c
            java.lang.String r3 = "gps"
            boolean r2 = r2.isProviderEnabled(r3)     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L7c
            r14.gpsEnabled = r2     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L7c
            android.location.LocationManager r3 = r14.locationManager     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L7c
            java.lang.String r4 = "gps"
            r5 = 0
            r7 = 0
            r8 = r14
            r3.requestLocationUpdates(r4, r5, r7, r8)     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            goto L2e
        L2d:
            r8 = r14
        L2e:
            boolean r2 = r8.gpsEnabled     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            if (r2 != 0) goto L64
            java.lang.String r2 = "network"
            boolean r0 = r0.contains(r2)     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            if (r0 == 0) goto L64
            android.location.LocationManager r0 = r8.locationManager     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            java.lang.String r2 = "network"
            boolean r0 = r0.isProviderEnabled(r2)     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            r8.networkEnabled = r0     // Catch: java.lang.SecurityException -> L57 java.lang.Throwable -> L80
            r13 = r8
            android.location.LocationManager r8 = r13.locationManager     // Catch: java.lang.Throwable -> L51 java.lang.SecurityException -> L54
            java.lang.String r9 = "network"
            r10 = 0
            r12 = 0
            r8.requestLocationUpdates(r9, r10, r12, r13)     // Catch: java.lang.Throwable -> L51 java.lang.SecurityException -> L54
            r8 = r13
            goto L64
        L51:
            r0 = move-exception
            r8 = r13
            goto L7e
        L54:
            r0 = move-exception
            r8 = r13
            goto L5b
        L57:
            r0 = move-exception
            goto L5b
        L59:
            r0 = move-exception
            r8 = r14
        L5b:
            pl.net.abakus.eremiza.framework.Utils.log(r0)     // Catch: java.lang.Throwable -> L80
            goto L64
        L5f:
            r8 = r14
            r8.gpsEnabled = r1     // Catch: java.lang.Throwable -> L80
            r8.networkEnabled = r1     // Catch: java.lang.Throwable -> L80
        L64:
            boolean r0 = r8.gpsEnabled     // Catch: java.lang.Throwable -> L80
            r2 = 1
            if (r0 != 0) goto L70
            boolean r3 = r8.networkEnabled     // Catch: java.lang.Throwable -> L80
            if (r3 == 0) goto L6e
            goto L70
        L6e:
            r3 = r1
            goto L71
        L70:
            r3 = r2
        L71:
            r8.navigationEnabled = r3     // Catch: java.lang.Throwable -> L80
            if (r0 != 0) goto L79
            boolean r0 = r8.networkEnabled     // Catch: java.lang.Throwable -> L80
            if (r0 == 0) goto L7a
        L79:
            r1 = r2
        L7a:
            monitor-exit(r14)
            return r1
        L7c:
            r0 = move-exception
            r8 = r14
        L7e:
            monitor-exit(r14)     // Catch: java.lang.Throwable -> L80
            throw r0
        L80:
            r0 = move-exception
            goto L7e
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.map.NavigationOverlay.enableBestAvailableProvider():boolean");
    }

    private int getRandom(int i, int i2) {
        Random random = new Random();
        int i3 = i2 + 1;
        int iNextInt = random.nextInt(i3);
        while (iNextInt < i) {
            iNextInt = random.nextInt(i3);
        }
        return iNextInt * 1000;
    }

    private class GetTimeCostTask extends AsyncTask<Void, Void, String> {
        private GetTimeCostTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... voidArr) {
            if (NavigationOverlay.this.getLatLongs() == null || NavigationOverlay.this.getLatLongs().size() != 2) {
                return null;
            }
            try {
                Long timeCost = new GeocoderAbakus(Operations.getInstance().getCurrentUser()).getTimeCost(NavigationOverlay.this.getLatLongs().get(0).latitude, NavigationOverlay.this.getLatLongs().get(0).longitude, NavigationOverlay.this.getLatLongs().get(1).latitude, NavigationOverlay.this.getLatLongs().get(1).longitude);
                if (timeCost == null || timeCost.longValue() <= 0) {
                    return null;
                }
                if (timeCost.longValue() / 60 < 60) {
                    return (timeCost.longValue() / 60) + " min.";
                }
                return (timeCost.longValue() / 3600) + " godz.\n" + ((timeCost.longValue() % 3600) / 60) + " min.";
            } catch (Exception e) {
                Utils.log(e);
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            NavigationOverlay.this.timeCost = str;
            if (NavigationOverlay.this.navigationEnabled) {
                if (NavigationOverlay.this.distance > 1000) {
                    NavigationOverlay.this.distanceTextView.setText(String.format(Locale.getDefault(), "%.2f", Float.valueOf(NavigationOverlay.this.distance / 1000.0f)) + "km" + (Utils.isStringNullOrEmpty(NavigationOverlay.this.timeCost) ? "" : "\n" + NavigationOverlay.this.timeCost));
                } else {
                    NavigationOverlay.this.distanceTextView.setText(Integer.toString(NavigationOverlay.this.distance) + "m" + (Utils.isStringNullOrEmpty(NavigationOverlay.this.timeCost) ? "" : "\n" + NavigationOverlay.this.timeCost));
                }
            }
        }
    }
}
