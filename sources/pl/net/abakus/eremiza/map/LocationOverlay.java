package pl.net.abakus.eremiza.map;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import java.util.concurrent.TimeUnit;
import org.mapsforge.core.graphics.Canvas;
import org.mapsforge.core.graphics.GraphicFactory;
import org.mapsforge.core.graphics.Paint;
import org.mapsforge.core.graphics.Style;
import org.mapsforge.core.model.BoundingBox;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.Point;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.layer.Layer;
import org.mapsforge.map.layer.overlay.Circle;
import org.mapsforge.map.layer.overlay.Marker;
import org.mapsforge.map.model.IMapViewPosition;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class LocationOverlay extends Layer implements LocationListener {
    private static final GraphicFactory GRAPHIC_FACTORY = AndroidGraphicFactory.INSTANCE;
    private boolean centerAtNextFix;
    private final Circle circle;
    private final RotateMarker driveMarker;
    private boolean gpsEnabled;
    private boolean hasLocationPermission;
    private Location lastLocation;
    private final LocationManager locationManager;
    private final IMapViewPosition mapViewPosition;
    private final Marker marker;
    private float minDistance;
    private long minTime;
    private boolean myLocationEnabled;
    private boolean networkEnabled;
    private boolean snapToLocationEnabled;

    @Override // android.location.LocationListener
    public void onStatusChanged(String str, int i, Bundle bundle) {
    }

    public static LatLong locationToLatLong(Location location) {
        return new LatLong(location.getLatitude(), location.getLongitude());
    }

    private static Paint getDefaultCircleFill() {
        return getPaint(GRAPHIC_FACTORY.createColor(48, 0, 0, 255), 0, Style.FILL);
    }

    private static Paint getDefaultCircleStroke() {
        return getPaint(GRAPHIC_FACTORY.createColor(160, 0, 0, 255), 2, Style.STROKE);
    }

    private static Paint getPaint(int i, int i2, Style style) {
        Paint paintCreatePaint = GRAPHIC_FACTORY.createPaint();
        paintCreatePaint.setColor(i);
        paintCreatePaint.setStrokeWidth(i2);
        paintCreatePaint.setStyle(style);
        return paintCreatePaint;
    }

    public LocationOverlay(Context context, IMapViewPosition iMapViewPosition) {
        this(context, iMapViewPosition, getDefaultCircleFill(), getDefaultCircleStroke());
    }

    public LocationOverlay(Context context, IMapViewPosition iMapViewPosition, Paint paint, Paint paint2) {
        this.minDistance = 0.0f;
        this.minTime = 0L;
        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.person);
        Drawable drawable2 = ContextCompat.getDrawable(context, R.drawable.direction_arrow);
        this.mapViewPosition = iMapViewPosition;
        this.locationManager = (LocationManager) context.getSystemService("location");
        this.marker = new Marker(null, AndroidGraphicFactory.convertToBitmap(drawable), 0, 0);
        this.driveMarker = new RotateMarker(null, AndroidGraphicFactory.convertToBitmap(drawable2), 0, 0);
        this.circle = new Circle(null, 0.0f, paint, paint2);
        this.hasLocationPermission = ContextCompat.checkSelfPermission(context, "android.permission.ACCESS_FINE_LOCATION") == 0;
    }

    public synchronized void disableMyLocation() {
        if (this.myLocationEnabled) {
            this.myLocationEnabled = false;
            if (this.hasLocationPermission) {
                try {
                    this.locationManager.removeUpdates(this);
                } catch (SecurityException e) {
                    Utils.log(e);
                }
            }
        }
    }

    @Override // org.mapsforge.map.layer.Layer
    public synchronized void draw(BoundingBox boundingBox, byte b, Canvas canvas, Point point) {
        try {
            try {
            } catch (Exception e) {
                Utils.log(e);
            }
        } catch (NullPointerException e2) {
            Utils.log(e2, "Błąd rysowania LocationOverlay (null): ");
        }
        if (this.myLocationEnabled) {
            this.circle.draw(boundingBox, b, canvas, point);
            Location location = this.lastLocation;
            if (location != null && location.hasBearing()) {
                this.driveMarker.draw(boundingBox, b, canvas, point);
            } else {
                this.marker.draw(boundingBox, b, canvas, point);
            }
        }
    }

    public synchronized boolean enableMyLocation(boolean z) {
        if (!enableBestAvailableProvider()) {
            return false;
        }
        this.centerAtNextFix = z;
        this.circle.setDisplayModel(this.displayModel);
        this.marker.setDisplayModel(this.displayModel);
        this.driveMarker.setDisplayModel(this.displayModel);
        return true;
    }

    public synchronized Location getLastLocation() {
        return this.lastLocation;
    }

    public synchronized boolean isCenterAtNextFix() {
        return this.centerAtNextFix;
    }

    public synchronized boolean isMyLocationEnabled() {
        return this.myLocationEnabled;
    }

    public synchronized boolean isSnapToLocationEnabled() {
        return this.snapToLocationEnabled;
    }

    @Override // org.mapsforge.map.layer.Layer
    public void onDestroy() {
        this.marker.onDestroy();
        this.driveMarker.onDestroy();
    }

    @Override // android.location.LocationListener
    public void onLocationChanged(Location location) {
        synchronized (this) {
            if (TimeUnit.MILLISECONDS.toDays(Math.abs(location.getTime() - System.currentTimeMillis())) >= 7) {
                location.setTime(System.currentTimeMillis());
            }
            this.lastLocation = location;
            LatLong latLongLocationToLatLong = locationToLatLong(location);
            this.marker.setLatLong(latLongLocationToLatLong);
            this.driveMarker.setLatLong(latLongLocationToLatLong);
            this.driveMarker.setRotation(this.lastLocation.getBearing());
            this.circle.setLatLong(latLongLocationToLatLong);
            if (this.lastLocation.hasAccuracy() && this.lastLocation.getAccuracy() != 0.0f) {
                this.circle.setRadius(this.lastLocation.getAccuracy());
            } else {
                this.circle.setRadius(40.0f);
            }
            if (this.centerAtNextFix || this.snapToLocationEnabled) {
                this.centerAtNextFix = false;
                this.mapViewPosition.setCenter(latLongLocationToLatLong);
            }
            requestRedraw();
        }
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

    public void setMinDistance(float f) {
        this.minDistance = f;
    }

    public void setMinTime(long j) {
        this.minTime = j;
    }

    public synchronized void setSnapToLocationEnabled(boolean z) {
        this.snapToLocationEnabled = z;
    }

    /* JADX WARN: Removed duplicated region for block: B:36:0x0072  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x007b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private synchronized boolean enableBestAvailableProvider() throws java.lang.Throwable {
        /*
            r14 = this;
            monitor-enter(r14)
            r14.disableMyLocation()     // Catch: java.lang.Throwable -> L7e
            boolean r0 = r14.hasLocationPermission     // Catch: java.lang.Throwable -> L7e
            r1 = 0
            if (r0 == 0) goto L61
            android.location.LocationManager r0 = r14.locationManager     // Catch: java.lang.Throwable -> L7e
            java.util.List r0 = r0.getProviders(r1)     // Catch: java.lang.Throwable -> L7e
            java.lang.String r2 = "gps"
            boolean r2 = r0.contains(r2)     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            if (r2 == 0) goto L2e
            android.location.LocationManager r2 = r14.locationManager     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            java.lang.String r3 = "gps"
            boolean r2 = r2.isProviderEnabled(r3)     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            r14.gpsEnabled = r2     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            android.location.LocationManager r3 = r14.locationManager     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            java.lang.String r4 = "gps"
            long r5 = r14.minTime     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            float r7 = r14.minDistance     // Catch: java.lang.SecurityException -> L5b java.lang.Throwable -> L7e
            r8 = r14
            r3.requestLocationUpdates(r4, r5, r7, r8)     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            goto L2f
        L2e:
            r8 = r14
        L2f:
            boolean r2 = r8.gpsEnabled     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            if (r2 != 0) goto L66
            java.lang.String r2 = "network"
            boolean r0 = r0.contains(r2)     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            if (r0 == 0) goto L66
            android.location.LocationManager r0 = r8.locationManager     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            java.lang.String r2 = "network"
            boolean r0 = r0.isProviderEnabled(r2)     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            r8.networkEnabled = r0     // Catch: java.lang.SecurityException -> L59 java.lang.Throwable -> L82
            r13 = r8
            android.location.LocationManager r8 = r13.locationManager     // Catch: java.lang.Throwable -> L53 java.lang.SecurityException -> L56
            java.lang.String r9 = "network"
            long r10 = r13.minTime     // Catch: java.lang.Throwable -> L53 java.lang.SecurityException -> L56
            float r12 = r13.minDistance     // Catch: java.lang.Throwable -> L53 java.lang.SecurityException -> L56
            r8.requestLocationUpdates(r9, r10, r12, r13)     // Catch: java.lang.Throwable -> L53 java.lang.SecurityException -> L56
            r8 = r13
            goto L66
        L53:
            r0 = move-exception
            r8 = r13
            goto L80
        L56:
            r0 = move-exception
            r8 = r13
            goto L5d
        L59:
            r0 = move-exception
            goto L5d
        L5b:
            r0 = move-exception
            r8 = r14
        L5d:
            pl.net.abakus.eremiza.framework.Utils.log(r0)     // Catch: java.lang.Throwable -> L82
            goto L66
        L61:
            r8 = r14
            r8.gpsEnabled = r1     // Catch: java.lang.Throwable -> L82
            r8.networkEnabled = r1     // Catch: java.lang.Throwable -> L82
        L66:
            boolean r0 = r8.gpsEnabled     // Catch: java.lang.Throwable -> L82
            r2 = 1
            if (r0 != 0) goto L72
            boolean r3 = r8.networkEnabled     // Catch: java.lang.Throwable -> L82
            if (r3 == 0) goto L70
            goto L72
        L70:
            r3 = r1
            goto L73
        L72:
            r3 = r2
        L73:
            r8.myLocationEnabled = r3     // Catch: java.lang.Throwable -> L82
            if (r0 != 0) goto L7b
            boolean r0 = r8.networkEnabled     // Catch: java.lang.Throwable -> L82
            if (r0 == 0) goto L7c
        L7b:
            r1 = r2
        L7c:
            monitor-exit(r14)
            return r1
        L7e:
            r0 = move-exception
            r8 = r14
        L80:
            monitor-exit(r14)     // Catch: java.lang.Throwable -> L82
            throw r0
        L82:
            r0 = move-exception
            goto L80
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.map.LocationOverlay.enableBestAvailableProvider():boolean");
    }
}
