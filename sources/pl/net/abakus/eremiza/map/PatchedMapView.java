package pl.net.abakus.eremiza.map;

import android.content.Context;
import android.os.Handler;
import android.util.AttributeSet;
import java.lang.reflect.Field;
import org.mapsforge.map.android.view.MapView;
import org.mapsforge.map.controller.FrameBufferController;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class PatchedMapView extends MapView {
    public PatchedMapView(Context context) {
        super(context);
    }

    public PatchedMapView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // org.mapsforge.map.android.view.MapView, org.mapsforge.map.view.MapView
    public void destroy() {
        try {
            Field declaredField = getClass().getSuperclass().getDeclaredField("layoutHandler");
            Field declaredField2 = getClass().getSuperclass().getDeclaredField("frameBufferController");
            declaredField.setAccessible(true);
            declaredField2.setAccessible(true);
            getTouchGestureHandler().destroy();
            ((Handler) declaredField.get(this)).removeCallbacksAndMessages(null);
            getLayerManager().finish();
            ((FrameBufferController) declaredField2.get(this)).destroy();
            getFrameBuffer().destroy();
            if (getMapScaleBar() != null) {
                getMapScaleBar().destroy();
            }
            getMapZoomControls().destroy();
            getModel().mapViewPosition.destroy();
        } catch (Exception e) {
            Utils.log(e, "Błąd niszczenia PatchedMapView, fallback do super.destroy(): ");
            super.destroy();
        }
    }
}
