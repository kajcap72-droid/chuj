package pl.net.abakus.eremiza.events;

import android.location.Location;
import java.util.EventObject;

/* JADX INFO: loaded from: classes2.dex */
public class LocationEventObject extends EventObject {
    private static final long serialVersionUID = 2712265519452150561L;
    private Location gpsData;
    private int reportingState;

    public LocationEventObject(Object obj, Location location, int i) {
        super(obj);
        this.gpsData = location;
        this.reportingState = i;
    }

    public Location getGpsData() {
        return this.gpsData;
    }

    public int getReportingState() {
        return this.reportingState;
    }
}
