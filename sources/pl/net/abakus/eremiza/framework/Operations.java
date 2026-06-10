package pl.net.abakus.eremiza.framework;

import android.app.Activity;
import android.app.Fragment;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.preference.PreferenceManager;
import android.util.Pair;
import android.widget.Toast;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.card.MaterialCardViewHelper;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import org.mapsforge.map.layer.cache.TileCache;
import pl.aqurat.common.api.AutomapaApiV2;
import pl.aqurat.common.api.AutomapaApiV2Callback;
import pl.aqurat.common.api.model.ApiVersionInfo;
import pl.aqurat.common.api.model.GeoPoint;
import pl.aqurat.common.api.model.ResultStatus;
import pl.aqurat.common.api.model.RoadInfo;
import pl.aqurat.common.api.model.RoadParameters;
import pl.aqurat.common.api.model.RoadPoint;
import pl.aqurat.common.api.model.RoadSave;
import pl.aqurat.common.api.model.VersionInfo;
import pl.net.abakus.eremiza.LoginActivity;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.events.ConnectionStateChangedEventObject;
import pl.net.abakus.eremiza.events.ExceptionEventObject;
import pl.net.abakus.eremiza.events.GpxRecordingChangedEventObject;
import pl.net.abakus.eremiza.events.IConnectionStateChangedListener;
import pl.net.abakus.eremiza.events.IExceptionOccuredListener;
import pl.net.abakus.eremiza.events.IGpxRecordingChangedListener;
import pl.net.abakus.eremiza.events.ILocationReceivedListener;
import pl.net.abakus.eremiza.events.IMediaEntryChangedListener;
import pl.net.abakus.eremiza.events.IShowTextListener;
import pl.net.abakus.eremiza.events.IStatusSentListener;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.LocationEventObject;
import pl.net.abakus.eremiza.events.MediaEntryEventObject;
import pl.net.abakus.eremiza.events.ShowTextEventObject;
import pl.net.abakus.eremiza.events.StatusEventObject;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.Datagram;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.map.GeocoderAbakus;
import pl.net.abakus.eremiza.model.Adm;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.AlarmedPerson;
import pl.net.abakus.eremiza.model.BaseUser;
import pl.net.abakus.eremiza.model.Bsis;
import pl.net.abakus.eremiza.model.CatalogValue;
import pl.net.abakus.eremiza.model.ChatMessage;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.Gps;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.Status;
import pl.net.abakus.eremiza.model.SyncMessage;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.CatalogKind;
import pl.net.abakus.eremiza.model.enums.NoteStatus;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;
import pl.net.abakus.eremiza.model.enums.SyncKind;
import pl.net.abakus.eremiza.service.TerminalService;
import pl.net.abakus.eremiza.service.ipc.ITerminalService;
import pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback;
import pl.net.abakus.eremiza.service.ipc.ServiceConfiguration;

/* JADX INFO: loaded from: classes2.dex */
public class Operations {
    private static Operations instance;
    private String apiPath;
    private volatile boolean automapaExists;
    private AutomapaApiV2 automapaInterface;
    private volatile boolean automapaRunning;
    private volatile boolean automapaStarted;
    private boolean connected;
    private Location currentLocation;
    private Long currentProcessedMediaId;
    private User currentUser;
    private String fileDbAddress;
    private LocationManager locationManager;
    private Activity mainActivity;
    private Context mainContext;
    private Handler mainHandler;
    private NotificationManager notificationManager;
    private Pair<Alarm, Boolean> pendingAlarm;
    private ServiceConfiguration pendingConfig;
    private GeoPos previousGeoPos;
    private Thread senderThread;
    private ITerminalService serviceInterface;
    private boolean showErrors;
    private volatile boolean shouldStop = true;
    private LinkedBlockingQueue<Datagram> datagramQueue = new LinkedBlockingQueue<>();
    private EventListenerList listenerList = new EventListenerList();
    private final Object alarmWaitObject = new Object();
    private final List<TileCache> mapTileCaches = new ArrayList();
    private SimpleDateFormat jsonDateFormat = new SimpleDateFormat(Constants.JSON_DATE_FORMAT, Locale.getDefault());
    private BroadcastReceiver networkStateBroadcastReceiver = new BroadcastReceiver() { // from class: pl.net.abakus.eremiza.framework.Operations.18
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.net.conn.CONNECTIVITY_CHANGE".equals(intent.getAction()) && Operations.this.isStarted()) {
                Operations.this.setConnectionStateChanged(new ConnectionStateChangedEventObject(this, Connectivity.isConnected(context)));
            }
        }
    };
    private ServiceConnection serviceConnection = new ServiceConnection() { // from class: pl.net.abakus.eremiza.framework.Operations.19
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Operations.this.serviceInterface = ITerminalService.Stub.asInterface(iBinder);
            try {
                Operations.this.serviceInterface.registerCallback(Operations.this.serviceCallback);
                if (Operations.this.pendingConfig != null) {
                    Operations.this.serviceInterface.configure(Operations.this.pendingConfig, true);
                    Operations.this.pendingConfig = null;
                }
                if (Operations.this.pendingAlarm != null) {
                    Operations.this.serviceInterface.showOngoingAlarm((Alarm) Operations.this.pendingAlarm.first, ((Boolean) Operations.this.pendingAlarm.second).booleanValue());
                    Operations.this.pendingAlarm = null;
                }
            } catch (Exception e) {
                Utils.log(e);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Operations.this.serviceInterface = null;
        }
    };
    private ServiceConnection automapaConnection = new ServiceConnection() { // from class: pl.net.abakus.eremiza.framework.Operations.20
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Operations.this.automapaInterface = AutomapaApiV2.Stub.asInterface(iBinder);
            try {
                Operations.this.automapaInterface.registerCallback(Operations.this.automapaCallback);
                Operations.this.automapaExists = true;
            } catch (Exception e) {
                Utils.log(e);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Operations.this.automapaInterface = null;
        }
    };
    private ITerminalServiceCallback serviceCallback = new ITerminalServiceCallback.Stub() { // from class: pl.net.abakus.eremiza.framework.Operations.21
        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewGpsData(Location location, int i) {
            Operations.this.currentLocation = location;
            try {
                if (Operations.this.isLocationAccurate()) {
                    synchronized (Operations.this.alarmWaitObject) {
                        Operations.this.alarmWaitObject.notifyAll();
                    }
                }
            } catch (Exception e) {
                Utils.log(e, "Błąd sprawdzania dokładności lokalizacji: ");
            }
            Operations.this.onLocationReceived(new LocationEventObject(Operations.this, location, i));
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewSyncMessage(SyncMessage syncMessage) {
            Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, syncMessage));
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleMediaEntryChanged(MediaEntry mediaEntry, boolean z) {
            if (z) {
                Operations.this.currentProcessedMediaId = mediaEntry.getId();
            }
            Operations.this.onMediaEntryChanged(new MediaEntryEventObject(Operations.this, mediaEntry, z));
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewGpxTrackPoint(GeoPos geoPos, float f) {
            Operations.this.onGpxTrackPointAdded(new GpxRecordingChangedEventObject(Operations.this, geoPos, Float.valueOf(f)));
        }
    };
    private AutomapaApiV2Callback.Stub automapaCallback = new AutomapaApiV2Callback.Stub() { // from class: pl.net.abakus.eremiza.framework.Operations.22
        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onCalculateRoad(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onClose(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onDeleteRoad(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onDeleteRoadPoint(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onGetAmApiVersion(ApiVersionInfo apiVersionInfo) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onGetAmVersion(VersionInfo versionInfo) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onGetRoadInfo(RoadInfo roadInfo) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onGetRoadParameters(RoadParameters roadParameters) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onGetRoadPoint(RoadPoint roadPoint) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onLoadRoad(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onSaveRoad(RoadSave roadSave) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onSetRoadParameters(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onSetRoadPoint(ResultStatus resultStatus) {
        }

        @Override // pl.aqurat.common.api.AutomapaApiV2Callback
        public void onInit(ResultStatus resultStatus) {
            if (resultStatus != null && resultStatus.isSuccess() && "Already running".equals(resultStatus.getMsg())) {
                Operations.this.showNaviWithDirections(false);
            }
            final GeoPos geoPos = Operations.this.previousGeoPos;
            if (geoPos == null || Operations.this.currentLocation == null || Operations.this.automapaStarted) {
                return;
            }
            Operations.this.automapaStarted = true;
            new Thread(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.22.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (!Operations.this.automapaRunning) {
                            Thread.sleep(2500L);
                        }
                        if (Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.deleteRoad();
                        }
                        Thread.sleep(333L);
                        RoadPoint roadPoint = new RoadPoint(null, new GeoPoint(Operations.this.currentLocation.getLongitude(), Operations.this.currentLocation.getLatitude()), 0, 0, 0);
                        if (Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.setRoadPoint(roadPoint);
                        }
                        Thread.sleep(333L);
                        RoadPoint roadPoint2 = new RoadPoint(null, new GeoPoint(geoPos.getLongitude(), geoPos.getLatitude()), 2, 0, 0);
                        if (Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.setRoadPoint(roadPoint2);
                        }
                        Thread.sleep(333L);
                        if (Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.calculateRoad();
                            Operations.this.showStatusButton(true);
                        }
                    } catch (Exception e) {
                        Utils.log(e);
                    }
                }
            }).start();
        }
    };

    private Operations() {
    }

    public static Operations getInstance() {
        if (instance == null) {
            instance = new Operations();
        }
        return instance;
    }

    public Location getCurrentLocation() {
        return this.currentLocation;
    }

    public void setCurrentLocation(Location location) {
        if (location != null && (this.currentLocation == null || location.getTime() != this.currentLocation.getTime())) {
            this.currentLocation = location;
        }
        onLocationReceived(new LocationEventObject(this, location == null ? null : this.currentLocation, getLocationReportingState()));
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    public List<TileCache> getMapTileCaches() {
        return this.mapTileCaches;
    }

    public boolean isStarted() {
        return !this.shouldStop;
    }

    public boolean isConnected() {
        return this.connected;
    }

    public boolean isFileDbConfigured() {
        return !Utils.isStringNullOrEmpty(this.fileDbAddress);
    }

    public Long getCurrentProcessedMediaId() {
        return this.currentProcessedMediaId;
    }

    public void setUp(ServiceConfiguration serviceConfiguration, boolean z) {
        setUp(null, serviceConfiguration, z);
    }

    public void setUp(Context context, ServiceConfiguration serviceConfiguration, boolean z) {
        if (context != null) {
            this.mainContext = context;
            this.mainHandler = new Handler(context.getMainLooper());
        }
        if (serviceConfiguration != null) {
            this.apiPath = serviceConfiguration.getApiPath();
            this.showErrors = serviceConfiguration.getShowErrors();
            this.fileDbAddress = serviceConfiguration.getFileDbAddress();
            ITerminalService iTerminalService = this.serviceInterface;
            if (iTerminalService != null) {
                try {
                    iTerminalService.configure(serviceConfiguration, z);
                    return;
                } catch (Exception e) {
                    Utils.log(e, "Błąd przesyłania konfiguracji usługi: ");
                    if (this.showErrors) {
                        onExceptionOccured(new ExceptionEventObject(this, e, "Błąd przesyłania konfiguracji usługi: "));
                        return;
                    } else {
                        onShowText(new ShowTextEventObject(this, "Błąd przesyłania konfiguracji usługi"));
                        return;
                    }
                }
            }
            this.pendingConfig = serviceConfiguration;
        }
    }

    public void setMainActivity(Activity activity) {
        this.mainActivity = activity;
    }

    public void start(Activity activity) {
        this.mainActivity = activity;
        start(activity.getApplicationContext());
    }

    public void start(Context context) {
        this.shouldStop = false;
        this.mainContext = context;
        this.mainHandler = new Handler(this.mainContext.getMainLooper());
        this.connected = Connectivity.isConnected(this.mainContext);
        this.locationManager = (LocationManager) this.mainContext.getSystemService("location");
        this.notificationManager = (NotificationManager) this.mainContext.getSystemService(Constants.NOTIFICATION_INTENT);
        if (this.senderThread == null) {
            Thread thread = new Thread(new SenderMethod());
            this.senderThread = thread;
            thread.start();
        }
        Intent intent = new Intent(this.mainContext, (Class<?>) TerminalService.class);
        if (!TerminalService.isRunning()) {
            if (Build.VERSION.SDK_INT >= 26) {
                this.mainContext.startForegroundService(intent);
            } else {
                this.mainContext.startService(intent);
            }
        }
        if (this.serviceInterface == null) {
            this.mainContext.bindService(intent, this.serviceConnection, 1);
        }
        if (this.automapaInterface == null) {
            try {
                Intent intent2 = new Intent("pl.aqurat.automapa.API_V2");
                intent2.setPackage("pl.aqurat.automapa");
                this.mainContext.bindService(intent2, this.automapaConnection, 1);
            } catch (Exception e) {
                Utils.log(e);
                this.automapaInterface = null;
            }
        }
        if (ContextCompat.checkSelfPermission(this.mainContext, "android.permission.ACCESS_FINE_LOCATION") == 0) {
            List<String> allProviders = this.locationManager.getAllProviders();
            Collections.sort(allProviders);
            Iterator<String> it = allProviders.iterator();
            while (it.hasNext()) {
                Location lastKnownLocation = this.locationManager.getLastKnownLocation(it.next());
                if (lastKnownLocation != null && TimeUnit.MILLISECONDS.toDays(Math.abs(lastKnownLocation.getTime() - System.currentTimeMillis())) <= 7) {
                    if (this.currentLocation == null) {
                        this.currentLocation = lastKnownLocation;
                    } else if (lastKnownLocation.getTime() - this.currentLocation.getTime() > 180000) {
                        this.currentLocation = lastKnownLocation;
                    }
                }
            }
        }
        this.mainContext.registerReceiver(this.networkStateBroadcastReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
    }

    public void close(boolean z) {
        this.shouldStop = true;
        Context context = this.mainContext;
        if (context != null) {
            try {
                context.unregisterReceiver(this.networkStateBroadcastReceiver);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        dismissStatusButton();
        if (getGpxRecordingState() == 1) {
            stopGpxRecording(true);
        }
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.unregisterCallback(this.serviceCallback);
            } catch (Exception e2) {
                Utils.log(e2);
            }
            try {
                Context context2 = this.mainContext;
                if (context2 != null) {
                    context2.unbindService(this.serviceConnection);
                }
            } catch (Exception e) {
                Utils.log(e, "Błąd odłączania usługi: ");
            }
            this.serviceInterface = null;
        }
        AutomapaApiV2 automapaApiV2 = this.automapaInterface;
        if (automapaApiV2 != null) {
            try {
                automapaApiV2.unregisterCallback();
                this.automapaInterface.close();
            } catch (Exception e3) {
                Utils.log(e3);
            }
        }
        try {
            Context context3 = this.mainContext;
            if (context3 != null) {
                context3.unbindService(this.automapaConnection);
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd odłączania AutoMapa: ");
        }
        this.automapaInterface = null;
        Thread thread = this.senderThread;
        if (thread != null) {
            try {
                thread.join(1000L);
            } catch (Exception e4) {
                Utils.log(e4, "Błąd oczekiwania na zakończenie wątku wysyłania: ");
            }
            this.senderThread.interrupt();
            this.senderThread = null;
        }
        Iterator<TileCache> it = this.mapTileCaches.iterator();
        while (it.hasNext()) {
            it.next().destroy();
        }
        this.mapTileCaches.clear();
        if (this.currentUser != null && this.mainContext != null) {
            new DatabaseAdapter(this.mainContext).clearPendingStatuses(this.currentUser.getBsisId());
        }
        this.datagramQueue.clear();
        if (z) {
            this.currentUser = null;
            this.mainContext = null;
            this.mainActivity = null;
            this.mainHandler = null;
        }
    }

    public void logout(Boolean bool, Intent intent) {
        close(false);
        Context context = this.mainContext;
        if (context != null) {
            context.stopService(new Intent(this.mainContext, (Class<?>) TerminalService.class));
            if (this.currentUser != null && bool != null) {
                if (bool.booleanValue()) {
                    new DatabaseAdapter(this.mainContext).clearUser(this.currentUser.getId());
                } else {
                    new DatabaseAdapter(this.mainContext).logoutUser(this.currentUser.getId());
                }
            }
        }
        this.currentUser = null;
        if (this.mainActivity != null) {
            Intent intent2 = new Intent(this.mainActivity, (Class<?>) LoginActivity.class);
            intent2.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            if (intent != null) {
                intent2.putExtras(intent);
            }
            this.mainActivity.startActivity(intent2);
            this.mainActivity.finish();
        } else if (this.mainContext != null) {
            Intent intent3 = new Intent(this.mainContext, (Class<?>) LoginActivity.class);
            intent3.setFlags(335544320);
            if (intent != null) {
                intent3.putExtras(intent);
            }
            this.mainContext.startActivity(intent3);
        }
        this.mainContext = null;
        this.mainActivity = null;
        this.mainHandler = null;
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x006e  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0085  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x0099  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00be  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public pl.net.abakus.eremiza.framework.ApiGetResponse login(android.content.SharedPreferences r22, java.lang.String r23, java.lang.String r24, boolean r25) {
        /*
            Method dump skipped, instruction units count: 395
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.framework.Operations.login(android.content.SharedPreferences, java.lang.String, java.lang.String, boolean):pl.net.abakus.eremiza.framework.ApiGetResponse");
    }

    public void setCurrentUserLoggedIn() {
        User user = this.currentUser;
        if (user != null) {
            user.setLoggedIn(true);
            new DatabaseAdapter(this.mainContext).saveUser(this.currentUser);
        }
    }

    public List<Adm> getAdmList(Date date) {
        String str = "Synchronization/GetAdmList";
        try {
            str = "Synchronization/GetAdmList" + (date != null ? "?lastModified=" + URLEncoder.encode(this.jsonDateFormat.format(date), "UTF-8") : "");
        } catch (UnsupportedEncodingException e) {
            Utils.log(e);
        }
        return (List) getDataFromApiSync(str, "Błąd pobierania listy ADM", new TypeToken<ArrayList<Adm>>() { // from class: pl.net.abakus.eremiza.framework.Operations.2
        });
    }

    public List<Alarm> getAlarmList(int i, int i2) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        return (List) getDataFromApiSync("Alarm/GetAlarmList?ouId=" + this.currentUser.getBsisOuId() + "&count=" + i + "&offset=" + i2, "Błąd pobierania listy alarmów", new TypeToken<ArrayList<Alarm>>() { // from class: pl.net.abakus.eremiza.framework.Operations.3
        });
    }

    public List<Alarm> getCcNotificationList(int i, int i2) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        return (List) getDataFromApiSync("Commune/GetNotificationList?orgId=" + this.currentUser.getCcOrgId() + "&ouId=" + this.currentUser.getBsisOuId() + "&count=" + i + "&offset=" + i2, "Błąd pobierania listy powiadomień", new TypeToken<ArrayList<Alarm>>() { // from class: pl.net.abakus.eremiza.framework.Operations.4
        });
    }

    public List<AlarmedPerson> getAlarmedPersonList(long j) {
        return (List) getDataFromApiSync("Alarm/GetAlarmedPersonList?alarmId=" + j, "Błąd pobierania listy zaalarmowanych osób", new TypeToken<ArrayList<AlarmedPerson>>() { // from class: pl.net.abakus.eremiza.framework.Operations.5
        });
    }

    public List<Note> getNoteList(int i, int i2) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        return (List) getDataFromApiSync("Note/GetNoteList?bsisId=" + this.currentUser.getBsisId() + "&count=" + i + "&offset=" + i2, "Błąd pobierania listy notatek", new TypeToken<ArrayList<Note>>() { // from class: pl.net.abakus.eremiza.framework.Operations.6
        });
    }

    public List<ChatMessage> getChatMessageList(int i, int i2) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        return (List) getDataFromApiSync("ChatMessage/GetChatMessageList?ouId=" + this.currentUser.getBsisOuId() + "&count=" + i + "&offset=" + i2, "Błąd pobierania listy wiadomości", new TypeToken<ArrayList<ChatMessage>>() { // from class: pl.net.abakus.eremiza.framework.Operations.7
        });
    }

    public List<Bsis> getSimpleBsisList(BsisKind bsisKind) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        return (List) getDataFromApiSync("Bsis/GetSimpleBsisList?ouId=" + this.currentUser.getBsisOuId() + "&kind=" + bsisKind.getNumber(), "Błąd pobierania listy elementów BSIS", new TypeToken<ArrayList<Bsis>>() { // from class: pl.net.abakus.eremiza.framework.Operations.8
        });
    }

    public List<BaseUser> getUnauthorizedUserList(ApiGetResponse apiGetResponse) {
        return (List) getDataFromApiSync("User/GetUnauthorizedUserList", "Błąd pobierania listy użytkowników", new TypeToken<ArrayList<BaseUser>>() { // from class: pl.net.abakus.eremiza.framework.Operations.9
        }, apiGetResponse);
    }

    public List<CatalogValue> getCatalogValueList(CatalogKind catalogKind, Date date) {
        if (this.currentUser == null) {
            return new ArrayList();
        }
        String str = "Synchronization/GetCatalogValueList?kind=" + catalogKind.getNumber();
        try {
            str = str + (date != null ? "&lastModified=" + URLEncoder.encode(this.jsonDateFormat.format(date), "UTF-8") : "");
        } catch (UnsupportedEncodingException e) {
            Utils.log(e);
        }
        return (List) getDataFromApiSync(str, "Błąd pobierania katalogu " + catalogKind, new TypeToken<ArrayList<CatalogValue>>() { // from class: pl.net.abakus.eremiza.framework.Operations.10
        });
    }

    public ArrayList<Gps> getSisPosList(int i, BsisKind bsisKind, ApiGetResponse apiGetResponse) {
        String str;
        User user = this.currentUser;
        if (user == null || this.currentLocation == null) {
            return new ArrayList<>();
        }
        if (user.getCcOrgId() != null) {
            str = "Commune/GetSisPosList?orgId=" + this.currentUser.getCcOrgId() + "&distance=" + i + "&longitude=" + this.currentLocation.getLongitude() + "&latitude=" + this.currentLocation.getLatitude();
        } else {
            str = "Terminal/GetSisPosList?distance=" + i + "&longitude=" + this.currentLocation.getLongitude() + "&latitude=" + this.currentLocation.getLatitude();
        }
        if (bsisKind != null) {
            str = str + "&kind=" + bsisKind.getNumber();
        }
        return (ArrayList) getDataFromApiSync(str, "Błąd pobierania lokalizacji SiS", new TypeToken<ArrayList<Gps>>() { // from class: pl.net.abakus.eremiza.framework.Operations.11
        }, apiGetResponse);
    }

    public void synchronizeFileDbAddress() {
        if (this.currentUser == null || this.mainContext == null) {
            return;
        }
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(this.apiPath + "Terminal/GetFileDbAddress", HttpConnection.RequestMethod.GET);
            httpConnection.setHeader("Content-Type", "text/plain");
            httpConnection.setHeader("JWT", Utils.createJwtHeader(this.currentUser.getLogin(), this.currentUser.getPasswordHash()));
            if (!httpConnection.execute()) {
                throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
            }
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.mainContext);
            String response = httpConnection.getResponse();
            this.fileDbAddress = response;
            if (!Utils.isStringNullOrEmpty(response)) {
                this.fileDbAddress = this.fileDbAddress.endsWith("/") ? this.fileDbAddress : this.fileDbAddress + "/";
            }
            defaultSharedPreferences.edit().putString(this.mainContext.getString(R.string.FILE_DB_ADDRESS_SETTING), this.fileDbAddress).commit();
        } catch (Exception e) {
            if ((e instanceof NetworkException ? ((NetworkException) e).getStatusCode() : TypedValues.Position.TYPE_PERCENT_WIDTH) != 405) {
                Utils.log(e, "Błąd pobierania adresu FileDB: ");
                if (this.showErrors) {
                    onExceptionOccured(new ExceptionEventObject(this, e, "Błąd pobierania adresu serwera FileDB: "));
                } else {
                    onShowText(new ShowTextEventObject(this, "Błąd pobierania adresu serwera FileDB"));
                }
            }
        } finally {
            httpConnection.close();
        }
    }

    public void synchronizeCatalogs() {
        if (this.mainContext == null) {
            return;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
        List<CatalogValue> catalogValueList = getInstance().getCatalogValueList(CatalogKind.CHAT_MESSAGE_TEMPLATE, databaseAdapter.getLastCatalogValueModified(CatalogKind.CHAT_MESSAGE_TEMPLATE));
        if (catalogValueList.size() > 0) {
            Iterator<CatalogValue> it = catalogValueList.iterator();
            while (it.hasNext()) {
                try {
                    databaseAdapter.saveCatalogValue(it.next());
                } catch (Exception e) {
                    Utils.log(e);
                }
            }
        }
        List<Adm> admList = getInstance().getAdmList(databaseAdapter.getLastAdmModified());
        if (admList.size() > 0) {
            Iterator<Adm> it2 = admList.iterator();
            while (it2.hasNext()) {
                try {
                    databaseAdapter.saveAdm(it2.next());
                } catch (Exception e2) {
                    Utils.log(e2);
                }
            }
        }
    }

    public synchronized void synchronizeAlarms(boolean z) {
        if (this.currentUser != null && this.mainContext != null) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
            Alarm alarm = null;
            AlarmNotificationStatus status = null;
            for (Alarm alarm2 : getAlarmList(9, 0)) {
                try {
                    if (alarm2.isValid()) {
                        boolean zIsAlarmPersisted = databaseAdapter.isAlarmPersisted(alarm2);
                        boolean z2 = alarm == null && !alarm2.isDeleted() && (alarm2.getBsisId() == null || alarm2.getBsisId().longValue() != this.currentUser.getBsisId()) && System.currentTimeMillis() < alarm2.getExpiration().getTime() && !zIsAlarmPersisted;
                        if (zIsAlarmPersisted) {
                            alarm2.setTimeCost(databaseAdapter.getAlarmTimeCost(alarm2.getId()));
                        } else if (z2 && alarm2.getLatLong() != null && this.currentLocation != null) {
                            try {
                                alarm2.setTimeCost(new GeocoderAbakus(this.currentUser).getTimeCost(alarm2.getLatitude().doubleValue(), alarm2.getLongitude().doubleValue(), this.currentLocation.getLatitude(), this.currentLocation.getLongitude()));
                            } catch (Exception e) {
                                Utils.log(e);
                            }
                        }
                        if (z2 && this.currentUser.getBsisKind() != BsisKind.VEHICLE) {
                            if (z) {
                                status = alarm2.getStatus();
                            } else if (alarm2.getStatus() == AlarmNotificationStatus.NOTIFIED) {
                                alarm2.setDelivered(alarm2.getDelivered() + 1);
                                alarm2.setConfirmed(alarm2.getConfirmed() + 1);
                                alarm2.setStatus(AlarmNotificationStatus.CONFIRMED);
                            }
                        }
                        databaseAdapter.saveAlarm(alarm2);
                        if (!zIsAlarmPersisted || alarm2.getStatus() == AlarmNotificationStatus.NOTIFIED) {
                            sendAlarmStatusAsync(alarm2, AlarmNotificationStatus.DELIVERED, z);
                        }
                        if (z2 && this.currentUser.getBsisKind() != BsisKind.VEHICLE) {
                            alarm = alarm2;
                        }
                    }
                } catch (Exception e2) {
                    Utils.log(e2);
                }
            }
            if (alarm != null && (!z || status == AlarmNotificationStatus.NOTIFIED)) {
                ITerminalService iTerminalService = this.serviceInterface;
                if (iTerminalService != null) {
                    try {
                        iTerminalService.showOngoingAlarm(alarm, z);
                    } catch (Exception e3) {
                        Utils.log(e3, "Błąd pokazywania nowego alarmu: ");
                        if (this.showErrors) {
                            onExceptionOccured(new ExceptionEventObject(this, e3, "Błąd pokazywania nowego alarmu: "));
                        } else {
                            onShowText(new ShowTextEventObject(this, "Błąd pokazywania nowego alarmu"));
                        }
                    }
                } else {
                    this.pendingAlarm = new Pair<>(alarm, Boolean.valueOf(z));
                }
            }
            Handler handler = this.mainHandler;
            if (handler != null) {
                handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.12
                    @Override // java.lang.Runnable
                    public void run() {
                        Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, new SyncMessage(SyncKind.ALARM)));
                    }
                }, 500L);
            } else {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(SyncKind.ALARM)));
            }
        }
    }

    public synchronized void synchronizeCcNotifications() {
        User user = this.currentUser;
        if (user != null && user.getCcOrgId() != null && this.mainContext != null) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
            for (Alarm alarm : getCcNotificationList(5, 0)) {
                try {
                    if (alarm.isValid()) {
                        alarm.setStatus(AlarmNotificationStatus.DELIVERED);
                        alarm.setBsisId(Long.valueOf(this.currentUser.getBsisId()));
                        databaseAdapter.saveAlarm(alarm);
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
            }
        }
    }

    public synchronized void synchronizeNotes() {
        if (this.currentUser != null && this.mainContext != null) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
            Iterator<Note> it = databaseAdapter.getNoteToSynchronizeList(this.currentUser.getBsisId()).iterator();
            while (it.hasNext()) {
                sendNote(it.next(), false);
            }
            for (Note note : getNoteList(10, 0)) {
                try {
                    if (note.isValid()) {
                        note.setId(databaseAdapter.getNoteId(note.getRemizaId()));
                        note.setStatus(NoteStatus.SENT);
                        databaseAdapter.saveNote(note);
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
            }
            Handler handler = this.mainHandler;
            if (handler != null) {
                handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.13
                    @Override // java.lang.Runnable
                    public void run() {
                        Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, new SyncMessage(SyncKind.NOTE)));
                    }
                }, 500L);
            } else {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(SyncKind.NOTE)));
            }
        }
    }

    public synchronized void synchronizeChatMessages() {
        if (this.currentUser != null && this.mainContext != null) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
            Iterator<ChatMessage> it = databaseAdapter.getChatMessageToSynchronizeList(this.currentUser.getBsisId()).iterator();
            while (it.hasNext()) {
                sendChatMessage(it.next(), false);
            }
            for (ChatMessage chatMessage : getChatMessageList(10, 0)) {
                try {
                    if (chatMessage.isValid()) {
                        chatMessage.setId(databaseAdapter.getChatMessageId(chatMessage.getRemizaId()));
                        chatMessage.setRead(databaseAdapter.isChatMessageRead(chatMessage.getId()));
                        chatMessage.setStatus(NoteStatus.SENT);
                        databaseAdapter.saveChatMessage(chatMessage);
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
            }
            Handler handler = this.mainHandler;
            if (handler != null) {
                handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.14
                    @Override // java.lang.Runnable
                    public void run() {
                        Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, new SyncMessage(SyncKind.CHAT_MESSAGE)));
                    }
                }, 500L);
            } else {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(SyncKind.CHAT_MESSAGE)));
            }
        }
    }

    public void clearNotification(int i) {
        NotificationManager notificationManager = this.notificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(i);
        }
    }

    public void clearNotification(String str, int i) {
        NotificationManager notificationManager = this.notificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(str, i);
        }
    }

    public synchronized void synchronizeAdmin() {
        if (this.currentUser != null && this.mainContext != null) {
            List<BaseUser> unauthorizedUserList = getUnauthorizedUserList(null);
            Context context = this.mainContext;
            if (context != null) {
                PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(this.mainContext.getString(R.string.ADMIN_WARNING_SETTING), unauthorizedUserList != null && unauthorizedUserList.size() > 0).commit();
            }
            Handler handler = this.mainHandler;
            if (handler != null) {
                handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.15
                    @Override // java.lang.Runnable
                    public void run() {
                        Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, new SyncMessage(SyncKind.NEW_USER)));
                    }
                }, 500L);
            } else {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(SyncKind.NEW_USER)));
            }
        }
    }

    public int getLocationReportingState() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService == null) {
            return 0;
        }
        try {
            return iTerminalService.getLocationReportingState();
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania stanu funkcji raportowania pozycji: ");
            if (this.showErrors) {
                onExceptionOccured(new ExceptionEventObject(this, e, "Błąd pobierania stanu funkcji raportowania pozycji: "));
                return 0;
            }
            onShowText(new ShowTextEventObject(this, "Błąd pobierania stanu funkcji raportowania pozycji"));
            return 0;
        }
    }

    public void setLocationReporting(int i, int i2, int i3) {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.setLocationReporting(i, i2, i3);
            } catch (Exception e) {
                Utils.log(e, "Błąd zmiany funkcji raportowania pozycji: ");
                if (this.showErrors) {
                    onExceptionOccured(new ExceptionEventObject(this, e, "Błąd zmiany funkcji raportowania pozycji: "));
                } else {
                    onShowText(new ShowTextEventObject(this, "Błąd zmiany funkcji raportowania pozycji"));
                }
            }
        }
    }

    public void setPrevLocationReporting() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.setPrevLocationReporting();
            } catch (Exception e) {
                Utils.log(e, "Błąd zmiany funkcji raportowania pozycji: ");
                if (this.showErrors) {
                    onExceptionOccured(new ExceptionEventObject(this, e, "Błąd zmiany funkcji raportowania pozycji: "));
                } else {
                    onShowText(new ShowTextEventObject(this, "Błąd zmiany funkcji raportowania pozycji"));
                }
            }
        }
    }

    public List<GeoPos> getGpxRecording() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService == null) {
            return null;
        }
        try {
            return iTerminalService.getGpxRecording();
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania aktualnej trasy GPX: ");
            if (this.showErrors) {
                onExceptionOccured(new ExceptionEventObject(this, e, "Błąd pobierania aktualnej trasy GPX: "));
                return null;
            }
            onShowText(new ShowTextEventObject(this, "Błąd pobierania aktualnej trasy GPX"));
            return null;
        }
    }

    public int getGpxRecordingState() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService == null) {
            return 0;
        }
        try {
            return iTerminalService.getGpxRecordingState();
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania stanu nagrywania trasy GPX: ");
            if (this.showErrors) {
                onExceptionOccured(new ExceptionEventObject(this, e, "Błąd pobierania stanu nagrywania trasy GPX: "));
                return 0;
            }
            onShowText(new ShowTextEventObject(this, "Błąd pobierania stanu nagrywania trasy GPX"));
            return 0;
        }
    }

    public void startGpxRecording(boolean z) {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.startGpxRecording(z);
            } catch (Exception e) {
                Utils.log(e, "Błąd włączania nagrywania trasy GPX: ");
                if (this.showErrors) {
                    onExceptionOccured(new ExceptionEventObject(this, e, "Błąd włączania nagrywania trasy GPX: "));
                } else {
                    onShowText(new ShowTextEventObject(this, "Błąd włączania nagrywania trasy GPX"));
                }
            }
            onGpxRecordingStateChanged(new GpxRecordingChangedEventObject(this, 1, z ? null : Float.valueOf(0.0f)));
        }
    }

    public void stopGpxRecording(boolean z) {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.stopGpxRecording(z);
            } catch (Exception e) {
                Utils.log(e, "Błąd wyłączania nagrywania trasy GPX: ");
                if (this.showErrors) {
                    onExceptionOccured(new ExceptionEventObject(this, e, "Błąd wyłączania nagrywania trasy GPX: "));
                } else {
                    onShowText(new ShowTextEventObject(this, "Błąd wyłączania nagrywania trasy GPX"));
                }
            }
            onGpxRecordingStateChanged(new GpxRecordingChangedEventObject(this, z ? 0 : 2, z ? Float.valueOf(0.0f) : null));
        }
    }

    public boolean isNaviWithDirectionsRunning(boolean z) {
        if (!z && this.automapaInterface == null && Utils.isGoogleMapsRunning(this.mainContext)) {
            return true;
        }
        return (this.automapaInterface == null || this.previousGeoPos == null || !Utils.isAutomapaRunning(this.mainContext)) ? false : true;
    }

    public boolean navigateWithDirections(final Fragment fragment, final GeoPos geoPos, boolean z) {
        if (z && !this.locationManager.isProviderEnabled("gps")) {
            Utils.showDialogGpsDisabled(fragment, Constants.GPS_ENABLE_FOR_NAVIGATION_CODE);
            return false;
        }
        if (this.currentLocation == null) {
            Toast.makeText(fragment.getActivity(), "Brak lokalizacji.\nProszę spróbować za chwilę", 1).show();
            return false;
        }
        if (geoPos == null) {
            Toast.makeText(fragment.getActivity(), "Alarm nie posiada lokalizacji.\nNawigacja jest niemożliwa!", 1).show();
            return false;
        }
        new Thread(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.16
            @Override // java.lang.Runnable
            public void run() {
                if (Operations.this.automapaExists && Operations.this.automapaInterface == null) {
                    try {
                        Thread.sleep(500L);
                        for (int i = 25; i > 0; i--) {
                            if (Operations.this.automapaInterface != null) {
                                break;
                            }
                            Thread.sleep(100L);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        Utils.log(e, "Oczekiwanie na AutoMapa przerwane: ");
                    } catch (Exception e) {
                        Utils.log(e, "Błąd oczekiwania na AutoMapa: ");
                    }
                }
                if (Operations.this.automapaInterface != null) {
                    try {
                        Operations.this.automapaStarted = false;
                        Operations.this.previousGeoPos = geoPos;
                        Operations operations = Operations.this;
                        operations.automapaRunning = operations.isNaviWithDirectionsRunning(true);
                        if (!Operations.this.automapaRunning && Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.init(true);
                            Thread.sleep(1000L);
                        }
                        if (Operations.this.automapaInterface != null) {
                            Operations.this.automapaInterface.init(false);
                            return;
                        }
                        return;
                    } catch (Exception e2) {
                        Utils.log(e2);
                        if (Operations.this.showErrors) {
                            Operations.this.onExceptionOccured(new ExceptionEventObject(Operations.this, e2, "Błąd uruchamiania programu AutoMapa: "));
                            return;
                        } else {
                            Operations.this.onShowText(new ShowTextEventObject(Operations.this, "Błąd uruchamiania programu AutoMapa"));
                            return;
                        }
                    }
                }
                try {
                    String description = geoPos.getDescription();
                    String str = "http://maps.google.com/maps?daddr=" + geoPos.getLatitude() + "," + geoPos.getLongitude();
                    if (!Utils.isStringNullOrEmpty(description)) {
                        str = str + " (" + Uri.encode(description) + ")";
                    }
                    boolean zIsNaviWithDirectionsRunning = Operations.this.isNaviWithDirectionsRunning(false);
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setData(Uri.parse(str));
                    intent.setClassName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity");
                    fragment.getActivity().startActivity(intent);
                    Thread.sleep(zIsNaviWithDirectionsRunning ? 1500L : 3000L);
                    Operations.this.showStatusButton(false);
                } catch (Exception e3) {
                    Utils.log(e3);
                    if (Operations.this.showErrors) {
                        Operations.this.onExceptionOccured(new ExceptionEventObject(Operations.this, e3, "Błąd uruchamiania programu Mapy Google: "));
                    } else {
                        Operations.this.onShowText(new ShowTextEventObject(Operations.this, "Błąd uruchamiania programu Mapy Google"));
                    }
                }
            }
        }).start();
        return true;
    }

    public void showNaviWithDirections(boolean z) {
        boolean z2;
        try {
            Intent launchIntentForPackage = this.mainContext.getPackageManager().getLaunchIntentForPackage("pl.aqurat.automapa");
            if (launchIntentForPackage == null) {
                launchIntentForPackage = this.mainContext.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.maps");
                z2 = false;
            } else {
                z2 = true;
            }
            if (launchIntentForPackage != null) {
                this.mainContext.startActivity(launchIntentForPackage);
                if (z) {
                    Thread.sleep(isNaviWithDirectionsRunning(false) ? 1000L : 2500L);
                    showStatusButton(z2);
                }
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd uruchamiania programu nawigacyjnego: ");
        }
    }

    public void showStatusButton(boolean z) {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.showStatusButton(z);
            } catch (Exception e) {
                Utils.log(e, "Błąd pokazywania przycisku statusu: ");
            }
        }
    }

    public void dismissStatusButton() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.dismissStatusButton();
            } catch (Exception e) {
                Utils.log(e, "Błąd ukrywania przycisku statusu: ");
            }
        }
    }

    public void addExceptionOccuredListener(IExceptionOccuredListener iExceptionOccuredListener) {
        this.listenerList.add(IExceptionOccuredListener.class, iExceptionOccuredListener);
    }

    public void removeExceptionOccuredListener(IExceptionOccuredListener iExceptionOccuredListener) {
        this.listenerList.remove(IExceptionOccuredListener.class, iExceptionOccuredListener);
    }

    public void addShowTextListener(IShowTextListener iShowTextListener) {
        this.listenerList.add(IShowTextListener.class, iShowTextListener);
    }

    public void removeShowTextListener(IShowTextListener iShowTextListener) {
        this.listenerList.remove(IShowTextListener.class, iShowTextListener);
    }

    public void addStatusSentListener(IStatusSentListener iStatusSentListener) {
        this.listenerList.add(IStatusSentListener.class, iStatusSentListener);
    }

    public void removeStatusSentListener(IStatusSentListener iStatusSentListener) {
        this.listenerList.remove(IStatusSentListener.class, iStatusSentListener);
    }

    public void addLocationReceivedListener(ILocationReceivedListener iLocationReceivedListener) {
        this.listenerList.add(ILocationReceivedListener.class, iLocationReceivedListener);
    }

    public void removeLocationReceivedListener(ILocationReceivedListener iLocationReceivedListener) {
        this.listenerList.remove(ILocationReceivedListener.class, iLocationReceivedListener);
    }

    public void addSyncMessageReceivedListener(ISyncMessageReceivedListener iSyncMessageReceivedListener) {
        this.listenerList.add(ISyncMessageReceivedListener.class, iSyncMessageReceivedListener);
    }

    public void removeSyncMessageReceivedListener(ISyncMessageReceivedListener iSyncMessageReceivedListener) {
        this.listenerList.remove(ISyncMessageReceivedListener.class, iSyncMessageReceivedListener);
    }

    public void addConnectionStateChangedListener(IConnectionStateChangedListener iConnectionStateChangedListener) {
        this.listenerList.add(IConnectionStateChangedListener.class, iConnectionStateChangedListener);
    }

    public void removeConnectionStateChangedListener(IConnectionStateChangedListener iConnectionStateChangedListener) {
        this.listenerList.remove(IConnectionStateChangedListener.class, iConnectionStateChangedListener);
    }

    public void addMediaEntryChangedListener(IMediaEntryChangedListener iMediaEntryChangedListener) {
        this.listenerList.add(IMediaEntryChangedListener.class, iMediaEntryChangedListener);
    }

    public void removeMediaEntryChangedListener(IMediaEntryChangedListener iMediaEntryChangedListener) {
        this.listenerList.remove(IMediaEntryChangedListener.class, iMediaEntryChangedListener);
    }

    public void addGpxRecordingChangedListener(IGpxRecordingChangedListener iGpxRecordingChangedListener) {
        this.listenerList.add(IGpxRecordingChangedListener.class, iGpxRecordingChangedListener);
    }

    public void removeGpxRecordingChangedListener(IGpxRecordingChangedListener iGpxRecordingChangedListener) {
        this.listenerList.remove(IGpxRecordingChangedListener.class, iGpxRecordingChangedListener);
    }

    public synchronized void setConnectionStateChanged(ConnectionStateChangedEventObject connectionStateChangedEventObject) {
        if (connectionStateChangedEventObject != null) {
            if (connectionStateChangedEventObject.isConnected() != this.connected) {
                boolean zIsConnected = connectionStateChangedEventObject.isConnected();
                this.connected = zIsConnected;
                ITerminalService iTerminalService = this.serviceInterface;
                if (iTerminalService != null) {
                    try {
                        iTerminalService.setConnectionState(zIsConnected);
                    } catch (Exception e) {
                        Utils.log(e, "Błąd zmiany stanu połączenia: ");
                    }
                }
                if (this.connected && this.mainContext != null) {
                    new Thread(new Runnable() { // from class: pl.net.abakus.eremiza.framework.Operations.17
                        @Override // java.lang.Runnable
                        public void run() {
                            if (Operations.this.currentUser != null && Operations.this.currentUser.getCcOrgId() != null) {
                                Operations.getInstance().synchronizeCcNotifications();
                            }
                            Operations.this.synchronizeAlarms(true);
                            Operations.this.synchronizeChatMessages();
                            if (Operations.this.currentUser == null || Operations.this.currentUser.getBsisKind() != BsisKind.PERSON) {
                                return;
                            }
                            Operations.this.synchronizeNotes();
                            if (Operations.this.currentUser == null || !Operations.this.currentUser.getOrgAdmin()) {
                                return;
                            }
                            Operations.this.synchronizeAdmin();
                        }
                    }).start();
                    FirebaseMessaging.getInstance().getToken().addOnSuccessListener(new OnSuccessListener() { // from class: pl.net.abakus.eremiza.framework.Operations$$ExternalSyntheticLambda0
                        @Override // com.google.android.gms.tasks.OnSuccessListener
                        public final void onSuccess(Object obj) {
                            this.f$0.m1923lambda$setConnectionStateChanged$0$plnetabakuseremizaframeworkOperations((String) obj);
                        }
                    });
                }
                Object[] listenerList = this.listenerList.getListenerList();
                for (int i = 0; i < listenerList.length; i += 2) {
                    if (listenerList[i] == IConnectionStateChangedListener.class) {
                        ((IConnectionStateChangedListener) listenerList[i + 1]).onConnectionStateChanged(connectionStateChangedEventObject);
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: lambda$setConnectionStateChanged$0$pl-net-abakus-eremiza-framework-Operations, reason: not valid java name */
    /* synthetic */ void m1923lambda$setConnectionStateChanged$0$plnetabakuseremizaframeworkOperations(String str) {
        if (Utils.isStringNullOrEmpty(str)) {
            return;
        }
        sendFcmId(str);
    }

    public void clearStatuses() {
        if (this.currentUser == null || this.mainContext == null) {
            return;
        }
        new DatabaseAdapter(this.mainContext).clearStatuses(this.currentUser.getBsisId());
        onStatusSent(new StatusEventObject(this, null, ApiSendStatus.OK));
    }

    public void sendStatus(StatusEvent statusEvent) {
        sendStatus(statusEvent, Calendar.getInstance().getTime());
    }

    public void sendStatus(StatusEvent statusEvent, Date date) {
        if (this.currentUser == null) {
            return;
        }
        Status status = new Status();
        status.setAquireTime(date);
        status.setStatusEvent(statusEvent);
        status.setState(StatusState.PENDING);
        new DatabaseAdapter(this.mainContext).saveStatus(this.currentUser.getBsisId(), status.getStatusEvent(), status.getAquireTime(), status.getState());
        if (isLocationAccurate()) {
            status.setLatitude(Double.valueOf(this.currentLocation.getLatitude()));
            status.setLongitude(Double.valueOf(this.currentLocation.getLongitude()));
            status.setAccuracy(this.currentLocation.hasAccuracy() ? Integer.valueOf((int) this.currentLocation.getAccuracy()) : null);
        }
        sendDataToApiAsync(status, "Terminal/CreateStatus", HttpConnection.RequestMethod.PUT, "Pomyślnie wysłano status \"" + statusEvent + "\"", "Błąd wysyłania statusu \"" + statusEvent + "\"", new StatusProcessedListener(status, this.currentUser));
    }

    public ApiSendStatus sendAlarm(Alarm alarm, boolean z) {
        if (this.currentUser == null) {
            return ApiSendStatus.NETWORK_ERROR;
        }
        alarm.setAquired(Calendar.getInstance().getTime());
        alarm.setBsisId(Long.valueOf(this.currentUser.getBsisId()));
        alarm.setBsisName(this.currentUser.getBsisName());
        alarm.setOuId(this.currentUser.getBsisOuId());
        if (alarm.getKind() != AlarmKind.COMBAT_TEST && (alarm.getLatitude() == null || alarm.getLongitude() == null)) {
            boolean zIsLocationAccurate = isLocationAccurate();
            if (!zIsLocationAccurate && this.locationManager.isProviderEnabled("gps") && PreferenceManager.getDefaultSharedPreferences(this.mainContext).getBoolean(this.mainContext.getString(R.string.LOCALIZE_SETTING), true)) {
                int locationReportingState = getInstance().getLocationReportingState();
                if (locationReportingState != 3) {
                    setLocationReporting(3, 20, 0);
                }
                try {
                    synchronized (this.alarmWaitObject) {
                        this.alarmWaitObject.wait(15000L);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Utils.log(e, "Oczekiwanie na lokalizację przerwane: ");
                } catch (Exception e) {
                    Utils.log(e, "Błąd oczekiwania na lokalizację: ");
                }
                zIsLocationAccurate = isLocationAccurate();
                if (locationReportingState != 3) {
                    setPrevLocationReporting();
                }
            }
            if (zIsLocationAccurate) {
                alarm.setLatitude(Double.valueOf(this.currentLocation.getLatitude()));
                alarm.setLongitude(Double.valueOf(this.currentLocation.getLongitude()));
            }
        }
        if (alarm.getLatitude() != null && alarm.getLongitude() != null) {
            GeocoderAbakus geocoderAbakus = new GeocoderAbakus(this.currentUser);
            try {
                List<Address> fromLocation = geocoderAbakus.getFromLocation(alarm.getLatitude().doubleValue(), alarm.getLongitude().doubleValue(), MaterialCardViewHelper.DEFAULT_FADE_ANIM_DURATION);
                if (fromLocation != null && fromLocation.size() > 0) {
                    String featureName = fromLocation.get(0).getFeatureName();
                    if (featureName == null || featureName.length() <= 1) {
                        featureName = null;
                    }
                    alarm.setAdmTeryt(featureName);
                    alarm.setLocality(fromLocation.get(0).getSubLocality());
                    alarm.setStreet(fromLocation.get(0).getThoroughfare());
                    alarm.setAddrPoint(fromLocation.get(0).getPremises());
                }
            } catch (Exception e2) {
                Utils.log(e2);
            }
            if (this.currentLocation != null) {
                try {
                    alarm.setTimeCost(geocoderAbakus.getTimeCost(alarm.getLatitude().doubleValue(), alarm.getLongitude().doubleValue(), this.currentLocation.getLatitude(), this.currentLocation.getLongitude()));
                } catch (Exception e3) {
                    Utils.log(e3);
                }
            }
        }
        ApiSendResponse apiSendResponseSendDataToApiSync = sendDataToApiSync(new Datagram(HttpConnection.RequestMethod.PUT, this.apiPath + "Alarm/Create", alarm, "Pomyślnie utworzono ".concat(alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarm" : "test gotowości"), ""));
        ApiSendStatus sendStatus = apiSendResponseSendDataToApiSync.getSendStatus();
        if (apiSendResponseSendDataToApiSync.getSendStatus() == ApiSendStatus.OK && (apiSendResponseSendDataToApiSync.getResponseJson() == null || !apiSendResponseSendDataToApiSync.getResponseJson().has("id"))) {
            sendStatus = ApiSendStatus.API_ERROR;
        }
        ApiSendStatus apiSendStatus = sendStatus;
        if (apiSendStatus == ApiSendStatus.OK) {
            try {
                alarm.setId(Long.valueOf(apiSendResponseSendDataToApiSync.getResponseJson().getLong("id")));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania ID alarmu: ");
                alarm.setId(null);
            }
            try {
                alarm.setDelivered(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DELIVERED));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania stanu dostarczenia alarmu: ");
                alarm.setDelivered(0);
            }
            try {
                alarm.setRecVerNo(apiSendResponseSendDataToApiSync.getResponseJson().getLong("recVerNo"));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania wersji rekordu alarmu: ");
                alarm.setRecVerNo(alarm.getRecVerNo() + 1);
            }
            Calendar calendar = Calendar.getInstance();
            try {
                alarm.setModified(this.jsonDateFormat.parse(apiSendResponseSendDataToApiSync.getResponseJson().getString(DatabaseAdapter.COL_MODIFIED)));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania daty modyfikacji alarmu: ");
                alarm.setModified(calendar.getTime());
            }
            try {
                alarm.setExpiration(this.jsonDateFormat.parse(apiSendResponseSendDataToApiSync.getResponseJson().getString(DatabaseAdapter.COL_ALARM_EXPIRATION)));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania daty wygaśnięcia alarmu: ");
                calendar.add(12, 5);
                alarm.setExpiration(calendar.getTime());
            }
            try {
                new DatabaseAdapter(this.mainContext).saveAlarm(alarm);
            } catch (Exception e4) {
                Utils.log(e4);
            }
            if (z) {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(alarm)));
            }
        }
        return apiSendStatus;
    }

    public void sendAlarmStatusAsync(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus, boolean z) {
        if (this.currentUser != null) {
            String str = "Alarm/Status?bsisId=" + this.currentUser.getBsisId() + "&alarmId=" + alarm.getId() + "&status=" + alarmNotificationStatus.getNumber();
            if (isLocationAccurate()) {
                str = str + "&latitude=" + this.currentLocation.getLatitude() + "&longitude=" + this.currentLocation.getLongitude();
            }
            sendDataToApiAsync(null, str, HttpConnection.RequestMethod.POST, "", "Błąd wysłyłania statusu ".concat(alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarmu" : "testu gotowości"), z ? new AlarmStatusProcessedListener(alarm, alarmNotificationStatus) : null);
        }
    }

    public ApiSendStatus sendAlarmStatusSync(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus, boolean z) {
        if (this.currentUser == null) {
            return ApiSendStatus.NETWORK_ERROR;
        }
        String str = "Alarm/Status?bsisId=" + this.currentUser.getBsisId() + "&alarmId=" + alarm.getId() + "&status=" + alarmNotificationStatus.getNumber();
        if (isLocationAccurate()) {
            str = str + "&latitude=" + this.currentLocation.getLatitude() + "&longitude=" + this.currentLocation.getLongitude();
        }
        ApiSendResponse apiSendResponseSendDataToApiSync = sendDataToApiSync(new Datagram(HttpConnection.RequestMethod.POST, this.apiPath + str, null, "Pomyślnie wysłano status ".concat(alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarmu" : "testu gotowości"), ""));
        ApiSendStatus sendStatus = apiSendResponseSendDataToApiSync.getSendStatus();
        if (apiSendResponseSendDataToApiSync.getSendStatus() == ApiSendStatus.OK && apiSendResponseSendDataToApiSync.getResponseJson() == null) {
            sendStatus = ApiSendStatus.API_ERROR;
        }
        ApiSendStatus apiSendStatus = sendStatus;
        if (apiSendStatus == ApiSendStatus.OK) {
            alarm.setStatus(alarmNotificationStatus);
            try {
                alarm.setDelivered(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DELIVERED));
            } catch (Exception e) {
                Utils.log(e);
            }
            try {
                alarm.setConfirmed(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_CONFIRMED));
            } catch (Exception e2) {
                Utils.log(e2);
            }
            try {
                alarm.setDeclined(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DECLINED));
            } catch (Exception e3) {
                Utils.log(e3);
            }
            try {
                alarm.setCommanders(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_COMMANDERS));
            } catch (Exception e4) {
                Utils.log(e4);
            }
            try {
                alarm.setDrivers(apiSendResponseSendDataToApiSync.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DRIVERS));
            } catch (Exception e5) {
                Utils.log(e5);
            }
            try {
                alarm.setDriversCatC(apiSendResponseSendDataToApiSync.getResponseJson().getInt("driversCatC"));
            } catch (Exception e6) {
                Utils.log(e6);
            }
            try {
                alarm.setFirstAid(apiSendResponseSendDataToApiSync.getResponseJson().getInt("firstAid"));
            } catch (Exception e7) {
                Utils.log(e7);
            }
            try {
                new DatabaseAdapter(this.mainContext).saveAlarm(alarm);
            } catch (Exception e8) {
                Utils.log(e8);
            }
            if (alarmNotificationStatus == AlarmNotificationStatus.CONFIRMED && PreferenceManager.getDefaultSharedPreferences(this.mainContext).getBoolean(this.mainContext.getString(R.string.AUTO_POSITION_REPORTING_SETTING), true)) {
                setLocationReporting(3, 900, 2700);
            }
            if (z) {
                onSyncMessageReceived(new SyncMessageEventObject(this, new SyncMessage(alarm)));
            }
        }
        return apiSendStatus;
    }

    public ApiSendStatus sendNote(Note note, boolean z) {
        if (this.currentUser == null) {
            return ApiSendStatus.NETWORK_ERROR;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
        if (z) {
            note.setModified(Calendar.getInstance().getTime());
            if (note.getId() == null && note.getRemizaId() == null) {
                note.setAquired(note.getModified());
                note.setBsisId(this.currentUser.getBsisId());
                note.setRecVerNo(1L);
            } else {
                note.setStatus(NoteStatus.CHANGED);
            }
            try {
                note.setId(Long.valueOf(databaseAdapter.saveNote(note)));
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        ApiSendResponse apiSendResponseSendDataToApiSync = sendDataToApiSync(new Datagram(note.getRemizaId() != null ? HttpConnection.RequestMethod.POST : HttpConnection.RequestMethod.PUT, this.apiPath + (note.getRemizaId() != null ? "Note/Edit" : "Note/Create"), note, "Pomyślnie wysłano notatkę", ""));
        ApiSendStatus sendStatus = apiSendResponseSendDataToApiSync.getSendStatus();
        if (apiSendResponseSendDataToApiSync.getSendStatus() == ApiSendStatus.OK && (apiSendResponseSendDataToApiSync.getResponseJson() == null || !apiSendResponseSendDataToApiSync.getResponseJson().has("id"))) {
            sendStatus = ApiSendStatus.API_ERROR;
        }
        if (sendStatus == ApiSendStatus.OK) {
            try {
                note.setRemizaId(Long.valueOf(apiSendResponseSendDataToApiSync.getResponseJson().getLong("id")));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania ID notatki: ");
                note.setRemizaId(null);
            }
            try {
                note.setRecVerNo(apiSendResponseSendDataToApiSync.getResponseJson().getLong("recVerNo"));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania wersji rekordu notatki: ");
                note.setRecVerNo(note.getRecVerNo() + 1);
            }
            try {
                note.setModified(this.jsonDateFormat.parse(apiSendResponseSendDataToApiSync.getResponseJson().getString(DatabaseAdapter.COL_MODIFIED)));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania daty modyfikacji notatki: ");
                note.setModified(Calendar.getInstance().getTime());
            }
            note.setStatus(NoteStatus.SENT);
        } else if (sendStatus == ApiSendStatus.API_ERROR) {
            note.setStatus(NoteStatus.ERROR);
        }
        try {
            databaseAdapter.saveNote(note);
        } catch (Exception e2) {
            Utils.log(e2);
        }
        return sendStatus;
    }

    public ApiSendStatus sendChatMessage(ChatMessage chatMessage, boolean z) {
        if (this.currentUser == null) {
            return ApiSendStatus.NETWORK_ERROR;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.mainContext);
        if (z) {
            chatMessage.setModified(Calendar.getInstance().getTime());
            if (chatMessage.getId() == null && chatMessage.getRemizaId() == null) {
                chatMessage.setAquired(chatMessage.getModified());
                chatMessage.setOuId(this.currentUser.getBsisOuId());
                chatMessage.setBsisId(Long.valueOf(this.currentUser.getBsisId()));
                chatMessage.setBsisName(this.currentUser.getBsisName());
                chatMessage.setRecVerNo(1L);
            } else {
                chatMessage.setStatus(NoteStatus.CHANGED);
            }
            try {
                chatMessage.setId(Long.valueOf(databaseAdapter.saveChatMessage(chatMessage)));
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        ApiSendResponse apiSendResponseSendDataToApiSync = sendDataToApiSync(new Datagram(chatMessage.getRemizaId() != null ? HttpConnection.RequestMethod.POST : HttpConnection.RequestMethod.PUT, this.apiPath + (chatMessage.getRemizaId() != null ? "ChatMessage/Edit" : "ChatMessage/Create"), chatMessage, "Pomyślnie wysłano wiadomość", ""));
        ApiSendStatus sendStatus = apiSendResponseSendDataToApiSync.getSendStatus();
        if (apiSendResponseSendDataToApiSync.getSendStatus() == ApiSendStatus.OK && (apiSendResponseSendDataToApiSync.getResponseJson() == null || !apiSendResponseSendDataToApiSync.getResponseJson().has("id"))) {
            sendStatus = ApiSendStatus.API_ERROR;
        }
        if (sendStatus == ApiSendStatus.OK) {
            try {
                chatMessage.setRemizaId(Long.valueOf(apiSendResponseSendDataToApiSync.getResponseJson().getLong("id")));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania ID wiadomości: ");
                chatMessage.setRemizaId(null);
            }
            try {
                chatMessage.setRecVerNo(apiSendResponseSendDataToApiSync.getResponseJson().getLong("recVerNo"));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania wersji rekordu wiadomości: ");
                chatMessage.setRecVerNo(chatMessage.getRecVerNo() + 1);
            }
            try {
                chatMessage.setModified(this.jsonDateFormat.parse(apiSendResponseSendDataToApiSync.getResponseJson().getString(DatabaseAdapter.COL_MODIFIED)));
            } catch (Exception e) {
                Utils.log(e, "Błąd parsowania daty modyfikacji wiadomości: ");
                chatMessage.setModified(Calendar.getInstance().getTime());
            }
            chatMessage.setStatus(NoteStatus.SENT);
        } else if (sendStatus == ApiSendStatus.API_ERROR) {
            chatMessage.setStatus(NoteStatus.ERROR);
        }
        try {
            databaseAdapter.saveChatMessage(chatMessage);
        } catch (Exception e2) {
            Utils.log(e2);
        }
        return sendStatus;
    }

    public ApiSendStatus sendUser(BaseUser baseUser) {
        if (this.currentUser == null) {
            return ApiSendStatus.NETWORK_ERROR;
        }
        if (baseUser.getAuthorized() && !baseUser.isDeleted()) {
            return sendDataToApiSync(new Datagram(HttpConnection.RequestMethod.POST, this.apiPath + "User/SetUserAuthorized?userId=" + baseUser.getId(), null, "Pomyślnie zautoryzowano użytkownika", "")).getSendStatus();
        }
        if (!baseUser.getAuthorized() && baseUser.isDeleted()) {
            return sendDataToApiSync(new Datagram(HttpConnection.RequestMethod.POST, this.apiPath + "User/SetUserUnAuthorized?userId=" + baseUser.getId(), null, "Pomyślnie odrzucono użytkownika", "")).getSendStatus();
        }
        return ApiSendStatus.API_ERROR;
    }

    public void sendFcmId(String str) {
        sendDataToApiAsync(Utils.createUserNotificationConfig(), "Terminal/RegisterGcmId?gcmId=" + str, HttpConnection.RequestMethod.POST, "", "Błąd wysyłania identyfikatora FCM", null);
    }

    public void sendMedia(String str, String str2, Long l, boolean z) {
        if (this.currentUser == null) {
            return;
        }
        MediaEntry mediaEntry = new MediaEntry();
        mediaEntry.setBsisId(this.currentUser.getBsisId());
        mediaEntry.setFilePath(str);
        mediaEntry.setAquireTime(Calendar.getInstance().getTime());
        mediaEntry.setSentToFileDB(false);
        mediaEntry.setSentToApi(false);
        mediaEntry.setAlarmId(l);
        mediaEntry.setContentType(str2);
        mediaEntry.setShowInKmKp(z);
        Location location = this.currentLocation;
        if (location != null) {
            mediaEntry.setLatitude(Double.valueOf(location.getLatitude()));
            mediaEntry.setLongitude(Double.valueOf(this.currentLocation.getLongitude()));
        }
        try {
            new DatabaseAdapter(this.mainContext).saveMediaEntry(mediaEntry);
        } catch (Exception e) {
            Utils.log(e);
        }
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.sendMedia(mediaEntry);
            } catch (Exception e2) {
                Utils.log(e2);
            }
        }
    }

    public void clearMediaQueue() {
        ITerminalService iTerminalService = this.serviceInterface;
        if (iTerminalService != null) {
            try {
                iTerminalService.clearMediaQueue();
            } catch (Exception e) {
                Utils.log(e);
            }
        }
    }

    private void sendDataToApiAsync(Object obj, String str, HttpConnection.RequestMethod requestMethod, String str2, String str3, Datagram.OnProcessedListener onProcessedListener) {
        this.datagramQueue.add(new Datagram(requestMethod, this.apiPath + str, obj, str2, str3, onProcessedListener));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ApiSendResponse sendDataToApiSync(Datagram datagram) {
        String str;
        JSONObject jSONObject;
        boolean zIsConnected = Connectivity.isConnected(this.mainContext);
        int statusCode = TypedValues.Position.TYPE_PERCENT_WIDTH;
        if (!zIsConnected || this.currentUser == null) {
            return new ApiSendResponse(TypedValues.Position.TYPE_PERCENT_WIDTH, null);
        }
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(datagram.getApiUri(), datagram.getRequestMethod());
            httpConnection.setHeader("Content-Type", "application/json");
            httpConnection.setHeader("JWT", Utils.createJwtHeader(this.currentUser.getLogin(), this.currentUser.getPasswordHash()));
            String jsonData = datagram.getJsonData();
            if (!Utils.isStringNullOrEmpty(jsonData)) {
                httpConnection.send(jsonData);
            } else {
                httpConnection.execute();
            }
            if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
            }
            if (!Utils.isStringNullOrEmpty(datagram.getSuccessText())) {
                onShowText(new ShowTextEventObject(this, datagram.getSuccessText()));
            }
            if (httpConnection.getResponse() != null) {
                try {
                    jSONObject = new JSONObject(httpConnection.getResponse());
                } catch (Exception e) {
                    Utils.log(e, "Błąd parsowania odpowiedzi JSON: ");
                    jSONObject = null;
                }
            } else {
                jSONObject = null;
            }
            return new ApiSendResponse(httpConnection.getResponseCode(), jSONObject);
        } catch (Exception e) {
            if (e instanceof NetworkException) {
                statusCode = ((NetworkException) e).getStatusCode();
            }
            if (!Utils.isStringNullOrEmpty(datagram.getErrorText())) {
                str = datagram.getErrorText() + " (request: " + datagram.getApiUri() + "): ";
            } else {
                str = "Request: " + datagram.getApiUri();
            }
            Utils.log(e, str);
            if (this.showErrors || statusCode == 401 || statusCode == 409 || statusCode == 403 || statusCode == 412) {
                onExceptionOccured(new ExceptionEventObject(this, e, datagram.getErrorText() + ": "));
            } else if (!Utils.isStringNullOrEmpty(datagram.getErrorText())) {
                onShowText(new ShowTextEventObject(this, datagram.getErrorText()));
            }
            return new ApiSendResponse(statusCode, null);
        } finally {
            httpConnection.close();
        }
    }

    private <T> T getDataFromApiSync(String str, String str2, TypeToken<T> typeToken) {
        User user = this.currentUser;
        String login = user != null ? user.getLogin() : null;
        User user2 = this.currentUser;
        return (T) getDataFromApiSync(str, str2, typeToken, login, user2 != null ? user2.getPasswordHash() : null, null);
    }

    private <T> T getDataFromApiSync(String str, String str2, TypeToken<T> typeToken, ApiGetResponse apiGetResponse) {
        User user = this.currentUser;
        String login = user != null ? user.getLogin() : null;
        User user2 = this.currentUser;
        return (T) getDataFromApiSync(str, str2, typeToken, login, user2 != null ? user2.getPasswordHash() : null, apiGetResponse);
    }

    private <T> T getDataFromApiSync(String str, String str2, TypeToken<T> typeToken, String str3, String str4, ApiGetResponse apiGetResponse) {
        Class<? super T> rawType = typeToken.getRawType();
        T tNewInstance = null;
        if (Collection.class.isAssignableFrom(rawType) || Map.class.isAssignableFrom(rawType)) {
            try {
                tNewInstance = rawType.newInstance();
            } catch (Exception e) {
                Utils.log(e, "Błąd tworzenia instancji typu: " + rawType.getName() + ": ");
            }
        }
        if (!Connectivity.isConnected(this.mainContext) || Utils.isStringNullOrEmpty(str3) || Utils.isStringNullOrEmpty(str4)) {
            if (apiGetResponse != null) {
                apiGetResponse.setResult(ApiSendStatus.NETWORK_ERROR);
            }
            return tNewInstance;
        }
        HttpConnection httpConnection = new HttpConnection();
        try {
            try {
                httpConnection.open(this.apiPath + str, HttpConnection.RequestMethod.GET);
                httpConnection.setHeader("Content-Type", "application/json");
                httpConnection.setHeader("JWT", Utils.createJwtHeader(str3, str4));
            } finally {
                httpConnection.close();
            }
        } catch (Exception e) {
            int statusCode = e instanceof NetworkException ? ((NetworkException) e).getStatusCode() : TypedValues.Position.TYPE_PERCENT_WIDTH;
            if (apiGetResponse != null) {
                apiGetResponse.setResult(statusCode);
                if (apiGetResponse.getResult() == ApiSendStatus.NETWORK_ERROR) {
                    apiGetResponse.setError("Błąd! Brak połączenia z API!");
                }
            }
            Utils.log(e, (!Utils.isStringNullOrEmpty(str2) ? new StringBuilder().append(str2).append(" (request: ").append(str).append("): ") : new StringBuilder("Request: ").append(str)).toString());
            if (this.showErrors || statusCode == 401 || statusCode == 409 || statusCode == 403 || statusCode == 412) {
                onExceptionOccured(new ExceptionEventObject(this, e, str2 + ": "));
            } else if (!Utils.isStringNullOrEmpty(str2)) {
                onShowText(new ShowTextEventObject(this, str2));
            }
        }
        if (!httpConnection.execute()) {
            throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
        }
        if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
            if (apiGetResponse != null) {
                apiGetResponse.setResult(ApiSendStatus.OK);
            }
            tNewInstance = (T) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson(httpConnection.getResponse(), typeToken.getType());
        }
        return tNewInstance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isLocationAccurate() {
        return Utils.isLocationAccurate(this.currentLocation);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onExceptionOccured(ExceptionEventObject exceptionEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IExceptionOccuredListener.class) {
                ((IExceptionOccuredListener) listenerList[i + 1]).onExceptionOccured(exceptionEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStatusSent(StatusEventObject statusEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IStatusSentListener.class) {
                ((IStatusSentListener) listenerList[i + 1]).onNewStatusSent(statusEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onShowText(ShowTextEventObject showTextEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IShowTextListener.class) {
                ((IShowTextListener) listenerList[i + 1]).onShowText(showTextEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLocationReceived(LocationEventObject locationEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == ILocationReceivedListener.class) {
                ((ILocationReceivedListener) listenerList[i + 1]).onLocationReceived(locationEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSyncMessageReceived(SyncMessageEventObject syncMessageEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == ISyncMessageReceivedListener.class) {
                ((ISyncMessageReceivedListener) listenerList[i + 1]).onNewSyncMessageReceived(syncMessageEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMediaEntryChanged(MediaEntryEventObject mediaEntryEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IMediaEntryChangedListener.class) {
                ((IMediaEntryChangedListener) listenerList[i + 1]).onMediaEntryChanged(mediaEntryEventObject);
            }
        }
    }

    private void onGpxRecordingStateChanged(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IGpxRecordingChangedListener.class) {
                ((IGpxRecordingChangedListener) listenerList[i + 1]).onGpxRecordingStateChanged(gpxRecordingChangedEventObject);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGpxTrackPointAdded(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
        Object[] listenerList = this.listenerList.getListenerList();
        for (int i = 0; i < listenerList.length; i += 2) {
            if (listenerList[i] == IGpxRecordingChangedListener.class) {
                ((IGpxRecordingChangedListener) listenerList[i + 1]).onGpxTrackPointAdded(gpxRecordingChangedEventObject);
            }
        }
    }

    private class StatusProcessedListener implements Datagram.OnProcessedListener {
        private User currentUser;
        private Status status;

        public StatusProcessedListener(Status status, User user) {
            this.status = status;
            this.currentUser = user;
        }

        @Override // pl.net.abakus.eremiza.framework.Datagram.OnProcessedListener
        public void onProcessed(Datagram datagram, ApiSendResponse apiSendResponse) {
            if (this.status != null) {
                try {
                    if (apiSendResponse.getSendStatus() == ApiSendStatus.OK) {
                        new DatabaseAdapter(Operations.this.mainContext).saveStatus(this.currentUser.getBsisId(), this.status.getStatusEvent(), this.status.getAquireTime(), StatusState.SET);
                    } else {
                        new DatabaseAdapter(Operations.this.mainContext).saveStatus(this.currentUser.getBsisId(), this.status.getStatusEvent(), this.status.getAquireTime(), StatusState.ERROR);
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
                Operations.this.onStatusSent(new StatusEventObject(Operations.this, this.status, apiSendResponse.getSendStatus()));
            }
        }
    }

    private class AlarmStatusProcessedListener implements Datagram.OnProcessedListener {
        private Alarm alarm;
        private AlarmNotificationStatus status;

        public AlarmStatusProcessedListener(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus) {
            this.alarm = alarm;
            this.status = alarmNotificationStatus;
        }

        @Override // pl.net.abakus.eremiza.framework.Datagram.OnProcessedListener
        public void onProcessed(Datagram datagram, ApiSendResponse apiSendResponse) {
            if (this.alarm == null || apiSendResponse.getSendStatus() != ApiSendStatus.OK) {
                return;
            }
            this.alarm.setStatus(this.status);
            try {
                this.alarm.setDelivered(apiSendResponse.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DELIVERED));
            } catch (Exception e) {
                Utils.log(e);
            }
            try {
                this.alarm.setConfirmed(apiSendResponse.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_CONFIRMED));
            } catch (Exception e2) {
                Utils.log(e2);
            }
            try {
                this.alarm.setDeclined(apiSendResponse.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DECLINED));
            } catch (Exception e3) {
                Utils.log(e3);
            }
            try {
                this.alarm.setCommanders(apiSendResponse.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_COMMANDERS));
            } catch (Exception e4) {
                Utils.log(e4);
            }
            try {
                this.alarm.setDrivers(apiSendResponse.getResponseJson().getInt(DatabaseAdapter.COL_ALARM_DRIVERS));
            } catch (Exception e5) {
                Utils.log(e5);
            }
            try {
                this.alarm.setDriversCatC(apiSendResponse.getResponseJson().getInt("driversCatC"));
            } catch (Exception e6) {
                Utils.log(e6);
            }
            try {
                this.alarm.setFirstAid(apiSendResponse.getResponseJson().getInt("firstAid"));
            } catch (Exception e7) {
                Utils.log(e7);
            }
            try {
                new DatabaseAdapter(Operations.this.mainContext).saveAlarm(this.alarm);
            } catch (Exception e8) {
                Utils.log(e8);
            }
            Operations.this.onSyncMessageReceived(new SyncMessageEventObject(Operations.this, new SyncMessage(this.alarm)));
        }
    }

    private class SenderMethod implements Runnable {
        private SenderMethod() {
        }

        @Override // java.lang.Runnable
        public void run() {
            while (!Operations.this.shouldStop && !Thread.interrupted()) {
                while (true) {
                    try {
                        if (Connectivity.isConnected(Operations.this.mainContext) && Operations.this.currentUser != null) {
                            break;
                        }
                        Thread.sleep(1000L);
                        if (Connectivity.isConnected(Operations.this.mainContext)) {
                            Thread.sleep(3000L);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (Exception e) {
                        Utils.log(e);
                    }
                }
                Datagram datagram = (Datagram) Operations.this.datagramQueue.poll(500L, TimeUnit.MILLISECONDS);
                if (!Operations.this.shouldStop && datagram != null) {
                    ApiSendResponse apiSendResponseSendDataToApiSync = Operations.this.sendDataToApiSync(datagram);
                    if (datagram.getProcessedListener() != null) {
                        datagram.getProcessedListener().onProcessed(datagram, apiSendResponseSendDataToApiSync);
                    }
                    if (apiSendResponseSendDataToApiSync.getSendStatus() == ApiSendStatus.NETWORK_ERROR) {
                        Thread.sleep(5000L);
                    }
                }
            }
        }
    }
}
