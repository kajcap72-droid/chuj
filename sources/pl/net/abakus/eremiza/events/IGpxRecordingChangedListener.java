package pl.net.abakus.eremiza.events;

import java.util.EventListener;

/* JADX INFO: loaded from: classes2.dex */
public interface IGpxRecordingChangedListener extends EventListener {
    void onGpxRecordingStateChanged(GpxRecordingChangedEventObject gpxRecordingChangedEventObject);

    void onGpxTrackPointAdded(GpxRecordingChangedEventObject gpxRecordingChangedEventObject);
}
