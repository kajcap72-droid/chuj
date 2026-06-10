package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.InputDeviceCompat;
import java.io.File;
import java.io.FilenameFilter;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import org.mapsforge.core.graphics.Paint;
import org.mapsforge.core.graphics.Style;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.MapPosition;
import org.mapsforge.core.model.Point;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.android.rendertheme.AssetsRenderTheme;
import org.mapsforge.map.android.util.AndroidUtil;
import org.mapsforge.map.datastore.MapDataStore;
import org.mapsforge.map.datastore.MultiMapDataStore;
import org.mapsforge.map.layer.Layer;
import org.mapsforge.map.layer.Layers;
import org.mapsforge.map.layer.cache.TileCache;
import org.mapsforge.map.layer.download.TileDownloadLayer;
import org.mapsforge.map.layer.overlay.Polyline;
import org.mapsforge.map.layer.renderer.TileRendererLayer;
import org.mapsforge.map.model.DisplayModel;
import org.mapsforge.map.reader.MapFile;
import org.mapsforge.map.rendertheme.XmlRenderTheme;
import org.mapsforge.map.rendertheme.XmlRenderThemeMenuCallback;
import org.mapsforge.map.rendertheme.XmlRenderThemeStyleLayer;
import org.mapsforge.map.rendertheme.XmlRenderThemeStyleMenu;
import org.mapsforge.map.scalebar.MetricUnitAdapter;
import pl.net.abakus.eremiza.AlarmsFragment;
import pl.net.abakus.eremiza.controls.AbaSlidingDrawer;
import pl.net.abakus.eremiza.events.GpxRecordingChangedEventObject;
import pl.net.abakus.eremiza.events.IGpxRecordingChangedListener;
import pl.net.abakus.eremiza.events.IStatusSentListener;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.StatusEventObject;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.AlarmManager;
import pl.net.abakus.eremiza.framework.ApiGetResponse;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.map.GeocoderAbakus;
import pl.net.abakus.eremiza.map.InfoMarker;
import pl.net.abakus.eremiza.map.LocationOverlay;
import pl.net.abakus.eremiza.map.MapNearestHydrantsActivity;
import pl.net.abakus.eremiza.map.MapSisPositionActivity;
import pl.net.abakus.eremiza.map.MapViewerTemplate;
import pl.net.abakus.eremiza.map.NavigationOverlay;
import pl.net.abakus.eremiza.map.RotateMarker;
import pl.net.abakus.eremiza.map.TmsTileSource;
import pl.net.abakus.eremiza.map.WmsTileSource;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.Gps;
import pl.net.abakus.eremiza.model.HydrantDescription;
import pl.net.abakus.eremiza.model.Status;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class MapFragment extends MapViewerTemplate implements XmlRenderThemeMenuCallback {
    private static final String DRAWER_OPENED = "drawer_opened";
    private static final int HYDRANT_POSITION_REQUEST = 2;
    private static final int SIS_POSITION_REQUEST = 1;
    private static boolean childActivityRunning = false;
    private static boolean wasFollowLocationEnabled = true;
    private AlarmsFragment.AlarmCallbacks activityCallbacks;
    private Alarm alarmData;
    private AlarmManager alarmManager;
    private InfoMarker alarmMarker;
    private TileDownloadLayer areasLayer;
    private Button buttonAlarmNavigation;
    private Button buttonEvent2;
    private Button buttonEvent3;
    private Button buttonEvent4;
    private Button buttonEvent5;
    private Button buttonFollow;
    private Button buttonHydrantPosition;
    private Button buttonRecordGpx;
    private Button buttonSisPosition;
    private Button buttonZoomIn;
    private Button buttonZoomOut;
    private AlertDialog dialog;
    private TileDownloadLayer emergencyLayer;
    private Polyline gpxTrackOverlay;
    private Handler handler;
    private boolean hasAlarmAddPermisssion;
    private boolean hasFiremanPositionPermisssion;
    private boolean hasLocationPermission;
    private boolean hasVehiclePositionPermisssion;
    private LocationManager locationManager;
    private LocationOverlay locationOverlay;
    private TileDownloadLayer mainLayer;
    private NavigationOverlay navigationOverlay;
    private boolean offlineMode;
    private SharedPreferences prefs;
    private boolean sisAutoRefreshEnabled;
    private int sisAutoRefreshInterval;
    private Timer sisAutoRefreshTimer;
    private List<Layer> sisMarkerList;
    private ArrayList<Gps> sisPositionsList;
    private AbaSlidingDrawer statusesDrawer;
    private TextView textViewAlarmDistance;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
    private IStatusSentListener statusSentListener = new IStatusSentListener() { // from class: pl.net.abakus.eremiza.MapFragment.19
        @Override // pl.net.abakus.eremiza.events.IStatusSentListener
        public void onNewStatusSent(final StatusEventObject statusEventObject) {
            MapFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.19.1
                @Override // java.lang.Runnable
                public void run() {
                    if (statusEventObject.getStatus() != null) {
                        MapFragment.this.changeButtonState(statusEventObject.getStatus().getStatusEvent(), statusEventObject.getSendStatus() == ApiSendStatus.OK ? StatusState.SET : StatusState.ERROR);
                    } else {
                        MapFragment.this.checkButtonStates();
                    }
                }
            });
        }
    };
    public IGpxRecordingChangedListener gpxRecordingChangedListener = new IGpxRecordingChangedListener() { // from class: pl.net.abakus.eremiza.MapFragment.20
        @Override // pl.net.abakus.eremiza.events.IGpxRecordingChangedListener
        public void onGpxTrackPointAdded(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
            MapFragment.this.gpxTrackOverlay.getLatLongs().add(new LatLong(gpxRecordingChangedEventObject.getGeoPos().getLatitude(), gpxRecordingChangedEventObject.getGeoPos().getLongitude()));
        }

        @Override // pl.net.abakus.eremiza.events.IGpxRecordingChangedListener
        public void onGpxRecordingStateChanged(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
            if (MapFragment.this.buttonZoomIn == null || MapFragment.this.buttonZoomOut == null) {
                MapFragment.this.buttonRecordGpx.setBackgroundResource(gpxRecordingChangedEventObject.getRecordingState() == 1 ? R.drawable.btn_gpx_on : R.drawable.btn_gpx_off);
            }
        }
    };
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.MapFragment.21
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(SyncMessageEventObject syncMessageEventObject) {
            if ((syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM || syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM_STATUS || syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM_DELIVERY) && MapFragment.this.sisAutoRefreshEnabled && MapFragment.this.sisAutoRefreshTimer != null) {
                if ((MapFragment.this.hasFiremanPositionPermisssion || MapFragment.this.hasVehiclePositionPermisssion) && MapFragment.this.prefs.getBoolean(MapFragment.this.getString(R.string.MAP_SHOW_SIS_POSITIONS_SETTING), true)) {
                    MapFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.21.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MapFragment.this.new ShowSiSPositionsTask(MapFragment.this).execute(false);
                        }
                    });
                }
            }
        }
    };

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected int getLayoutId() {
        return R.layout.fragment_map;
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected int getMapViewId() {
        return R.id.mapView;
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void purgeTileCaches() {
    }

    public MapFragment() {
        setArguments(new Bundle());
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate, android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.handler = new Handler();
        this.locationManager = (LocationManager) getActivity().getSystemService("location");
        this.hasLocationPermission = ContextCompat.checkSelfPermission(getActivity(), "android.permission.ACCESS_FINE_LOCATION") == 0;
        this.alarmManager = new AlarmManager(this, this.handler, new AlarmManager.OnAlarmResultListener() { // from class: pl.net.abakus.eremiza.MapFragment.1
            @Override // pl.net.abakus.eremiza.framework.AlarmManager.OnAlarmResultListener
            public void onResult(Alarm alarm, ApiSendStatus apiSendStatus) {
                if (apiSendStatus != ApiSendStatus.OK || MapFragment.this.activityCallbacks == null) {
                    return;
                }
                MapFragment.this.activityCallbacks.onShowAlarm(alarm, null);
            }
        });
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        this.offlineMode = this.prefs.getBoolean(getString(R.string.MAP_USE_OFFLINE_SETTING), false);
        if (Operations.getInstance().getCurrentUser() != null) {
            this.hasAlarmAddPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.ALARM_ADD_ALARM);
            this.hasFiremanPositionPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.MAP_FIREMAN_POSITION);
            this.hasVehiclePositionPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.MAP_VEHICLE_POSITION);
            if (Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE) {
                Operations.getInstance().addStatusSentListener(this.statusSentListener);
                if (bundle == null || bundle.getBoolean(DRAWER_OPENED, false)) {
                    this.statusesDrawer.animateOpen();
                }
            }
        }
        Operations.getInstance().addGpxRecordingChangedListener(this.gpxRecordingChangedListener);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
        if (loadFromArguments(getArguments())) {
            return;
        }
        if (Operations.getInstance().getGpxRecordingState() == 1) {
            List<GeoPos> gpxRecording = Operations.getInstance().getGpxRecording();
            this.gpxTrackOverlay.getLatLongs().clear();
            if (gpxRecording == null || gpxRecording.size() <= 0) {
                return;
            }
            for (GeoPos geoPos : gpxRecording) {
                this.gpxTrackOverlay.getLatLongs().add(new LatLong(geoPos.getLatitude(), geoPos.getLongitude()));
            }
            this.mapView.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.2
                @Override // java.lang.Runnable
                public void run() {
                    MapFragment.this.locationOverlay.setSnapToLocationEnabled(false);
                    MapFragment.this.mapView.getModel().mapViewPosition.setZoomLevel((byte) 17);
                    MapFragment.this.mapView.getModel().mapViewPosition.setCenter(MapFragment.this.gpxTrackOverlay.getLatLongs().get(0));
                }
            }, 100L);
            return;
        }
        this.mapView.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.3
            @Override // java.lang.Runnable
            public void run() {
                MapFragment.this.mapView.getModel().mapViewPosition.setZoomLevel((byte) 16);
                if (MapFragment.this.getMapLocation() != null) {
                    MapFragment.this.mapView.getModel().mapViewPosition.setCenter(LocationOverlay.locationToLatLong(MapFragment.this.getMapLocation()));
                } else if (Operations.getInstance().getCurrentUser() == null || Operations.getInstance().getCurrentUser().getBsisOuLatitude() == null || Operations.getInstance().getCurrentUser().getBsisOuLongitude() == null) {
                    MapFragment.this.mapView.getModel().mapViewPosition.setCenter(new LatLong(52.06916666d, 19.48055555d));
                } else {
                    MapFragment.this.mapView.getModel().mapViewPosition.setCenter(new LatLong(Operations.getInstance().getCurrentUser().getBsisOuLatitude().doubleValue(), Operations.getInstance().getCurrentUser().getBsisOuLongitude().doubleValue()));
                }
            }
        }, 100L);
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        if (getArguments() == null || !getArguments().containsKey(Constants.USER_SUB_OPTION_ARGS)) {
            return;
        }
        if (getArguments().getInt(Constants.USER_SUB_OPTION_ARGS) == 1) {
            ProgressDialog progressDialog = new ProgressDialog(getActivity());
            this.dialog = progressDialog;
            progressDialog.setTitle(R.string.nearby_hydrants);
            this.dialog.setCancelable(false);
            this.dialog.setMessage("Trwa ładowanie listy hydrantów...");
            this.dialog.show();
            new ShowHydrantPositionsTask(this, this.dialog).execute(new Void[0]);
        }
        getArguments().remove(Constants.USER_SUB_OPTION_ARGS);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (AlarmsFragment.AlarmCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement AlarmCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate, android.app.Fragment
    public void onPause() {
        if (!childActivityRunning) {
            wasFollowLocationEnabled = this.locationOverlay.isSnapToLocationEnabled();
            this.locationOverlay.disableMyLocation();
            if (!this.offlineMode || !getMapFileExists()) {
                this.mainLayer.onPause();
                this.emergencyLayer.onPause();
                this.areasLayer.onPause();
            }
        }
        Timer timer = this.sisAutoRefreshTimer;
        if (timer != null) {
            timer.cancel();
            this.sisAutoRefreshTimer = null;
        }
        NavigationOverlay navigationOverlay = this.navigationOverlay;
        if (navigationOverlay != null) {
            navigationOverlay.disableNavigation();
        }
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onResume() {
        int i;
        Location mapLocation;
        super.onResume();
        if (!childActivityRunning) {
            if (this.navigationOverlay == null && wasFollowLocationEnabled) {
                this.locationOverlay.setSnapToLocationEnabled(true);
            }
            this.locationOverlay.enableMyLocation(false);
            if (this.prefs.getBoolean(getString(R.string.MAP_SHOW_SCALE_SETTING), true)) {
                this.mapView.getMapScaleBar().setVisible(true);
            } else {
                this.mapView.getMapScaleBar().setVisible(false);
            }
            if (!this.offlineMode || !getMapFileExists()) {
                this.mainLayer.onResume();
                this.emergencyLayer.onResume();
                this.areasLayer.onResume();
                if (this.prefs.getBoolean(getString(R.string.MAP_SHOW_EMERGENCY_SETTING), true)) {
                    this.emergencyLayer.setVisible(true);
                } else {
                    this.emergencyLayer.setVisible(false);
                }
                if (this.prefs.getBoolean(getString(R.string.MAP_SHOW_OPERATING_AREAS_SETTING), false)) {
                    this.areasLayer.setVisible(true);
                } else {
                    this.areasLayer.setVisible(false);
                }
            }
            if ((this.hasFiremanPositionPermisssion || this.hasVehiclePositionPermisssion) && this.prefs.getBoolean(getString(R.string.MAP_SHOW_SIS_POSITIONS_SETTING), true)) {
                new ShowSiSPositionsTask(this).execute(false);
                if (this.sisAutoRefreshEnabled && Operations.getInstance().getCurrentUser() != null) {
                    i = new DatabaseAdapter(getActivity()).isOngoingAlarm(Operations.getInstance().getCurrentUser().getBsisOuId()) ? 15000 : this.sisAutoRefreshInterval;
                    Timer timer = new Timer();
                    this.sisAutoRefreshTimer = timer;
                    long j = i;
                    timer.schedule(new RefreshSiSPositionsTask(), j, j);
                }
                this.buttonSisPosition.setVisibility(0);
            } else {
                for (Layer layer : this.sisMarkerList) {
                    this.mapView.getLayerManager().getLayers().remove(layer);
                    layer.onDestroy();
                }
                this.sisMarkerList.clear();
                this.buttonSisPosition.setVisibility(8);
            }
        } else if ((this.hasFiremanPositionPermisssion || this.hasVehiclePositionPermisssion) && this.prefs.getBoolean(getString(R.string.MAP_SHOW_SIS_POSITIONS_SETTING), true) && this.sisAutoRefreshEnabled && Operations.getInstance().getCurrentUser() != null) {
            i = new DatabaseAdapter(getActivity()).isOngoingAlarm(Operations.getInstance().getCurrentUser().getBsisOuId()) ? 15000 : this.sisAutoRefreshInterval;
            Timer timer2 = new Timer();
            this.sisAutoRefreshTimer = timer2;
            long j2 = i;
            timer2.schedule(new RefreshSiSPositionsTask(), j2, j2);
        }
        if (this.navigationOverlay != null) {
            this.locationOverlay.setSnapToLocationEnabled(false);
            this.navigationOverlay.enableNavigation();
        }
        childActivityRunning = false;
        if (!this.hasLocationPermission || (mapLocation = getMapLocation()) == null) {
            return;
        }
        this.locationOverlay.onLocationChanged(mapLocation);
        NavigationOverlay navigationOverlay = this.navigationOverlay;
        if (navigationOverlay != null) {
            navigationOverlay.onLocationChanged(mapLocation);
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 1) {
            if (i2 == -1) {
                this.locationOverlay.setSnapToLocationEnabled(false);
                int intExtra = intent.getIntExtra(Constants.SIS_ID_INTENT, 0);
                List<Layer> list = this.sisMarkerList;
                if (list == null || list.size() <= intExtra) {
                    return;
                }
                InfoMarker infoMarker = (InfoMarker) this.sisMarkerList.get(intExtra);
                this.mapView.getModel().mapViewPosition.animateTo(infoMarker.getPosition());
                infoMarker.showInfoWindow();
                return;
            }
            return;
        }
        if (i != 2) {
            if (i == 9000 && this.locationManager.isProviderEnabled("gps")) {
                startGpxRecording(Operations.getInstance().getGpxRecordingState());
                return;
            }
            return;
        }
        if (i2 == -1) {
            this.locationOverlay.setSnapToLocationEnabled(false);
            TileDownloadLayer tileDownloadLayer = this.emergencyLayer;
            if (tileDownloadLayer != null) {
                tileDownloadLayer.setVisible(true);
            }
            this.mapView.getModel().mapViewPosition.animateTo(new LatLong(intent.getDoubleExtra("latitude", 0.0d), intent.getDoubleExtra("longitude", 0.0d)));
            if (this.mapView.getModel().mapViewPosition.getZoomLevel() < 17) {
                this.mapView.getModel().mapViewPosition.setZoomLevel((byte) 17);
            }
        }
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        AbaSlidingDrawer abaSlidingDrawer = this.statusesDrawer;
        bundle.putBoolean(DRAWER_OPENED, abaSlidingDrawer != null && abaSlidingDrawer.isOpened());
        super.onSaveInstanceState(bundle);
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void createControls(View view) {
        super.createControls(view);
        this.buttonZoomIn = (Button) view.findViewById(R.id.buttonZoomIn);
        this.buttonZoomOut = (Button) view.findViewById(R.id.buttonZoomOut);
        this.buttonFollow = (Button) view.findViewById(R.id.buttonFollow);
        this.buttonRecordGpx = (Button) view.findViewById(R.id.buttonRecordGpx);
        this.buttonSisPosition = (Button) view.findViewById(R.id.buttonSisPosition);
        this.buttonHydrantPosition = (Button) view.findViewById(R.id.buttonHydrantPosition);
        this.buttonAlarmNavigation = (Button) view.findViewById(R.id.buttonAlarmNavigation);
        this.textViewAlarmDistance = (TextView) view.findViewById(R.id.textViewAlarmDistance);
        this.statusesDrawer = (AbaSlidingDrawer) view.findViewById(R.id.statusesDrawer);
        Button button = (Button) view.findViewById(R.id.buttonEvent2);
        this.buttonEvent2 = button;
        button.setText(StatusEvent.EVENT_2.toString());
        Button button2 = (Button) view.findViewById(R.id.buttonEvent3);
        this.buttonEvent3 = button2;
        button2.setText(StatusEvent.EVENT_3.toString());
        Button button3 = (Button) view.findViewById(R.id.buttonEvent4);
        this.buttonEvent4 = button3;
        button3.setText(StatusEvent.EVENT_4.toString());
        Button button4 = (Button) view.findViewById(R.id.buttonEvent5);
        this.buttonEvent5 = button4;
        button4.setText(StatusEvent.EVENT_5.toString());
        if (this.buttonZoomIn != null && this.buttonZoomOut != null) {
            this.mapView.setBuiltInZoomControls(false);
            this.buttonZoomIn.getBackground().setAlpha(170);
            this.buttonZoomOut.getBackground().setAlpha(170);
            this.buttonFollow.getBackground().setAlpha(170);
            this.buttonSisPosition.getBackground().setAlpha(170);
            this.buttonRecordGpx.getBackground().setAlpha(170);
            this.buttonHydrantPosition.getBackground().setAlpha(170);
            this.buttonAlarmNavigation.getBackground().setAlpha(170);
            Utils.changeButtonColor(this.buttonFollow, Integer.valueOf(InputDeviceCompat.SOURCE_ANY));
            Utils.changeButtonColor(this.buttonSisPosition, -16711936);
            Utils.changeButtonColor(this.buttonRecordGpx, -65281);
            Utils.changeButtonColor(this.buttonHydrantPosition, -16776961);
            Utils.changeButtonColor(this.buttonAlarmNavigation, Integer.valueOf(SupportMenu.CATEGORY_MASK));
        } else {
            this.mapView.setBuiltInZoomControls(true);
            this.mapView.getMapZoomControls().setZoomControlsGravity(81);
            if (Operations.getInstance().getGpxRecordingState() == 1) {
                this.buttonRecordGpx.setBackgroundResource(R.drawable.btn_gpx_on);
            } else {
                this.buttonRecordGpx.setBackgroundResource(R.drawable.btn_gpx_off);
            }
        }
        setButtonHandlers();
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE) {
            checkButtonStates();
        } else {
            this.statusesDrawer.setVisibility(8);
        }
        if (!this.hasLocationPermission || this.prefs.getBoolean(getString(R.string.AUTO_SAVE_GPX_SETTING), false)) {
            this.buttonRecordGpx.setVisibility(8);
        }
        AndroidUtil.setMapScaleBar(this.mapView, MetricUnitAdapter.INSTANCE, null);
        int i = this.prefs.getInt(getString(R.string.MAP_SIS_REFRESH_INTERVAL_SETTING), 1);
        if (i < 1) {
            i = 1;
        }
        this.sisAutoRefreshInterval = i * 60000;
        this.sisAutoRefreshEnabled = this.prefs.getBoolean(getString(R.string.MAP_SIS_REFRESH_ENABLED_SETTING), true);
        this.sisMarkerList = new ArrayList();
        this.mapView.setOnTouchListener(new View.OnTouchListener() { // from class: pl.net.abakus.eremiza.MapFragment.4
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                if (motionEvent.getAction() == 2) {
                    MapFragment.this.locationOverlay.setSnapToLocationEnabled(false);
                }
                return false;
            }
        });
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void destroyControls() {
        super.destroyControls();
        this.locationOverlay.disableMyLocation();
        Operations.getInstance().removeStatusSentListener(this.statusSentListener);
        Operations.getInstance().removeGpxRecordingChangedListener(this.gpxRecordingChangedListener);
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
        if (Operations.getInstance().getGpxRecordingState() == 2) {
            Operations.getInstance().stopGpxRecording(true);
        }
        Timer timer = this.sisAutoRefreshTimer;
        if (timer != null) {
            timer.cancel();
            this.sisAutoRefreshTimer = null;
        }
        this.alarmManager.dismissDialog();
        AlertDialog alertDialog = this.dialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.dialog.dismiss();
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected MapPosition getInitialPosition() {
        try {
            return super.getInitialPosition();
        } catch (Exception unused) {
            return getDefaultInitialPosition();
        }
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected MapPosition getDefaultInitialPosition() {
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisOuLatitude() != null && Operations.getInstance().getCurrentUser().getBsisOuLongitude() != null) {
            return new MapPosition(new LatLong(Operations.getInstance().getCurrentUser().getBsisOuLatitude().doubleValue(), Operations.getInstance().getCurrentUser().getBsisOuLongitude().doubleValue()), (byte) 16);
        }
        return new MapPosition(new LatLong(52.06916666d, 19.48055555d), (byte) 16);
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void createLayers() {
        if (this.prefs.getBoolean(getString(R.string.MAP_USE_OFFLINE_SETTING), false) && getMapFileExists()) {
            TileRendererLayer tileRendererLayer = new TileRendererLayer(Operations.getInstance().getMapTileCaches().get(0), getMapFile(), this.mapView.getModel().mapViewPosition, false, true, false, AndroidGraphicFactory.INSTANCE) { // from class: pl.net.abakus.eremiza.MapFragment.5
                @Override // org.mapsforge.map.layer.Layer
                public boolean onLongPress(LatLong latLong, Point point, Point point2) {
                    return MapFragment.this.onLongPress(latLong, point, point2);
                }
            };
            tileRendererLayer.setXmlRenderTheme(getRenderTheme());
            this.mapView.getLayerManager().getLayers().add(tileRendererLayer);
            this.mapView.getModel().mapViewPosition.setZoomLevelMin((byte) 5);
            this.mapView.getModel().mapViewPosition.setZoomLevelMax((byte) 20);
        } else {
            String string = this.prefs.getString(getString(R.string.MAP_ALT_WMS_PATH_SETTING), "");
            String string2 = this.prefs.getString(getString(R.string.MAP_ALT_WMS_LAYER_SETTING), "");
            boolean z = this.prefs.getBoolean(getString(R.string.MAP_ALT_WMS_3857_PROJECTION_SETTING), true);
            if (this.prefs.getBoolean(getString(R.string.MAP_USE_DEFAULT_WMS_SETTING), true) || Utils.isStringNullOrEmpty(string) || Utils.isStringNullOrEmpty(string2) || !Utils.isUrlCorrect(string)) {
                TmsTileSource tmsTileSource = new TmsTileSource(new String[]{"mapa.abakus.net.pl"}, 443);
                tmsTileSource.setName("TMS_ABAKUS").setAlpha(false).setBaseUrl("/tiles/base/").setExtension("png").setParallelRequestsLimit(8).setProtocol("https").setTileSize(256).setZoomLevelMax((byte) 18).setZoomLevelMin((byte) 6);
                this.mainLayer = new TileDownloadLayer(Operations.getInstance().getMapTileCaches().get(0), this.mapView.getModel().mapViewPosition, tmsTileSource, AndroidGraphicFactory.INSTANCE) { // from class: pl.net.abakus.eremiza.MapFragment.6
                    @Override // org.mapsforge.map.layer.Layer
                    public boolean onLongPress(LatLong latLong, Point point, Point point2) {
                        return MapFragment.this.onLongPress(latLong, point, point2);
                    }
                };
            } else {
                Uri uri = Uri.parse(string);
                WmsTileSource wmsTileSource = new WmsTileSource(new String[]{uri.getHost()}, uri.getPort() > 0 ? uri.getPort() : 80);
                wmsTileSource.setName(string2).setAlpha(false).setBaseUrl(uri.getPath()).setExtension("png").setParallelRequestsLimit(8).setProtocol(uri.getScheme()).setTileSize(256).setZoomLevelMax((byte) 18).setZoomLevelMin((byte) 6).setTransparent(false).setProjectionKind(z ? "EPSG:3857" : "EPSG:4326").setServiceName("WMS").setLayerName(string2);
                this.mainLayer = new TileDownloadLayer(Operations.getInstance().getMapTileCaches().get(0), this.mapView.getModel().mapViewPosition, wmsTileSource, AndroidGraphicFactory.INSTANCE) { // from class: pl.net.abakus.eremiza.MapFragment.7
                    @Override // org.mapsforge.map.layer.Layer
                    public boolean onLongPress(LatLong latLong, Point point, Point point2) {
                        return MapFragment.this.onLongPress(latLong, point, point2);
                    }
                };
            }
            this.mapView.getLayerManager().getLayers().add(this.mainLayer);
            this.mapView.getModel().mapViewPosition.setZoomLevelMin((byte) 6);
            this.mapView.getModel().mapViewPosition.setZoomLevelMax((byte) 18);
            TmsTileSource tmsTileSource2 = new TmsTileSource(new String[]{"mapa.abakus.net.pl"}, 443);
            tmsTileSource2.setName("TMS_ABAKUS_REJONY").setAlpha(true).setBaseUrl("/tiles/psp-regions/").setExtension("png").setParallelRequestsLimit(8).setProtocol("https").setTileSize(256).setZoomLevelMax((byte) 18).setZoomLevelMin((byte) 6);
            this.areasLayer = new TileDownloadLayer(Operations.getInstance().getMapTileCaches().get(1), this.mapView.getModel().mapViewPosition, tmsTileSource2, AndroidGraphicFactory.INSTANCE);
            this.mapView.getLayerManager().getLayers().add(this.areasLayer);
            TmsTileSource tmsTileSource3 = new TmsTileSource(new String[]{"mapa.abakus.net.pl"}, 443);
            tmsTileSource3.setName("TMS_ABAKUS_EMERGENCY").setAlpha(true).setBaseUrl("/tiles/emergency/").setExtension("png").setParallelRequestsLimit(8).setProtocol("https").setTileSize(256).setZoomLevelMax((byte) 18).setZoomLevelMin((byte) 6);
            this.emergencyLayer = new TileDownloadLayer(Operations.getInstance().getMapTileCaches().get(2), this.mapView.getModel().mapViewPosition, tmsTileSource3, AndroidGraphicFactory.INSTANCE);
            this.mapView.getLayerManager().getLayers().add(this.emergencyLayer);
        }
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisOuLatitude() != null && Operations.getInstance().getCurrentUser().getBsisOuLongitude() != null) {
            this.mapView.getLayerManager().getLayers().add(new RotateMarker(new LatLong(Operations.getInstance().getCurrentUser().getBsisOuLatitude().doubleValue(), Operations.getInstance().getCurrentUser().getBsisOuLongitude().doubleValue()), AndroidGraphicFactory.convertToBitmap(ContextCompat.getDrawable(getActivity(), R.drawable.marker_firehouse)), 0, 0));
        }
        LocationOverlay locationOverlay = new LocationOverlay(getActivity(), this.mapView.getModel().mapViewPosition);
        this.locationOverlay = locationOverlay;
        locationOverlay.setSnapToLocationEnabled(true);
        this.mapView.getLayerManager().getLayers().add(this.locationOverlay);
        Paint paintCreatePaint = AndroidGraphicFactory.INSTANCE.createPaint();
        paintCreatePaint.setColor(-16776961);
        paintCreatePaint.setStrokeWidth(4.0f);
        paintCreatePaint.setStyle(Style.STROKE);
        this.gpxTrackOverlay = new Polyline(paintCreatePaint, AndroidGraphicFactory.INSTANCE);
        this.mapView.getLayerManager().getLayers().add(this.gpxTrackOverlay);
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void createTileCaches() {
        if (this.prefs.getBoolean(getString(R.string.MAP_USE_OFFLINE_SETTING), false) && getMapFileExists()) {
            if (Operations.getInstance().getMapTileCaches().size() != 1) {
                Iterator<TileCache> it = Operations.getInstance().getMapTileCaches().iterator();
                while (it.hasNext()) {
                    it.next().destroy();
                }
                Operations.getInstance().getMapTileCaches().clear();
                Operations.getInstance().getMapTileCaches().add(Utils.createTileCache(getActivity(), getPersistableId(), this.mapView.getModel().displayModel.getTileSize(), getScreenRatio(), this.mapView.getModel().frameBufferModel.getOverdrawFactor()));
                return;
            }
            return;
        }
        if (Operations.getInstance().getMapTileCaches().size() != 3) {
            Iterator<TileCache> it2 = Operations.getInstance().getMapTileCaches().iterator();
            while (it2.hasNext()) {
                it2.next().destroy();
            }
            Operations.getInstance().getMapTileCaches().clear();
            Operations.getInstance().getMapTileCaches().add(Utils.createTileCache(getActivity(), "TMS_ABAKUS", this.mapView.getModel().displayModel.getTileSize(), getScreenRatio(), this.mapView.getModel().frameBufferModel.getOverdrawFactor()));
            Operations.getInstance().getMapTileCaches().add(Utils.createTileCache(getActivity(), "TMS_ABAKUS_REJONY", this.mapView.getModel().displayModel.getTileSize(), getScreenRatio(), this.mapView.getModel().frameBufferModel.getOverdrawFactor()));
            Operations.getInstance().getMapTileCaches().add(Utils.createTileCache(getActivity(), "TMS_ABAKUS_EMERGENCY", this.mapView.getModel().displayModel.getTileSize(), getScreenRatio(), this.mapView.getModel().frameBufferModel.getOverdrawFactor()));
        }
    }

    @Override // org.mapsforge.map.rendertheme.XmlRenderThemeMenuCallback
    public Set<String> getCategories(XmlRenderThemeStyleMenu xmlRenderThemeStyleMenu) {
        this.renderThemeStyleMenu = xmlRenderThemeStyleMenu;
        return getMapCategories(this.renderThemeStyleMenu, this.prefs);
    }

    public static Set<String> getMapCategories(XmlRenderThemeStyleMenu xmlRenderThemeStyleMenu, SharedPreferences sharedPreferences) {
        XmlRenderThemeStyleLayer layer = xmlRenderThemeStyleMenu.getLayer(sharedPreferences.getString(xmlRenderThemeStyleMenu.getId(), xmlRenderThemeStyleMenu.getDefaultValue()));
        if (layer == null) {
            return null;
        }
        Set<String> categories = layer.getCategories();
        for (XmlRenderThemeStyleLayer xmlRenderThemeStyleLayer : layer.getOverlays()) {
            if (sharedPreferences.getBoolean(xmlRenderThemeStyleLayer.getId(), xmlRenderThemeStyleLayer.isEnabled())) {
                categories.addAll(xmlRenderThemeStyleLayer.getCategories());
            }
        }
        return categories;
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected void createSharedPreferences() {
        super.createSharedPreferences();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected MapDataStore getMapFile() {
        MultiMapDataStore multiMapDataStore = new MultiMapDataStore(MultiMapDataStore.DataPolicy.RETURN_ALL);
        multiMapDataStore.addMapDataStore(new MapFile(new File(getMapFileDirectory(), getMapFileName())), true, true);
        for (File file : getMapFileDirectory().listFiles(new FilenameFilter() { // from class: pl.net.abakus.eremiza.MapFragment.8
            @Override // java.io.FilenameFilter
            public boolean accept(File file2, String str) {
                return !MapFragment.this.getMapFileName().equals(str) && str.endsWith(".map");
            }
        })) {
            multiMapDataStore.addMapDataStore(new MapFile(file), false, false);
        }
        return multiMapDataStore;
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected String getMapFileName() {
        return "poland.map";
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected File getMapFileDirectory() {
        return new File(Utils.getMainFilepath() + "map/");
    }

    @Override // pl.net.abakus.eremiza.map.MapViewerTemplate
    protected XmlRenderTheme getRenderTheme() {
        return getMapRenderTheme(getActivity(), this);
    }

    public static XmlRenderTheme getMapRenderTheme(Context context, XmlRenderThemeMenuCallback xmlRenderThemeMenuCallback) {
        try {
            return new AssetsRenderTheme(context.getAssets(), "", "renderthemes/rendertheme-v4.xml", xmlRenderThemeMenuCallback);
        } catch (Exception e) {
            Utils.log(e);
            return null;
        }
    }

    private boolean loadFromArguments(Bundle bundle) {
        ArrayList arrayList = null;
        this.alarmData = null;
        if (bundle != null && bundle.containsKey("alarm")) {
            Alarm alarm = (Alarm) bundle.getParcelable("alarm");
            this.alarmData = alarm;
            startNavigation(alarm);
        } else {
            stopNavigation();
        }
        this.buttonAlarmNavigation.setVisibility(this.alarmData != null ? 0 : 8);
        if (bundle != null && bundle.containsKey("gpx")) {
            ArrayList<GeoPos> parcelableArrayList = bundle.getParcelableArrayList("gpx");
            this.gpxTrackOverlay.getLatLongs().clear();
            if (parcelableArrayList != null && parcelableArrayList.size() > 0) {
                for (GeoPos geoPos : parcelableArrayList) {
                    this.gpxTrackOverlay.getLatLongs().add(new LatLong(geoPos.getLatitude(), geoPos.getLongitude()));
                }
                this.mapView.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.9
                    @Override // java.lang.Runnable
                    public void run() {
                        MapFragment.this.locationOverlay.setSnapToLocationEnabled(false);
                        MapFragment.this.mapView.getModel().mapViewPosition.setZoomLevel((byte) 17);
                        MapFragment.this.mapView.getModel().mapViewPosition.setCenter(MapFragment.this.gpxTrackOverlay.getLatLongs().get(0));
                    }
                }, 100L);
                arrayList = parcelableArrayList;
            }
        }
        return (this.alarmData == null && arrayList == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Location getMapLocation() {
        if (this.hasLocationPermission) {
            LocationOverlay locationOverlay = this.locationOverlay;
            Location lastLocation = locationOverlay != null ? locationOverlay.getLastLocation() : null;
            Location currentLocation = Operations.getInstance().getCurrentLocation();
            return (lastLocation == null || currentLocation == null ? lastLocation == null : lastLocation.getTime() <= currentLocation.getTime()) ? currentLocation : lastLocation;
        }
        if (Operations.getInstance().getCurrentUser() == null || Operations.getInstance().getCurrentUser().getBsisOuLatitude() == null || Operations.getInstance().getCurrentUser().getBsisOuLongitude() == null) {
            return null;
        }
        Location location = new Location("gps");
        location.setLatitude(Operations.getInstance().getCurrentUser().getBsisOuLatitude().doubleValue());
        location.setLongitude(Operations.getInstance().getCurrentUser().getBsisOuLongitude().doubleValue());
        return location;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onLongPress(final LatLong latLong, Point point, Point point2) {
        if (!this.hasAlarmAddPermisssion) {
            return false;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add("Alarm tutaj");
        this.dialog = new AlertDialog.Builder(getActivity()).setTitle(R.string.choose_option).setItems((CharSequence[]) arrayList.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                MapFragment.this.alarmManager.sendAlarm(true, latLong, (String) null);
            }
        }).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onSisMarkerLongPress(InfoMarker infoMarker, final LatLong latLong, Point point, Point point2) {
        double deviceScaleFactor = ((double) DisplayModel.getDeviceScaleFactor()) * 25.0d;
        if (Math.abs(point.x - point2.x) > deviceScaleFactor || Math.abs(point.y - point2.y) > deviceScaleFactor) {
            return false;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add("Nawiguj do pozycji " + infoMarker.getTitle());
        this.dialog = new AlertDialog.Builder(getActivity()).setTitle(R.string.choose_option).setItems((CharSequence[]) arrayList.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Operations.getInstance().navigateWithDirections(MapFragment.this, new GeoPos(latLong.latitude, latLong.longitude), false);
            }
        }).show();
        return true;
    }

    private void setButtonHandlers() {
        this.buttonFollow.setOnClickListener(new ButtonFollowOnClickListener());
        this.buttonSisPosition.setOnClickListener(new ButtonSisPositionOnClickListener());
        this.buttonSisPosition.setOnLongClickListener(new ButtonSisPositionOnLongClickListener());
        this.buttonHydrantPosition.setOnClickListener(new ButtonHydrantPositionOnClickListener());
        this.buttonAlarmNavigation.setOnClickListener(new ButtonAlarmNavigationOnClickListener());
        this.buttonAlarmNavigation.setOnLongClickListener(new ButtonAlarmNavigationOnLongClickListener());
        this.buttonRecordGpx.setOnClickListener(new ButtonRecordGpxOnClickListener());
        this.buttonEvent2.setOnClickListener(new ButtonEvent2OnClickListener());
        this.buttonEvent3.setOnClickListener(new ButtonEvent3OnClickListener());
        this.buttonEvent4.setOnClickListener(new ButtonEvent4OnClickListener());
        this.buttonEvent5.setOnClickListener(new ButtonEvent5OnClickListener());
        Button button = this.buttonZoomIn;
        if (button == null || this.buttonZoomOut == null) {
            return;
        }
        button.setOnClickListener(new ButtonZoomInOnClickListener());
        this.buttonZoomOut.setOnClickListener(new ButtonZoomOutOnClickListener());
    }

    private void stopNavigation() {
        Layers layers = this.mapView.getLayerManager().getLayers();
        InfoMarker infoMarker = this.alarmMarker;
        if (infoMarker != null) {
            layers.remove(infoMarker);
            this.alarmMarker.onDestroy();
            this.alarmMarker = null;
        }
        NavigationOverlay navigationOverlay = this.navigationOverlay;
        if (navigationOverlay != null) {
            layers.remove(navigationOverlay);
            this.navigationOverlay.disableNavigation();
            this.navigationOverlay.onDestroy();
            this.navigationOverlay = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateToAlarm() {
        if (this.alarmData != null) {
            this.locationOverlay.setSnapToLocationEnabled(false);
            LatLong latLong = this.alarmData.getLatLong();
            if (latLong != null) {
                this.mapView.getModel().mapViewPosition.animateTo(latLong);
            }
        }
    }

    private void startNavigation(Alarm alarm) {
        String str;
        stopNavigation();
        LatLong latLong = alarm.getLatLong();
        Location mapLocation = getMapLocation();
        if (latLong == null) {
            Toast.makeText(getActivity(), "Alarm nie posiada lokalizacji.\nNawigacja jest niemożliwa!", 1).show();
            return;
        }
        Paint paintCreatePaint = AndroidGraphicFactory.INSTANCE.createPaint();
        paintCreatePaint.setColor(SupportMenu.CATEGORY_MASK);
        paintCreatePaint.setStrokeWidth(4.0f);
        paintCreatePaint.setStyle(Style.STROKE);
        NavigationOverlay navigationOverlay = new NavigationOverlay(getActivity(), paintCreatePaint, AndroidGraphicFactory.INSTANCE, this.textViewAlarmDistance);
        this.navigationOverlay = navigationOverlay;
        if (mapLocation != null) {
            navigationOverlay.setStartPoint(LocationOverlay.locationToLatLong(mapLocation));
        } else {
            navigationOverlay.setStartPoint(latLong);
        }
        this.navigationOverlay.setDestinationPoint(latLong);
        this.navigationOverlay.enableNavigation();
        this.mapView.getLayerManager().getLayers().add(this.mapView.getLayerManager().getLayers().size() - 1, this.navigationOverlay);
        String address = alarm.getAddress();
        String subKindShortcut = alarm.getSubKindShortcut();
        String str2 = !Utils.isStringNullOrEmpty(subKindShortcut) ? " (" + subKindShortcut + ")" : "";
        if (!Utils.isStringNullOrEmpty(address)) {
            str = this.sdf.format(alarm.getAquired()) + str2 + "\n" + alarm.getBsisName();
        } else {
            address = alarm.getBsisName();
            str = this.sdf.format(alarm.getAquired()) + str2;
        }
        InfoMarker infoMarker = new InfoMarker(getActivity()) { // from class: pl.net.abakus.eremiza.MapFragment.12
            @Override // pl.net.abakus.eremiza.map.InfoMarker, org.mapsforge.map.layer.Layer
            public boolean onTap(LatLong latLong2, Point point, Point point2) {
                boolean zOnTap = super.onTap(latLong2, point, point2);
                if (zOnTap && isInfoWindowVisible()) {
                    MapFragment.this.mapView.getLayerManager().getLayers().remove((Layer) this, false);
                    MapFragment.this.mapView.getLayerManager().getLayers().add(MapFragment.this.mapView.getLayerManager().getLayers().size() - 1, (Layer) this, true);
                }
                return zOnTap;
            }
        };
        this.alarmMarker = infoMarker;
        infoMarker.setTitle(address);
        this.alarmMarker.setDescription(str);
        this.alarmMarker.setLatLong(latLong);
        this.alarmMarker.setMarker(ContextCompat.getDrawable(getActivity(), R.drawable.marker_alarm_small));
        this.alarmMarker.setImage(ContextCompat.getDrawable(getActivity(), R.drawable.marker_alarm_big));
        this.mapView.getLayerManager().getLayers().add(this.mapView.getLayerManager().getLayers().size() - 1, this.alarmMarker);
        this.locationOverlay.setSnapToLocationEnabled(false);
        this.mapView.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.MapFragment.13
            @Override // java.lang.Runnable
            public void run() {
                if (MapFragment.this.isAdded()) {
                    MapFragment.this.mapView.getModel().mapViewPosition.setCenter(MapFragment.this.alarmMarker.getPosition());
                    if (MapFragment.this.mapView.getModel().mapViewPosition.getZoomLevel() < 17) {
                        MapFragment.this.mapView.getModel().mapViewPosition.setZoomLevel((byte) 17);
                    }
                    MapFragment.this.alarmMarker.showInfoWindow();
                }
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendStatus(final StatusEvent statusEvent) {
        if (this.hasLocationPermission) {
            Operations.getInstance().setCurrentLocation(getMapLocation());
        }
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(getActivity(), R.style.AppTheme_Dialog);
        View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
        AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
        builder.setView(viewInflate);
        builder.setCancelable(false).setTitle(R.string.confirmation).setMessage("Czy na pewno chcesz wysłać status \"" + statusEvent.toString() + "\"?");
        this.dialog = builder.create();
        ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MapFragment.this.dialog.isShowing()) {
                    MapFragment.this.dialog.dismiss();
                }
                MapFragment.this.changeButtonState(statusEvent, StatusState.PENDING);
                Operations.getInstance().sendStatus(statusEvent);
            }
        });
        ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MapFragment.this.dialog.isShowing()) {
                    MapFragment.this.dialog.dismiss();
                }
            }
        });
        this.dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkButtonStates() {
        if (!isAdded() || Operations.getInstance().getCurrentUser() == null) {
            return;
        }
        List<Status> statuses = new DatabaseAdapter(getActivity()).getStatuses(Operations.getInstance().getCurrentUser().getBsisId());
        for (StatusEvent statusEvent : StatusEvent.values()) {
            Iterator<Status> it = statuses.iterator();
            while (true) {
                if (it.hasNext()) {
                    Status next = it.next();
                    if (next.getStatusEvent() == statusEvent) {
                        changeButtonState(statusEvent, next.getState());
                        break;
                    }
                } else {
                    changeButtonState(statusEvent, StatusState.NEW);
                    break;
                }
            }
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.MapFragment$22, reason: invalid class name */
    static /* synthetic */ class AnonymousClass22 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent;

        static {
            int[] iArr = new int[StatusEvent.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent = iArr;
            try {
                iArr[StatusEvent.EVENT_2.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_3.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_4.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_5.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeButtonState(StatusEvent statusEvent, StatusState statusState) {
        int i = AnonymousClass22.$SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[statusEvent.ordinal()];
        if (i == 1) {
            StatusesFragment.changeButtonColor(this.buttonEvent2, statusState);
            this.buttonEvent2.getBackground().setAlpha(170);
            return;
        }
        if (i == 2) {
            StatusesFragment.changeButtonColor(this.buttonEvent3, statusState);
            this.buttonEvent3.getBackground().setAlpha(170);
        } else if (i == 3) {
            StatusesFragment.changeButtonColor(this.buttonEvent4, statusState);
            this.buttonEvent4.getBackground().setAlpha(170);
        } else {
            if (i != 4) {
                return;
            }
            StatusesFragment.changeButtonColor(this.buttonEvent5, statusState);
            this.buttonEvent5.getBackground().setAlpha(170);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void showSisPositions(List<Gps> list) {
        int i;
        for (Layer layer : this.sisMarkerList) {
            this.mapView.getLayerManager().getLayers().remove(layer);
            layer.onDestroy();
        }
        this.sisMarkerList.clear();
        Location mapLocation = getMapLocation();
        Date time = Calendar.getInstance().getTime();
        for (Gps gps : list) {
            InfoMarker infoMarker = new InfoMarker(getActivity()) { // from class: pl.net.abakus.eremiza.MapFragment.16
                @Override // org.mapsforge.map.layer.Layer
                public boolean onLongPress(LatLong latLong, Point point, Point point2) {
                    return MapFragment.this.onSisMarkerLongPress(this, latLong, point, point2);
                }

                @Override // pl.net.abakus.eremiza.map.InfoMarker, org.mapsforge.map.layer.Layer
                public boolean onTap(LatLong latLong, Point point, Point point2) {
                    boolean zOnTap = super.onTap(latLong, point, point2);
                    if (zOnTap && isInfoWindowVisible()) {
                        MapFragment.this.mapView.getLayerManager().getLayers().remove((Layer) this, false);
                        for (Layer layer2 : MapFragment.this.sisMarkerList) {
                            InfoMarker infoMarker2 = (InfoMarker) layer2;
                            if (this != layer2 && infoMarker2.isInfoWindowVisible()) {
                                infoMarker2.hideInfoWindow();
                            }
                        }
                        MapFragment.this.mapView.getLayerManager().getLayers().add(MapFragment.this.mapView.getLayerManager().getLayers().size() - 1, (Layer) this, true);
                    }
                    return zOnTap;
                }
            };
            infoMarker.setTitle(gps.getBsisName());
            infoMarker.setDescription(gps.getDescription(mapLocation, time, true));
            infoMarker.setLatLong(new LatLong(gps.getLatitude(), gps.getLongitude()));
            if (gps.getAlarmStatus() == null || gps.getAlarmStatus() != AlarmNotificationStatus.CONFIRMED) {
                i = (gps.getAlarmStatus() == null || gps.getAlarmStatus() != AlarmNotificationStatus.DECLINED) ? Calendar.getInstance().getTimeInMillis() - gps.getGpsTime().getTime() > 3600000 ? R.drawable.marker_gray_round : R.drawable.marker_orange_round : R.drawable.marker_red_round;
            } else {
                i = R.drawable.marker_green_round;
            }
            infoMarker.setMarker(Utils.getMarkerIcon(getResources(), gps.getCourse(), i, gps.getMarkerShortDescription()));
            if (gps.getBsisKind() == BsisKind.PERSON) {
                infoMarker.setImage(ContextCompat.getDrawable(getActivity(), R.drawable.marker_sis_firefighter));
            } else {
                infoMarker.setImage(ContextCompat.getDrawable(getActivity(), R.drawable.marker_sis_lorry));
            }
            this.sisMarkerList.add(infoMarker);
        }
        this.mapView.getLayerManager().getLayers().addAll(this.mapView.getLayerManager().getLayers().size() > 0 ? this.mapView.getLayerManager().getLayers().size() - 1 : 0, this.sisMarkerList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startGpxRecording(int i) {
        if (i == 0) {
            Operations.getInstance().startGpxRecording(false);
        } else {
            this.dialog = new AlertDialog.Builder(getActivity()).setTitle(R.string.confirmation).setMessage("Czy chcesz kontynuować poprzednią trasę GPX?").setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.18
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i2) {
                    Operations.getInstance().startGpxRecording(true);
                }
            }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MapFragment.17
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i2) {
                    MapFragment.this.gpxTrackOverlay.getLatLongs().clear();
                    Operations.getInstance().startGpxRecording(false);
                }
            }).show();
        }
    }

    private class RefreshSiSPositionsTask extends TimerTask {
        private RefreshSiSPositionsTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            MapFragment mapFragment = MapFragment.this;
            mapFragment.new ShowSiSPositionsTask(mapFragment).execute(false);
        }
    }

    private class ShowSiSPositionsTask extends AsyncTask<Boolean, Void, ArrayList<Gps>> {
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;
        private boolean showSisMessage;

        public ShowSiSPositionsTask(Fragment fragment) {
            this.context = fragment.getActivity();
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ArrayList<Gps> doInBackground(Boolean... boolArr) {
            Boolean bool = boolArr[0];
            this.showSisMessage = bool != null ? bool.booleanValue() : false;
            Location mapLocation = MapFragment.this.getMapLocation();
            if (MapFragment.this.hasLocationPermission) {
                Operations.getInstance().setCurrentLocation(mapLocation);
            }
            ApiGetResponse apiGetResponse = new ApiGetResponse();
            ArrayList<Gps> sisPosList = null;
            if (this.fragmentWeakRef.get() != null && this.fragmentWeakRef.get().isAdded()) {
                sisPosList = (!MapFragment.this.hasVehiclePositionPermisssion || MapFragment.this.hasFiremanPositionPermisssion) ? (MapFragment.this.hasVehiclePositionPermisssion || !MapFragment.this.hasFiremanPositionPermisssion) ? Operations.getInstance().getSisPosList(MapFragment.this.prefs.getInt(MapFragment.this.getString(R.string.MAP_SHOW_SIS_DISTANCE_SETTING), 5) * 1000, null, apiGetResponse) : Operations.getInstance().getSisPosList(MapFragment.this.prefs.getInt(MapFragment.this.getString(R.string.MAP_SHOW_SIS_DISTANCE_SETTING), 5) * 1000, BsisKind.PERSON, apiGetResponse) : Operations.getInstance().getSisPosList(MapFragment.this.prefs.getInt(MapFragment.this.getString(R.string.MAP_SHOW_SIS_DISTANCE_SETTING), 5) * 1000, BsisKind.VEHICLE, apiGetResponse);
            }
            if (mapLocation != null && sisPosList != null && sisPosList.size() > 1) {
                Collections.sort(sisPosList, new SisPosDataComparator(mapLocation));
            }
            if (apiGetResponse.getResult() == ApiSendStatus.API_FORBIDDEN) {
                this.showSisMessage = false;
            }
            return sisPosList;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ArrayList<Gps> arrayList) {
            MapFragment.this.sisPositionsList = arrayList;
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded() || arrayList == null) {
                return;
            }
            MapFragment.this.showSisPositions(arrayList);
            if (this.showSisMessage) {
                if (arrayList.isEmpty()) {
                    int i = MapFragment.this.prefs.getInt(MapFragment.this.getString(R.string.MAP_SHOW_SIS_DISTANCE_SETTING), 5);
                    Toast.makeText(this.context, "Brak SiS w pobliżu" + (i > 0 ? " " + i + " km" : ""), 0).show();
                } else {
                    Toast.makeText(this.context, "Odświeżono pozycje SiS", 0).show();
                }
            }
        }

        private class SisPosDataComparator implements Comparator<Gps> {
            private Location currentLocation;

            public SisPosDataComparator(Location location) {
                this.currentLocation = location;
            }

            @Override // java.util.Comparator
            public int compare(Gps gps, Gps gps2) {
                return Float.valueOf(this.currentLocation.distanceTo(gps.createLocation())).compareTo(Float.valueOf(this.currentLocation.distanceTo(gps2.createLocation())));
            }
        }
    }

    private class ShowHydrantPositionsParams {
        private boolean hasLocalization;
        private ArrayList<HydrantDescription> hydrantsList;

        private ShowHydrantPositionsParams() {
        }

        public boolean HasLocalization() {
            return this.hasLocalization;
        }

        public void setHasLocalization(boolean z) {
            this.hasLocalization = z;
        }

        public ArrayList<HydrantDescription> getHydrantsList() {
            return this.hydrantsList;
        }

        public void setHydrantsList(ArrayList<HydrantDescription> arrayList) {
            this.hydrantsList = arrayList;
        }
    }

    private class ShowHydrantPositionsTask extends AsyncTask<Void, Void, ShowHydrantPositionsParams> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public ShowHydrantPositionsTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ShowHydrantPositionsParams doInBackground(Void... voidArr) {
            Location mapLocation = MapFragment.this.getMapLocation();
            ShowHydrantPositionsParams showHydrantPositionsParams = new ShowHydrantPositionsParams();
            if (mapLocation != null) {
                try {
                    showHydrantPositionsParams.setHasLocalization(true);
                    showHydrantPositionsParams.setHydrantsList(new GeocoderAbakus(Operations.getInstance().getCurrentUser()).getNearestHydrants(mapLocation.getLatitude(), mapLocation.getLongitude(), 5000, 25));
                    return showHydrantPositionsParams;
                } catch (Exception e) {
                    showHydrantPositionsParams.setHasLocalization(true);
                    showHydrantPositionsParams.setHydrantsList(null);
                    Utils.log(e);
                    return showHydrantPositionsParams;
                }
            }
            showHydrantPositionsParams.setHasLocalization(false);
            showHydrantPositionsParams.setHydrantsList(null);
            return showHydrantPositionsParams;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ShowHydrantPositionsParams showHydrantPositionsParams) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (!showHydrantPositionsParams.HasLocalization()) {
                Toast.makeText(this.context, "Brak lokalizacji. Proszę spróbować za chwilę", 1).show();
            } else if (showHydrantPositionsParams.getHydrantsList() == null) {
                Toast.makeText(this.context, "Błąd pobierania listy hydrantów", 1).show();
            } else if (showHydrantPositionsParams.getHydrantsList().size() != 0) {
                boolean unused = MapFragment.childActivityRunning = true;
                Intent intent = new Intent(this.context, (Class<?>) MapNearestHydrantsActivity.class);
                intent.putParcelableArrayListExtra(Constants.HYDRANTS_INTENT, showHydrantPositionsParams.getHydrantsList());
                MapFragment.this.startActivityForResult(intent, 2);
            } else {
                Toast.makeText(this.context, "Brak hydrantów w pobliżu 5 km", 1).show();
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class ButtonHydrantPositionOnClickListener implements View.OnClickListener {
        private ButtonHydrantPositionOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.dialog = new ProgressDialog(MapFragment.this.getActivity());
            MapFragment.this.dialog.setTitle(R.string.nearby_hydrants);
            MapFragment.this.dialog.setCancelable(false);
            MapFragment.this.dialog.setMessage("Trwa ładowanie listy hydrantów...");
            MapFragment.this.dialog.show();
            MapFragment mapFragment = MapFragment.this;
            mapFragment.new ShowHydrantPositionsTask(mapFragment, mapFragment.dialog).execute(new Void[0]);
        }
    }

    private class ButtonSisPositionOnClickListener implements View.OnClickListener {
        private ButtonSisPositionOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (MapFragment.this.sisPositionsList != null && MapFragment.this.sisPositionsList.size() != 0) {
                boolean unused = MapFragment.childActivityRunning = true;
                Intent intent = new Intent(MapFragment.this.getActivity(), (Class<?>) MapSisPositionActivity.class);
                intent.putParcelableArrayListExtra(Constants.SIS_POSITION_LIST_INTENT, MapFragment.this.sisPositionsList);
                MapFragment.this.startActivityForResult(intent, 1);
                return;
            }
            MapFragment mapFragment = MapFragment.this;
            mapFragment.new ShowSiSPositionsTask(mapFragment).execute(true);
        }
    }

    private class ButtonSisPositionOnLongClickListener implements View.OnLongClickListener {
        private ButtonSisPositionOnLongClickListener() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            MapFragment mapFragment = MapFragment.this;
            mapFragment.new ShowSiSPositionsTask(mapFragment).execute(true);
            return true;
        }
    }

    private class ButtonFollowOnClickListener implements View.OnClickListener {
        private ButtonFollowOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Location mapLocation = MapFragment.this.getMapLocation();
            if (mapLocation != null) {
                MapFragment.this.mapView.getModel().mapViewPosition.animateTo(LocationOverlay.locationToLatLong(mapLocation));
            }
            MapFragment.this.locationOverlay.setSnapToLocationEnabled(true);
            if (MapFragment.this.locationOverlay.isMyLocationEnabled()) {
                return;
            }
            MapFragment.this.locationOverlay.enableMyLocation(false);
        }
    }

    private class ButtonAlarmNavigationOnClickListener implements View.OnClickListener {
        private ButtonAlarmNavigationOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.animateToAlarm();
        }
    }

    private class ButtonAlarmNavigationOnLongClickListener implements View.OnLongClickListener {
        private ButtonAlarmNavigationOnLongClickListener() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (MapFragment.this.alarmData == null) {
                return false;
            }
            Operations operations = Operations.getInstance();
            MapFragment mapFragment = MapFragment.this;
            operations.navigateWithDirections(mapFragment, mapFragment.alarmData.getGeoPos(), false);
            return true;
        }
    }

    private class ButtonRecordGpxOnClickListener implements View.OnClickListener {
        private ButtonRecordGpxOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            int gpxRecordingState = Operations.getInstance().getGpxRecordingState();
            if (gpxRecordingState != 1) {
                if (MapFragment.this.locationManager.isProviderEnabled("gps")) {
                    MapFragment.this.startGpxRecording(gpxRecordingState);
                    return;
                } else {
                    Utils.showDialogGpsDisabled(MapFragment.this, Constants.GPS_ENABLE_FOR_GPX_REQUEST_CODE);
                    return;
                }
            }
            Operations.getInstance().stopGpxRecording(false);
        }
    }

    private class ButtonZoomInOnClickListener implements View.OnClickListener {
        private ButtonZoomInOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.mapView.getModel().mapViewPosition.zoomIn();
        }
    }

    private class ButtonZoomOutOnClickListener implements View.OnClickListener {
        private ButtonZoomOutOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.mapView.getModel().mapViewPosition.zoomOut();
        }
    }

    private class ButtonEvent2OnClickListener implements View.OnClickListener {
        private ButtonEvent2OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.sendStatus(StatusEvent.EVENT_2);
        }
    }

    private class ButtonEvent3OnClickListener implements View.OnClickListener {
        private ButtonEvent3OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.sendStatus(StatusEvent.EVENT_3);
        }
    }

    private class ButtonEvent4OnClickListener implements View.OnClickListener {
        private ButtonEvent4OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.sendStatus(StatusEvent.EVENT_4);
        }
    }

    private class ButtonEvent5OnClickListener implements View.OnClickListener {
        private ButtonEvent5OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MapFragment.this.sendStatus(StatusEvent.EVENT_5);
        }
    }
}
