package pl.net.abakus.eremiza.map;

import android.app.Fragment;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.MapPosition;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.android.util.AndroidPreferences;
import org.mapsforge.map.android.view.MapView;
import org.mapsforge.map.datastore.MapDataStore;
import org.mapsforge.map.layer.Layer;
import org.mapsforge.map.layer.cache.TileCache;
import org.mapsforge.map.layer.hills.HillsRenderConfig;
import org.mapsforge.map.layer.labels.LabelStore;
import org.mapsforge.map.layer.renderer.TileRendererLayer;
import org.mapsforge.map.model.IMapViewPosition;
import org.mapsforge.map.model.common.PreferencesFacade;
import org.mapsforge.map.reader.MapFile;
import org.mapsforge.map.rendertheme.XmlRenderTheme;
import org.mapsforge.map.rendertheme.XmlRenderThemeStyleMenu;

/* JADX INFO: loaded from: classes2.dex */
public abstract class MapViewerTemplate extends Fragment {
    protected MapView mapView;
    protected PreferencesFacade preferencesFacade;
    protected XmlRenderThemeStyleMenu renderThemeStyleMenu;
    protected List<TileCache> tileCaches = new ArrayList();

    protected abstract void createLayers();

    protected abstract void createTileCaches();

    protected void destroyControls() {
    }

    protected HillsRenderConfig getHillsRenderConfig() {
        return null;
    }

    protected abstract int getLayoutId();

    protected abstract String getMapFileName();

    protected abstract int getMapViewId();

    protected float getMaxTextWidthFactor() {
        return 0.7f;
    }

    protected abstract XmlRenderTheme getRenderTheme();

    protected float getScreenRatio() {
        return 1.0f;
    }

    protected byte getZoomLevelDefault() {
        return (byte) 16;
    }

    protected byte getZoomLevelMax() {
        return (byte) 18;
    }

    protected byte getZoomLevelMin() {
        return (byte) 6;
    }

    protected boolean hasZoomControls() {
        return true;
    }

    protected boolean isZoomControlsAutoHide() {
        return true;
    }

    protected void createControls(View view) {
        initializePosition(this.mapView.getModel().mapViewPosition);
    }

    protected void createMapViews(View view) {
        MapView mapView = getMapView(view);
        this.mapView = mapView;
        mapView.getModel().init(this.preferencesFacade);
        this.mapView.setClickable(true);
        this.mapView.getMapScaleBar().setVisible(true);
        this.mapView.setBuiltInZoomControls(hasZoomControls());
        this.mapView.getMapZoomControls().setAutoHide(isZoomControlsAutoHide());
        this.mapView.getMapZoomControls().setZoomLevelMin(getZoomLevelMin());
        this.mapView.getMapZoomControls().setZoomLevelMax(getZoomLevelMax());
    }

    protected void createSharedPreferences() {
        this.preferencesFacade = new AndroidPreferences(getActivity().getSharedPreferences(getPersistableId(), 0));
    }

    protected MapPosition getDefaultInitialPosition() {
        return new MapPosition(new LatLong(0.0d, 0.0d), getZoomLevelDefault());
    }

    protected MapPosition getInitialPosition() {
        MapDataStore mapFile = getMapFile();
        if (mapFile.startPosition() != null) {
            Byte bStartZoomLevel = mapFile.startZoomLevel();
            if (bStartZoomLevel == null) {
                bStartZoomLevel = (byte) 16;
            }
            return new MapPosition(mapFile.startPosition(), bStartZoomLevel.byteValue());
        }
        return getDefaultInitialPosition();
    }

    protected File getMapFileDirectory() {
        return Environment.getExternalStorageDirectory();
    }

    protected MapDataStore getMapFile() {
        return new MapFile(new File(getMapFileDirectory(), getMapFileName()));
    }

    protected boolean getMapFileExists() {
        return new File(getMapFileDirectory(), getMapFileName()).exists();
    }

    protected String getPersistableId() {
        return getClass().getSimpleName();
    }

    protected IMapViewPosition initializePosition(IMapViewPosition iMapViewPosition) {
        if (iMapViewPosition.getCenter().equals(new LatLong(0.0d, 0.0d))) {
            iMapViewPosition.setMapPosition(getInitialPosition());
        }
        iMapViewPosition.setZoomLevelMax(getZoomLevelMax());
        iMapViewPosition.setZoomLevelMin(getZoomLevelMin());
        return iMapViewPosition;
    }

    protected void checkPermissionsAndCreateLayersAndControls(View view) {
        createLayers();
        createControls(view);
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        createSharedPreferences();
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(getLayoutId(), viewGroup, false);
        createMapViews(viewInflate);
        createTileCaches();
        checkPermissionsAndCreateLayersAndControls(viewInflate);
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onPause() {
        this.mapView.getModel().save(this.preferencesFacade);
        this.preferencesFacade.save();
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        LabelStore labelStore;
        destroyControls();
        for (Layer layer : this.mapView.getLayerManager().getLayers()) {
            this.mapView.getLayerManager().getLayers().remove(layer);
            layer.onDestroy();
            if ((layer instanceof TileRendererLayer) && (labelStore = ((TileRendererLayer) layer).getLabelStore()) != null) {
                labelStore.clear();
            }
        }
        this.mapView.destroy();
        this.tileCaches.clear();
        AndroidGraphicFactory.clearResourceMemoryCache();
        super.onDestroyView();
    }

    protected void purgeTileCaches() {
        Iterator<TileCache> it = this.tileCaches.iterator();
        while (it.hasNext()) {
            it.next().purge();
        }
        this.tileCaches.clear();
    }

    protected void redrawLayers() {
        this.mapView.getLayerManager().redrawLayers();
    }

    protected MapView getMapView(View view) {
        return (MapView) view.findViewById(getMapViewId());
    }
}
