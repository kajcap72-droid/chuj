package pl.net.abakus.eremiza.events;

import java.util.EventObject;
import pl.net.abakus.eremiza.model.GeoPos;

/* JADX INFO: loaded from: classes2.dex */
public class GpxRecordingChangedEventObject extends EventObject {
    private static final long serialVersionUID = -3908246954618926651L;
    private Float distance;
    private GeoPos geoPos;
    private int recordingState;

    public GpxRecordingChangedEventObject(Object obj, int i, Float f) {
        super(obj);
        this.distance = f;
        this.recordingState = i;
    }

    public GpxRecordingChangedEventObject(Object obj, GeoPos geoPos, Float f) {
        super(obj);
        this.geoPos = geoPos;
        this.distance = f;
    }

    public GpxRecordingChangedEventObject(Object obj, GeoPos geoPos, int i, Float f) {
        super(obj);
        this.geoPos = geoPos;
        this.distance = f;
        this.recordingState = i;
    }

    public GeoPos getGeoPos() {
        return this.geoPos;
    }

    public int getRecordingState() {
        return this.recordingState;
    }

    public Float getDistance() {
        return this.distance;
    }
}
