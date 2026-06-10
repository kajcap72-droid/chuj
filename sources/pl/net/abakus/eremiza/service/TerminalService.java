package pl.net.abakus.eremiza.service;

import android.app.KeyguardManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Point;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import com.codebutchery.androidgpx.data.GPXDocument;
import com.codebutchery.androidgpx.data.GPXSegment;
import com.codebutchery.androidgpx.data.GPXTrack;
import com.codebutchery.androidgpx.data.GPXTrackPoint;
import com.codebutchery.androidgpx.print.GPXFilePrinter;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import org.json.JSONObject;
import pl.net.abakus.eremiza.LoginActivity;
import pl.net.abakus.eremiza.MainActivity;
import pl.net.abakus.eremiza.PassThroughActivity;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.ApiSendResponse;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Datagram;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.Gps;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.model.SyncMessage;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmCallStatus;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.service.ipc.ITerminalService;
import pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback;
import pl.net.abakus.eremiza.service.ipc.ServiceConfiguration;

/* JADX INFO: loaded from: classes2.dex */
public class TerminalService extends Service {
    private static boolean isRunning = false;
    private View alarmQuestion;
    private Ringtone alarmRingtone;
    private Timer autoPositionReportingTimer;
    private boolean automapaStatusPosition;
    private ServiceConfiguration config;
    private GPXDocument currentGpx;
    private Location currentLocation;
    private Handler handler;
    private KeyguardManager keyguardManager;
    private LocationManager locationManager;
    private int locationReportingState;
    private MediaSenderThread mediaSender;
    private NotificationManager notificationManager;
    private Integer positionReportingTimerState;
    private boolean recordingGpx;
    private Thread senderThread;
    private NotificationCompat.Builder serviceNotification;
    private volatile boolean shouldStop;
    private Button statusButton;
    private Vibrator vibrator;
    private WindowManager windowManager;
    private final String BCAST_CONFIGCHANGED = "android.intent.action.CONFIGURATION_CHANGED";
    private LinkedBlockingQueue<Datagram> datagramQueue = new LinkedBlockingQueue<>();
    private LinkedBlockingQueue<MediaEntry> mediaQueue = new LinkedBlockingQueue<>();
    private Date lastGpsSendTime = null;
    private Object broadcastSync = new Object();
    private List<TerminalLocationListener> locationListenerList = new ArrayList();
    private RemoteCallbackList<ITerminalServiceCallback> callbackList = new RemoteCallbackList<>();
    private final ITerminalService.Stub serviceBinder = new ITerminalService.Stub() { // from class: pl.net.abakus.eremiza.service.TerminalService.9
        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void registerCallback(ITerminalServiceCallback iTerminalServiceCallback) {
            if (iTerminalServiceCallback != null) {
                TerminalService.this.callbackList.register(iTerminalServiceCallback);
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void unregisterCallback(ITerminalServiceCallback iTerminalServiceCallback) {
            if (iTerminalServiceCallback != null) {
                TerminalService.this.callbackList.unregister(iTerminalServiceCallback);
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void configure(ServiceConfiguration serviceConfiguration, boolean z) {
            ServiceConfiguration serviceConfiguration2 = TerminalService.this.config;
            TerminalService.this.config = serviceConfiguration;
            if (z || serviceConfiguration2.getCarMode() != serviceConfiguration.getCarMode() || serviceConfiguration2.getLocalize() != serviceConfiguration.getLocalize()) {
                if (serviceConfiguration.getLocalize()) {
                    TerminalService.this.setInternalLocationReporting(serviceConfiguration.getCarMode() ? 1 : TerminalService.this.locationReportingState, false, false);
                } else {
                    TerminalService.this.positionReportingTimerState = null;
                    if (TerminalService.this.autoPositionReportingTimer != null) {
                        TerminalService.this.autoPositionReportingTimer.cancel();
                    }
                    TerminalService.this.setInternalLocationReporting(0, false, true);
                }
            }
            TerminalService.this.configureLocalization();
            if (serviceConfiguration.getUserBsisId() == null || serviceConfiguration.getUserBsisId().equals(serviceConfiguration2.getUserBsisId())) {
                return;
            }
            try {
                TerminalService.this.mediaQueue.clear();
                TerminalService.this.mediaQueue.addAll(new DatabaseAdapter(TerminalService.this).getMediaEntries(serviceConfiguration.getUserBsisId().longValue(), true));
            } catch (Exception e) {
                Utils.log(e, "Błąd pobierania multimediów: ");
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public int getLocationReportingState() {
            return TerminalService.this.locationReportingState;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setLocationReporting(int i, int i2, int i3) {
            TerminalService.this.setInternalLocationReportingWithTimer(i, i2, i3);
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setPrevLocationReporting() {
            if (TerminalService.this.autoPositionReportingTimer != null) {
                TerminalService.this.autoPositionReportingTimer.cancel();
            }
            if (TerminalService.this.positionReportingTimerState != null) {
                TerminalService.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        TerminalService.this.setInternalLocationReporting(TerminalService.this.positionReportingTimerState.intValue(), true, false);
                        TerminalService.this.positionReportingTimerState = null;
                    }
                });
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void showOngoingAlarm(Alarm alarm, boolean z) {
            if (Utils.canDrawOverlays(TerminalService.this)) {
                TerminalService.this.showInternalOngoingAlarm(alarm, z);
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setConnectionState(boolean z) {
            if (TerminalService.this.serviceNotification == null || TerminalService.this.notificationManager == null) {
                return;
            }
            if (z) {
                TerminalService.this.serviceNotification.setSmallIcon(R.drawable.palmtop_ok);
            } else {
                TerminalService.this.serviceNotification.setSmallIcon(R.drawable.palmtop);
            }
            TerminalService.this.notificationManager.notify(1, TerminalService.this.serviceNotification.build());
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void sendMedia(MediaEntry mediaEntry) {
            if (mediaEntry != null) {
                TerminalService.this.mediaQueue.add(mediaEntry);
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void clearMediaQueue() {
            if (!TerminalService.this.mediaQueue.isEmpty()) {
                MediaEntry mediaEntry = (MediaEntry) TerminalService.this.mediaQueue.poll();
                while (mediaEntry != null) {
                    try {
                        mediaEntry.setCancelled(true);
                        new DatabaseAdapter(TerminalService.this).saveMediaEntry(mediaEntry);
                        try {
                            new File(mediaEntry.getFilePath()).delete();
                        } catch (Exception e) {
                            Utils.log(e, "Błąd usuwania pliku multimedialnego: ");
                        }
                        mediaEntry = (MediaEntry) TerminalService.this.mediaQueue.poll();
                    } catch (Exception e2) {
                        Utils.log(e2, "Błąd czyszczenia kolejki multimediów: ");
                    }
                }
            }
            if (TerminalService.this.mediaSender != null) {
                TerminalService.this.mediaSender.cancelPendingMedia();
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public List<GeoPos> getGpxRecording() {
            return Utils.convertGpxDocument(TerminalService.this.currentGpx);
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public int getGpxRecordingState() {
            if (TerminalService.this.recordingGpx) {
                return 1;
            }
            return TerminalService.this.currentGpx != null ? 2 : 0;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void startGpxRecording(boolean z) {
            if (TerminalService.this.recordingGpx || TerminalService.this.currentLocation == null) {
                return;
            }
            if (TerminalService.this.currentGpx == null || !z) {
                TerminalService.this.currentGpx = new GPXDocument(null, new ArrayList(), null);
                TerminalService.this.currentGpx.getTracks().add(new GPXTrack());
                TerminalService.this.currentGpx.setFilePath(Utils.getNewGpxPath());
            }
            TerminalService.this.currentGpx.getTracks().get(0).addSegment(new GPXSegment());
            if (TerminalService.this.currentLocation.hasAccuracy() && TerminalService.this.currentLocation.getAccuracy() < 250.0f && Calendar.getInstance().getTimeInMillis() - TerminalService.this.currentLocation.getTime() < 30000) {
                GPXSegment gPXSegment = TerminalService.this.currentGpx.getTracks().get(0).getSegments().get(TerminalService.this.currentGpx.getTracks().get(0).getSegments().size() - 1);
                GPXTrackPoint gPXTrackPoint = new GPXTrackPoint((float) TerminalService.this.currentLocation.getLatitude(), (float) TerminalService.this.currentLocation.getLongitude());
                gPXTrackPoint.setTimeStamp(new Date(TerminalService.this.currentLocation.getTime()));
                if (TerminalService.this.currentLocation.hasAltitude()) {
                    gPXTrackPoint.setElevation((float) TerminalService.this.currentLocation.getAltitude());
                }
                int size = gPXSegment.getTrackPoints().size();
                if (size > 0) {
                    GPXTrackPoint gPXTrackPoint2 = gPXSegment.getTrackPoints().get(size - 1);
                    Location location = new Location("gps");
                    location.setLatitude(gPXTrackPoint2.getLatitude().floatValue());
                    location.setLongitude(gPXTrackPoint2.getLongitude().floatValue());
                    TerminalService.this.currentGpx.setDistance(TerminalService.this.currentGpx.getDistance() + TerminalService.this.currentLocation.distanceTo(location));
                }
                gPXSegment.addPoint(gPXTrackPoint);
                synchronized (TerminalService.this.getBroadcastSync()) {
                    int iBeginBroadcast = TerminalService.this.callbackList.beginBroadcast();
                    for (int i = 0; i < iBeginBroadcast; i++) {
                        try {
                            ((ITerminalServiceCallback) TerminalService.this.callbackList.getBroadcastItem(i)).handleNewGpxTrackPoint(new GeoPos(TerminalService.this.currentLocation.getLatitude(), TerminalService.this.currentLocation.getLongitude()), TerminalService.this.currentGpx.getDistance());
                        } catch (Exception e) {
                            Utils.log(e, "Błąd wysyłania lokalizacji GPX: ");
                            TerminalService.this.showExceptionToUser(e, "Błąd wysyłania lokalizacji GPX: ");
                        }
                    }
                    TerminalService.this.callbackList.finishBroadcast();
                }
            }
            TerminalService.this.recordingGpx = true;
            TerminalService.this.configureLocalization();
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void stopGpxRecording(boolean z) {
            if (TerminalService.this.recordingGpx) {
                TerminalService.this.recordingGpx = false;
                TerminalService.this.configureLocalization();
                if (TerminalService.this.currentGpx != null) {
                    new GPXFilePrinter(TerminalService.this.currentGpx, TerminalService.this.currentGpx.getFilePath(), new GPXFilePrinter.GPXFilePrinterListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.9.2
                        @Override // com.codebutchery.androidgpx.print.GPXFilePrinter.GPXFilePrinterListener
                        public void onGPXPrintStarted() {
                        }

                        @Override // com.codebutchery.androidgpx.print.GPXFilePrinter.GPXFilePrinterListener
                        public void onGPXPrintError(String str) {
                            Utils.log("Błąd zapisu trasy GPX: " + str);
                            TerminalService.this.showExceptionToUser(null, "Błąd zapisu trasy GPX: " + str);
                        }

                        @Override // com.codebutchery.androidgpx.print.GPXFilePrinter.GPXFilePrinterListener
                        public void onGPXPrintCompleted() {
                            Toast.makeText(TerminalService.this, "Pomyślnie zapisano trasę GPX", 0).show();
                        }
                    }).print();
                }
            }
            if (z) {
                TerminalService.this.currentGpx = null;
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void showStatusButton(boolean z) {
            TerminalService.this.automapaStatusPosition = z;
            if (Utils.canDrawOverlays(TerminalService.this)) {
                TerminalService terminalService = TerminalService.this;
                terminalService.internalShowStatusButton(terminalService.automapaStatusPosition);
            }
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void dismissStatusButton() {
            if (TerminalService.this.statusButton != null) {
                TerminalService.this.windowManager.removeView(TerminalService.this.statusButton);
                TerminalService.this.statusButton = null;
            }
        }
    };
    private BroadcastReceiver orientationBroadcastReceiver = new BroadcastReceiver() { // from class: pl.net.abakus.eremiza.service.TerminalService.10
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.intent.action.CONFIGURATION_CHANGED".equals(intent.getAction()) && Utils.canDrawOverlays(TerminalService.this)) {
                if (TerminalService.this.statusButton != null) {
                    TerminalService terminalService = TerminalService.this;
                    terminalService.internalShowStatusButton(terminalService.automapaStatusPosition);
                }
                if (TerminalService.this.alarmQuestion != null) {
                    WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(Utils.isLandscape(TerminalService.this.getApplicationContext(), TerminalService.this.windowManager) ? -2 : -1, -2, Build.VERSION.SDK_INT >= 26 ? 2038 : 2010, 524296, -3);
                    layoutParams.gravity = 17;
                    TerminalService.this.windowManager.updateViewLayout(TerminalService.this.alarmQuestion, layoutParams);
                }
            }
        }
    };

    public static boolean isRunning() {
        return isRunning;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.serviceBinder;
    }

    @Override // android.app.Service
    public void onCreate() {
        isRunning = false;
        this.vibrator = (Vibrator) getSystemService("vibrator");
        this.windowManager = (WindowManager) getSystemService("window");
        this.locationManager = (LocationManager) getSystemService("location");
        this.notificationManager = (NotificationManager) getSystemService(Constants.NOTIFICATION_INTENT);
        this.keyguardManager = (KeyguardManager) getSystemService("keyguard");
        this.handler = new Handler();
        Utils.checkNotificationChannels(this.notificationManager);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.CONFIGURATION_CHANGED");
        registerReceiver(this.orientationBroadcastReceiver, intentFilter);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        View view;
        if (!isRunning) {
            isRunning = true;
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
            this.config = new ServiceConfiguration();
            String string = defaultSharedPreferences.getString(getString(R.string.API_PATH_SETTING), getString(R.string.DEFAULT_API_PATH));
            if (!string.endsWith("/")) {
                string = string + "/";
            }
            String string2 = defaultSharedPreferences.getString(getString(R.string.FILE_DB_ADDRESS_SETTING), "");
            if (!Utils.isStringNullOrEmpty(string2) && !string2.endsWith("/")) {
                string2 = string2 + "/";
            }
            this.config.setApiPath(string);
            this.config.setFileDbAddress(string2);
            this.config.setShowErrors(defaultSharedPreferences.getBoolean(getString(R.string.SHOW_ERRORS_SETTING), false));
            this.config.setLocalize(defaultSharedPreferences.getBoolean(getString(R.string.LOCALIZE_SETTING), true));
            this.config.setLocalizeInterval(defaultSharedPreferences.getInt(getString(R.string.LOCALIZE_INTERVAL_SETTING), 1));
            this.config.setShowAlarmDialog(defaultSharedPreferences.getBoolean(getString(R.string.SHOW_ALARM_DIALOG_SETTING), true));
            this.config.setCarAutoNavigate(defaultSharedPreferences.getBoolean(getString(R.string.CAR_AUTO_NAVIGATE_SETTING), true));
            this.locationReportingState = defaultSharedPreferences.getInt(getString(R.string.LOCALIZE_STATE_SETTING), 0);
            User currentUser = new DatabaseAdapter(this).getCurrentUser();
            if (currentUser != null) {
                this.config.setApiPasswordHash(currentUser.getPasswordHash());
                this.config.setApiUserLogin(currentUser.getLogin());
                this.config.setUserCcOrgId(currentUser.getCcOrgId());
                this.config.setUserBsisId(Long.valueOf(currentUser.getBsisId()));
                this.config.setUserBsisOuId(Long.valueOf(currentUser.getBsisOuId()));
                this.config.setCarMode(currentUser.getBsisKind() == BsisKind.VEHICLE);
                this.config.setShowDescription(currentUser.hasPermission(Permission.SHOW_DESCRIPTION));
                this.mediaQueue.addAll(new DatabaseAdapter(this).getMediaEntries(currentUser.getBsisId(), true));
            }
            start();
            Intent intent2 = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
            intent2.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            this.serviceNotification = new NotificationCompat.Builder(getApplicationContext(), "service").setContentTitle(getText(R.string.app_name)).setContentText("Uruchom program").setSmallIcon(R.drawable.palmtop_ok).setPriority(-1).setCategory("service").setShowWhen(false).setOngoing(true).setAutoCancel(false).setContentIntent(PendingIntent.getActivity(getApplicationContext(), 0, intent2, AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
            boolean z = ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0;
            ServiceCompat.startForeground(this, 1, this.serviceNotification.build(), z ? 520 : 512);
            if (z) {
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
        }
        if (intent != null && intent.getExtras() != null && intent.getExtras().containsKey(Constants.SYNC_INTENT)) {
            synchronized (getBroadcastSync()) {
                SyncMessage syncMessage = (SyncMessage) intent.getExtras().getParcelable(Constants.SYNC_INTENT);
                int iBeginBroadcast = this.callbackList.beginBroadcast();
                for (int i3 = 0; i3 < iBeginBroadcast; i3++) {
                    try {
                        ((ITerminalServiceCallback) this.callbackList.getBroadcastItem(i3)).handleNewSyncMessage(syncMessage);
                    } catch (Exception e) {
                        Utils.log(e, "Błąd pobierania wiadomości synchronizacyjnej: ");
                        showExceptionToUser(e, "Błąd pobierania wiadomości synchronizacyjnej: ");
                    }
                }
                this.callbackList.finishBroadcast();
            }
            intent.removeExtra(Constants.SYNC_INTENT);
        } else if (intent != null && intent.getExtras() != null && intent.getExtras().containsKey("alarm")) {
            Alarm alarm = (Alarm) intent.getExtras().getParcelable("alarm");
            if (this.config.getCarMode()) {
                startAlarmIntent(alarm, 3, 4);
            } else {
                showInternalOngoingAlarm(alarm, true);
            }
            intent.removeExtra("alarm");
        } else if (intent != null && intent.getExtras() != null && intent.getExtras().containsKey(Constants.ALARM_CALL_INTENT)) {
            AlarmCallStatus alarmCallStatusFromNumber = AlarmCallStatus.fromNumber(intent.getExtras().getInt(Constants.ALARM_CALL_INTENT));
            if (alarmCallStatusFromNumber == AlarmCallStatus.ANSWERED) {
                setInternalLocationReportingWithTimer(3, 900, 2700);
            } else if (alarmCallStatusFromNumber == AlarmCallStatus.RINGING && (view = this.alarmQuestion) != null) {
                this.windowManager.removeView(view);
                this.alarmQuestion = null;
            }
            intent.removeExtra(Constants.ALARM_CALL_INTENT);
        } else {
            if (Connectivity.isConnected(this)) {
                this.serviceNotification.setSmallIcon(R.drawable.palmtop_ok);
            } else {
                this.serviceNotification.setSmallIcon(R.drawable.palmtop);
            }
            this.notificationManager.notify(1, this.serviceNotification.build());
            this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.1
                @Override // java.lang.Runnable
                public void run() {
                    if (Connectivity.isConnected(TerminalService.this)) {
                        TerminalService.this.serviceNotification.setSmallIcon(R.drawable.palmtop_ok);
                    } else {
                        TerminalService.this.serviceNotification.setSmallIcon(R.drawable.palmtop);
                    }
                    TerminalService.this.notificationManager.notify(1, TerminalService.this.serviceNotification.build());
                }
            }, 100L);
        }
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        isRunning = false;
        Timer timer = this.autoPositionReportingTimer;
        if (timer != null) {
            timer.cancel();
        }
        View view = this.alarmQuestion;
        if (view != null) {
            this.windowManager.removeView(view);
            this.alarmQuestion = null;
        }
        Ringtone ringtone = this.alarmRingtone;
        if (ringtone != null && ringtone.isPlaying()) {
            this.alarmRingtone.stop();
            this.alarmRingtone = null;
        }
        this.vibrator.cancel();
        Button button = this.statusButton;
        if (button != null) {
            this.windowManager.removeView(button);
            this.statusButton = null;
        }
        close();
        stopForeground(true);
    }

    public NotificationManager getNotificationManager() {
        return this.notificationManager;
    }

    public Object getBroadcastSync() {
        return this.broadcastSync;
    }

    public ServiceConfiguration getConfig() {
        return this.config;
    }

    public void showExceptionToUser(Exception exc) {
        showExceptionToUser(exc, null, false);
    }

    public void showExceptionToUser(Exception exc, String str) {
        showExceptionToUser(exc, str, false);
    }

    public void showExceptionToUser(final Exception exc, final String str, boolean z) {
        if (isRunning) {
            if (z || this.config.getShowErrors()) {
                if (str == null) {
                    str = "";
                }
                this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.2
                    @Override // java.lang.Runnable
                    public void run() {
                        Context applicationContext = TerminalService.this.getApplicationContext();
                        StringBuilder sbAppend = new StringBuilder().append(str);
                        Exception exc2 = exc;
                        Toast.makeText(applicationContext, sbAppend.append(exc2 != null ? exc2.toString() : "").toString(), 1).show();
                    }
                });
            }
        }
    }

    public void showInternalOngoingAlarm(final Alarm alarm, final boolean z) {
        Uri uri;
        String str;
        if (z) {
            try {
                String string = null;
                if (Build.VERSION.SDK_INT >= 26) {
                    NotificationManager notificationManager = this.notificationManager;
                    if (alarm.getKind() == AlarmKind.COMBAT_TEST) {
                        str = Constants.COMBAT_TEST_NOTIFICATION_CHANNEL;
                    } else {
                        str = Constants.ALARM_NOTIFICATION_CHANNEL;
                    }
                    NotificationChannel notificationChannel = notificationManager.getNotificationChannel(str);
                    if (notificationChannel != null && notificationChannel.getSound() != null) {
                        string = notificationChannel.getSound().toString();
                    }
                } else {
                    string = PreferenceManager.getDefaultSharedPreferences(this).getString(getString(alarm.getKind() == AlarmKind.COMBAT_TEST ? R.string.COMBAT_TEST_NOTIFICATION_SETTING : R.string.ALARM_NOTIFICATION_SETTING), null);
                }
                if (Utils.isStringNullOrEmpty(string) || Settings.System.DEFAULT_ALARM_ALERT_URI.toString().equals(string) || Settings.System.DEFAULT_NOTIFICATION_URI.toString().equals(string)) {
                    uri = Uri.parse("android.resource://pl.net.abakus.eremiza/raw/alarm");
                } else {
                    uri = Uri.parse(string);
                }
                this.alarmRingtone = RingtoneManager.getRingtone(getApplicationContext(), uri);
                this.alarmRingtone.setAudioAttributes(new AudioAttributes.Builder().setContentType(4).setUsage(4).build());
                this.alarmRingtone.play();
                this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (TerminalService.this.alarmRingtone == null || !TerminalService.this.alarmRingtone.isPlaying()) {
                            return;
                        }
                        TerminalService.this.alarmRingtone.stop();
                    }
                }, 30000L);
            } catch (Exception e) {
                Utils.log(e, "Błąd odtwarzania powiadomienia o alarmie: ");
            }
        }
        this.vibrator.vibrate(new long[]{0, 500, 500, 750, 500, 1000, 500, 500, 500, 750, 500, 1000, 500, 500, 500, 750, 500, 1000}, -1, new AudioAttributes.Builder().setContentType(4).setUsage(4).build());
        this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.4
            @Override // java.lang.Runnable
            public void run() {
                if (TerminalService.this.alarmQuestion != null) {
                    TerminalService.this.windowManager.removeView(TerminalService.this.alarmQuestion);
                }
                TerminalService terminalService = TerminalService.this;
                terminalService.alarmQuestion = LayoutInflater.from(terminalService.getApplicationContext()).inflate(R.layout.dialog_new_alarm, new LinearLayout(TerminalService.this.getApplicationContext()));
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
                ScrollView scrollView = (ScrollView) TerminalService.this.alarmQuestion.findViewById(R.id.mainLayout);
                TextView textView = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewNewAlarm);
                TextView textView2 = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewAlarmKind);
                Button button = (Button) TerminalService.this.alarmQuestion.findViewById(R.id.buttonAlarmAddress);
                button.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                TextView textView3 = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewAlarmDescription);
                textView3.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                TextView textView4 = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewAlarmBsisName);
                textView4.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                TextView textView5 = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewAlarmDispatchedBsis);
                textView5.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                TextView textView6 = (TextView) TerminalService.this.alarmQuestion.findViewById(R.id.textViewAlarmAquired);
                textView6.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                textView6.setText(simpleDateFormat.format(alarm.getAquired()));
                if (alarm.getBsisName() != null && alarm.getBsisName().length() > 5) {
                    textView4.setTextSize(0, TerminalService.this.getResources().getDimension(R.dimen.list_item_text_size));
                    textView4.setTypeface(textView4.getTypeface(), 0);
                } else {
                    textView4.setTextSize(0, TerminalService.this.getResources().getDimension(R.dimen.text_size));
                    textView4.setTypeface(textView4.getTypeface(), 1);
                }
                textView4.setText(alarm.getBsisName());
                String subKindShortcut = alarm.getSubKindShortcut();
                if (!Utils.isStringNullOrEmpty(subKindShortcut)) {
                    textView2.setVisibility(0);
                    textView2.setText(subKindShortcut);
                } else {
                    textView2.setVisibility(8);
                }
                if (TerminalService.this.config.getShowDescription() && !Utils.isStringNullOrEmpty(alarm.getDescription())) {
                    textView3.setVisibility(0);
                    textView3.setText(Html.fromHtml(alarm.getDescription(), 0));
                } else {
                    textView3.setVisibility(8);
                }
                if (!Utils.isStringNullOrEmpty(alarm.getDispatchedBsisName())) {
                    textView5.setVisibility(0);
                    textView5.setText(((Object) TerminalService.this.getText(R.string.dispatched_bsis)) + ": " + alarm.getDispatchedBsisName());
                } else {
                    textView5.setVisibility(8);
                }
                String addressNewLine = alarm.getAddressNewLine();
                if (!Utils.isStringNullOrEmpty(addressNewLine)) {
                    button.setText(addressNewLine + (!Utils.isStringNullOrEmpty(alarm.getTimeCostString()) ? "\n" + alarm.getTimeCostString() : ""));
                } else {
                    button.setText(R.string.no_address);
                }
                if (alarm.getLatLong() != null) {
                    button.setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            TerminalService.this.startAlarmIntent(alarm, 1, null);
                        }
                    });
                    button.setOnLongClickListener(new View.OnLongClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.2
                        @Override // android.view.View.OnLongClickListener
                        public boolean onLongClick(View view) {
                            TerminalService.this.startAlarmIntent(alarm, 3, 4);
                            return true;
                        }
                    });
                    if (alarm.getLocAccuracy() == LocationAccuracy.LOCALITY || alarm.getLocAccuracy() == LocationAccuracy.STREET || alarm.getLocAccuracy() == LocationAccuracy.NEAREST_ADDRESS_POINT) {
                        button.setCompoundDrawablesWithIntrinsicBounds(R.drawable.alarm_location_warning, 0, 0, 0);
                    }
                }
                ((Button) TerminalService.this.alarmQuestion.findViewById(R.id.buttonCloseAlarm)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (TerminalService.this.alarmQuestion != null) {
                            TerminalService.this.windowManager.removeView(TerminalService.this.alarmQuestion);
                            TerminalService.this.alarmQuestion = null;
                        }
                        if (TerminalService.this.alarmRingtone != null && TerminalService.this.alarmRingtone.isPlaying()) {
                            TerminalService.this.alarmRingtone.stop();
                            TerminalService.this.alarmRingtone = null;
                        }
                        TerminalService.this.vibrator.cancel();
                    }
                });
                Button button2 = (Button) TerminalService.this.alarmQuestion.findViewById(R.id.buttonShowAlarm);
                Button button3 = (Button) TerminalService.this.alarmQuestion.findViewById(R.id.buttonConfirmAlarm);
                Button button4 = (Button) TerminalService.this.alarmQuestion.findViewById(R.id.buttonDeclineAlarm);
                LinearLayout linearLayout = (LinearLayout) TerminalService.this.alarmQuestion.findViewById(R.id.layoutAlarmConfirmation);
                if (z) {
                    linearLayout.setVisibility(0);
                    button2.setVisibility(0);
                    button2.setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.4
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            TerminalService.this.startAlarmIntent(alarm, 3, null);
                        }
                    });
                    Utils.changeButtonColor(button3, Integer.valueOf(Color.rgb(0, 150, 0)));
                    button3.setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.5
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            TerminalService.this.startAlarmIntent(alarm, 3, 2);
                        }
                    });
                    Utils.changeButtonColor(button4, Integer.valueOf(SupportMenu.CATEGORY_MASK));
                    button4.setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.4.6
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            TerminalService.this.startAlarmIntent(alarm, 3, 3);
                        }
                    });
                } else {
                    button2.setVisibility(8);
                    linearLayout.setVisibility(8);
                }
                if (alarm.getKind() != AlarmKind.COMBAT_TEST) {
                    scrollView.setBackgroundColor(Color.argb(170, 255, 0, 0));
                    button.setVisibility(0);
                    textView.setTextColor(SupportMenu.CATEGORY_MASK);
                    textView.setText(R.string.new_alarm);
                    button3.setText(R.string.alarm_notification_confirm);
                    button4.setText(R.string.alarm_notification_decline);
                } else {
                    scrollView.setBackgroundColor(Color.argb(170, 0, 0, 255));
                    button.setVisibility(8);
                    textView.setTextColor(-16776961);
                    textView.setText(R.string.new_combat_test_alarm);
                    button3.setText(R.string.combat_test_notification_confirm);
                    button4.setText(R.string.combat_test_notification_decline);
                }
                WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(Utils.isLandscape(TerminalService.this.getApplicationContext(), TerminalService.this.windowManager) ? -2 : -1, -2, Build.VERSION.SDK_INT >= 26 ? 2038 : 2010, 524296, -3);
                layoutParams.gravity = 17;
                TerminalService.this.windowManager.addView(TerminalService.this.alarmQuestion, layoutParams);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAlarmIntent(Alarm alarm, Integer num, Integer num2) {
        View view = this.alarmQuestion;
        if (view != null) {
            this.windowManager.removeView(view);
            this.alarmQuestion = null;
        }
        Ringtone ringtone = this.alarmRingtone;
        if (ringtone != null && ringtone.isPlaying()) {
            this.alarmRingtone.stop();
            this.alarmRingtone = null;
        }
        this.vibrator.cancel();
        Intent intent = new Intent(getApplicationContext(), (Class<?>) (this.keyguardManager.inKeyguardRestrictedInputMode() && !this.keyguardManager.isKeyguardSecure() ? PassThroughActivity.class : MainActivity.class));
        intent.setFlags(335544320);
        if (num != null) {
            intent.putExtra(Constants.USER_OPTION_ARGS, num.intValue());
        }
        if (num2 != null) {
            intent.putExtra(Constants.USER_SUB_OPTION_ARGS, num2.intValue());
        }
        intent.putExtra("alarm", alarm);
        getApplicationContext().startActivity(intent);
    }

    private void start() {
        this.shouldStop = false;
        Thread thread = new Thread(new SenderMethod());
        this.senderThread = thread;
        thread.start();
        MediaSenderThread mediaSenderThread = new MediaSenderThread(this, this.mediaQueue, this.callbackList);
        this.mediaSender = mediaSenderThread;
        mediaSenderThread.start();
        configureLocalization();
    }

    private void close() {
        this.shouldStop = true;
        this.notificationManager.cancelAll();
        unregisterReceiver(this.orientationBroadcastReceiver);
        if (ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0) {
            Iterator<TerminalLocationListener> it = this.locationListenerList.iterator();
            while (it.hasNext()) {
                this.locationManager.removeUpdates(it.next());
            }
        }
        this.locationListenerList.clear();
        MediaSenderThread mediaSenderThread = this.mediaSender;
        if (mediaSenderThread != null) {
            mediaSenderThread.close();
            this.mediaSender = null;
        }
        Thread thread = this.senderThread;
        if (thread != null) {
            try {
                thread.join(100L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Utils.log(e, "Przerwano oczekiwanie na zakończenie wątku wysyłania: ");
            } catch (Exception e) {
                Utils.log(e, "Błąd oczekiwania na zakończenie wątku wysyłania: ");
            }
            this.senderThread.interrupt();
            this.senderThread = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNewLocation(Location location) {
        if (location != null) {
            if (this.currentLocation == null || location.getAccuracy() < this.currentLocation.getAccuracy() || location.getTime() - this.currentLocation.getTime() > 30000 || "gps".equals(location.getProvider())) {
                this.currentLocation = location;
                try {
                    synchronized (getBroadcastSync()) {
                        int iBeginBroadcast = this.callbackList.beginBroadcast();
                        for (int i = 0; i < iBeginBroadcast; i++) {
                            try {
                                ((ITerminalServiceCallback) this.callbackList.getBroadcastItem(i)).handleNewGpsData(this.currentLocation, this.locationReportingState);
                            } catch (Exception e) {
                                Utils.log(e);
                                showExceptionToUser(e);
                            }
                        }
                        this.callbackList.finishBroadcast();
                    }
                    boolean z = this.lastGpsSendTime == null || Calendar.getInstance().getTimeInMillis() - this.lastGpsSendTime.getTime() >= ((long) (this.config.getLocalizeInterval() * 60000));
                    if (this.config.getLocalize()) {
                        if ((z || this.locationReportingState == 3) && this.currentLocation.hasAccuracy() && this.currentLocation.getAccuracy() < 250.0f) {
                            if (this.locationReportingState != 0 || this.config.getCarMode()) {
                                this.lastGpsSendTime = sendGPS(Utils.locationToGps(this.currentLocation));
                            }
                        }
                    }
                } catch (Exception e2) {
                    Utils.log(e2, "Błąd wysyłania lokalizacji: ");
                    showExceptionToUser(e2, "Błąd wysyłania lokalizacji: ");
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setInternalLocationReportingWithTimer(final int i, final int i2, final int i3) {
        Timer timer = this.autoPositionReportingTimer;
        if (timer != null) {
            timer.cancel();
        }
        if (i == 3 && i2 > 0) {
            if (this.positionReportingTimerState == null) {
                int i4 = this.locationReportingState;
                this.positionReportingTimerState = Integer.valueOf(i4 != 3 ? i4 : 0);
            }
            Timer timer2 = new Timer();
            this.autoPositionReportingTimer = timer2;
            timer2.schedule(new AnonymousClass5(i3), i2 * 1000);
        } else if (i == 1 && i3 > 0) {
            if (this.positionReportingTimerState == null) {
                int i5 = this.locationReportingState;
                this.positionReportingTimerState = Integer.valueOf(i5 != 3 ? i5 : 0);
            }
            Timer timer3 = new Timer();
            this.autoPositionReportingTimer = timer3;
            timer3.schedule(new TimerTask() { // from class: pl.net.abakus.eremiza.service.TerminalService.6
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    TerminalService.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (TerminalService.this.positionReportingTimerState != null) {
                                TerminalService.this.setInternalLocationReporting(TerminalService.this.positionReportingTimerState.intValue(), true, false);
                                TerminalService.this.positionReportingTimerState = null;
                            }
                        }
                    });
                }
            }, i3 * 1000);
        } else {
            this.positionReportingTimerState = null;
        }
        this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.7
            @Override // java.lang.Runnable
            public void run() {
                TerminalService terminalService = TerminalService.this;
                int i6 = i;
                terminalService.setInternalLocationReporting(i6, true, i2 == 0 && i3 == 0 && i6 != 3);
            }
        });
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.service.TerminalService$5, reason: invalid class name */
    class AnonymousClass5 extends TimerTask {
        final /* synthetic */ int val$durationSecNormal;

        AnonymousClass5(int i) {
            this.val$durationSecNormal = i;
        }

        /* JADX INFO: renamed from: pl.net.abakus.eremiza.service.TerminalService$5$1, reason: invalid class name */
        class AnonymousClass1 implements Runnable {
            AnonymousClass1() {
            }

            @Override // java.lang.Runnable
            public void run() {
                if (AnonymousClass5.this.val$durationSecNormal <= 0 || TerminalService.this.positionReportingTimerState == null || TerminalService.this.positionReportingTimerState.intValue() == 1) {
                    if (TerminalService.this.positionReportingTimerState != null) {
                        TerminalService.this.setInternalLocationReporting(TerminalService.this.positionReportingTimerState.intValue(), true, false);
                        TerminalService.this.positionReportingTimerState = null;
                        return;
                    }
                    return;
                }
                if (TerminalService.this.autoPositionReportingTimer != null) {
                    TerminalService.this.autoPositionReportingTimer.cancel();
                }
                TerminalService.this.autoPositionReportingTimer = new Timer();
                TerminalService.this.autoPositionReportingTimer.schedule(new TimerTask() { // from class: pl.net.abakus.eremiza.service.TerminalService.5.1.1
                    @Override // java.util.TimerTask, java.lang.Runnable
                    public void run() {
                        TerminalService.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.5.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (TerminalService.this.positionReportingTimerState != null) {
                                    TerminalService.this.setInternalLocationReporting(TerminalService.this.positionReportingTimerState.intValue(), true, false);
                                    TerminalService.this.positionReportingTimerState = null;
                                }
                            }
                        });
                    }
                }, AnonymousClass5.this.val$durationSecNormal * 1000);
                TerminalService.this.setInternalLocationReporting(1, true, false);
            }
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            TerminalService.this.handler.post(new AnonymousClass1());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setInternalLocationReporting(int i, boolean z, boolean z2) {
        if (this.locationReportingState == i && z) {
            return;
        }
        this.lastGpsSendTime = null;
        this.locationReportingState = i;
        if (z) {
            configureLocalization();
        }
        if (z2) {
            PreferenceManager.getDefaultSharedPreferences(this).edit().putInt(getString(R.string.LOCALIZE_STATE_SETTING), i).commit();
        }
        if (this.currentLocation != null) {
            synchronized (getBroadcastSync()) {
                int iBeginBroadcast = this.callbackList.beginBroadcast();
                for (int i2 = 0; i2 < iBeginBroadcast; i2++) {
                    try {
                        ((ITerminalServiceCallback) this.callbackList.getBroadcastItem(i2)).handleNewGpsData(this.currentLocation, i);
                    } catch (Exception e) {
                        Utils.log(e, "Błąd wysyłania lokalizacji: ");
                        showExceptionToUser(e, "Błąd wysyłania lokalizacji: ");
                    }
                }
                this.callbackList.finishBroadcast();
            }
        }
    }

    public void internalShowStatusButton(final boolean z) {
        this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.service.TerminalService.8
            @Override // java.lang.Runnable
            public void run() {
                if (TerminalService.this.statusButton != null) {
                    TerminalService.this.windowManager.removeView(TerminalService.this.statusButton);
                }
                float f = TerminalService.this.getResources().getDisplayMetrics().density;
                boolean zIsLandscape = Utils.isLandscape(TerminalService.this.getApplicationContext(), TerminalService.this.windowManager);
                TerminalService.this.statusButton = new Button(TerminalService.this.getApplicationContext());
                TerminalService.this.statusButton.setTextSize((TerminalService.this.getResources().getDimension(R.dimen.status_button_text_size) / f) * (z ? 1.0f : 1.25f));
                TerminalService.this.statusButton.setPadding(0, 0, 0, 0);
                TerminalService.this.statusButton.setTransformationMethod(null);
                TerminalService.this.statusButton.setTypeface(null, 1);
                TerminalService.this.statusButton.setText(" e-Remiza ");
                TerminalService.this.statusButton.setBackgroundResource(R.drawable.rounded_shape);
                TerminalService.this.statusButton.setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.service.TerminalService.8.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (TerminalService.this.statusButton != null) {
                            TerminalService.this.windowManager.removeView(TerminalService.this.statusButton);
                            TerminalService.this.statusButton = null;
                        }
                        Intent intent = new Intent(TerminalService.this.getApplicationContext(), (Class<?>) LoginActivity.class);
                        intent.setFlags(335544320);
                        TerminalService.this.startActivity(intent);
                    }
                });
                WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-2, -2, Build.VERSION.SDK_INT >= 26 ? 2038 : 2010, 8, -3);
                TerminalService.this.windowManager.getDefaultDisplay().getSize(new Point());
                if (z) {
                    layoutParams.height = (int) TerminalService.this.getResources().getDimension(R.dimen.back_button_size);
                    layoutParams.gravity = 85;
                    if (zIsLandscape) {
                        layoutParams.x = (int) (r2.x * 0.295f);
                        layoutParams.y = (int) TerminalService.this.getResources().getDimension(R.dimen.back_button_location_landscape);
                    } else {
                        layoutParams.x = (int) (f * 2.0f);
                        layoutParams.y = (int) TerminalService.this.getResources().getDimension(R.dimen.back_button_location);
                    }
                } else {
                    layoutParams.height = (int) (TerminalService.this.getResources().getDimension(R.dimen.back_button_size) * 1.25f);
                    layoutParams.gravity = 53;
                    layoutParams.x = (int) (95.0f * f);
                    if (zIsLandscape) {
                        layoutParams.y = (int) (f * 12.0f);
                    } else {
                        layoutParams.y = (int) (f * 102.0f);
                    }
                }
                TerminalService.this.windowManager.addView(TerminalService.this.statusButton, layoutParams);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void configureLocalization() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0) {
            Iterator<TerminalLocationListener> it = this.locationListenerList.iterator();
            while (it.hasNext()) {
                this.locationManager.removeUpdates(it.next());
            }
            this.locationListenerList.clear();
            for (String str : this.locationManager.getAllProviders()) {
                if (!"passive".equals(str)) {
                    TerminalLocationListener terminalLocationListener = new TerminalLocationListener();
                    this.locationListenerList.add(terminalLocationListener);
                    if (this.recordingGpx && "gps".equals(str)) {
                        this.locationManager.requestLocationUpdates(str, 10000L, 0.0f, terminalLocationListener, this.handler.getLooper());
                    } else {
                        ServiceConfiguration serviceConfiguration = this.config;
                        if (serviceConfiguration != null && serviceConfiguration.getLocalize() && this.locationReportingState == 3) {
                            this.locationManager.requestLocationUpdates(str, 15000L, 0.0f, terminalLocationListener, this.handler.getLooper());
                        } else {
                            ServiceConfiguration serviceConfiguration2 = this.config;
                            if (serviceConfiguration2 != null && serviceConfiguration2.getLocalize() && (this.locationReportingState == 1 || this.config.getCarMode())) {
                                this.locationManager.requestLocationUpdates(str, this.config.getLocalizeInterval() * 60000, 0.0f, terminalLocationListener, this.handler.getLooper());
                            } else {
                                ServiceConfiguration serviceConfiguration3 = this.config;
                                if (serviceConfiguration3 != null && serviceConfiguration3.getLocalize() && this.locationReportingState == 2) {
                                    this.locationManager.requestLocationUpdates(str, 3600000L, 0.0f, terminalLocationListener, this.handler.getLooper());
                                } else if (!"gps".equals(str)) {
                                    this.locationManager.requestLocationUpdates(str, 1800000L, 0.0f, terminalLocationListener, this.handler.getLooper());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public Date sendGPS(Gps gps) {
        ServiceConfiguration serviceConfiguration = this.config;
        if (serviceConfiguration != null && !Utils.isStringNullOrEmpty(serviceConfiguration.getApiPath())) {
            String str = this.config.getApiPath() + "Terminal/CreateGPS";
            this.datagramQueue.removeIf(new Predicate() { // from class: pl.net.abakus.eremiza.service.TerminalService$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return TerminalService.lambda$sendGPS$0((Datagram) obj);
                }
            });
            this.datagramQueue.add(new Datagram(HttpConnection.RequestMethod.PUT, str, gps, "Błąd wysyłania lokalizacji: ", "", null));
        }
        return Calendar.getInstance().getTime();
    }

    static /* synthetic */ boolean lambda$sendGPS$0(Datagram datagram) {
        return datagram.getSerializableObject() instanceof Gps;
    }

    public ApiSendResponse sendDatagramToApiSync(Datagram datagram) throws Exception {
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(datagram.getApiUri(), datagram.getRequestMethod());
            httpConnection.setHeader("Content-Type", "application/json");
            httpConnection.setHeader("JWT", Utils.createJwtHeader(this.config.getApiUserLogin(), this.config.getApiPasswordHash()));
            String jsonData = datagram.getJsonData();
            if (!Utils.isStringNullOrEmpty(jsonData)) {
                httpConnection.send(jsonData);
            } else {
                httpConnection.execute();
            }
            if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
            }
            JSONObject jSONObject = null;
            if (httpConnection.getResponse() != null) {
                try {
                    jSONObject = new JSONObject(httpConnection.getResponse());
                } catch (Exception e) {
                    Utils.log(e, "Błąd parsowania odpowiedzi JSON: ");
                }
            }
            return new ApiSendResponse(httpConnection.getResponseCode(), jSONObject);
        } finally {
            httpConnection.close();
        }
    }

    private class SenderMethod implements Runnable {
        private SenderMethod() {
        }

        @Override // java.lang.Runnable
        public void run() {
            Datagram datagram;
            while (!TerminalService.this.shouldStop && !Thread.interrupted()) {
                while (true) {
                    try {
                        try {
                            if (Connectivity.isConnected(TerminalService.this) && !Utils.isStringNullOrEmpty(TerminalService.this.config.getApiPasswordHash()) && !Utils.isStringNullOrEmpty(TerminalService.this.config.getApiUserLogin())) {
                                break;
                            }
                            Thread.sleep(1000L);
                            if (Connectivity.isConnected(TerminalService.this)) {
                                Thread.sleep(3000L);
                            }
                        } catch (Exception e) {
                            e = e;
                            datagram = null;
                        }
                    } catch (InterruptedException unused) {
                    }
                }
                datagram = (Datagram) TerminalService.this.datagramQueue.poll(500L, TimeUnit.MILLISECONDS);
                try {
                    if (!TerminalService.this.shouldStop && datagram != null) {
                        ApiSendResponse apiSendResponseSendDatagramToApiSync = TerminalService.this.sendDatagramToApiSync(datagram);
                        if (datagram.getProcessedListener() != null) {
                            datagram.getProcessedListener().onProcessed(datagram, apiSendResponseSendDatagramToApiSync);
                        }
                    }
                } catch (Exception e2) {
                    e = e2;
                    Utils.log(e, datagram != null ? datagram.getErrorText() : "");
                    TerminalService.this.showExceptionToUser(e, datagram != null ? datagram.getErrorText() : "");
                    if (datagram != null && datagram.getProcessedListener() != null) {
                        datagram.getProcessedListener().onProcessed(datagram, new ApiSendResponse(e instanceof NetworkException ? ((NetworkException) e).getStatusCode() : TypedValues.Position.TYPE_PERCENT_WIDTH, null));
                    }
                }
            }
        }
    }

    private class TerminalLocationListener implements LocationListener {
        @Override // android.location.LocationListener
        public void onProviderDisabled(String str) {
        }

        @Override // android.location.LocationListener
        public void onProviderEnabled(String str) {
        }

        @Override // android.location.LocationListener
        public void onStatusChanged(String str, int i, Bundle bundle) {
        }

        private TerminalLocationListener() {
        }

        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            if (TimeUnit.MILLISECONDS.toDays(Math.abs(location.getTime() - System.currentTimeMillis())) >= 7) {
                location.setTime(System.currentTimeMillis());
            }
            if (TerminalService.this.recordingGpx && TerminalService.this.currentGpx != null && "gps".equals(location.getProvider())) {
                try {
                    GPXSegment gPXSegment = TerminalService.this.currentGpx.getTracks().get(0).getSegments().get(TerminalService.this.currentGpx.getTracks().get(0).getSegments().size() - 1);
                    GPXTrackPoint gPXTrackPoint = new GPXTrackPoint((float) location.getLatitude(), (float) location.getLongitude());
                    gPXTrackPoint.setTimeStamp(new Date(location.getTime()));
                    if (location.hasAltitude()) {
                        gPXTrackPoint.setElevation((float) location.getAltitude());
                    }
                    int size = gPXSegment.getTrackPoints().size();
                    if (size > 0) {
                        GPXTrackPoint gPXTrackPoint2 = gPXSegment.getTrackPoints().get(size - 1);
                        Location location2 = new Location("gps");
                        location2.setLatitude(gPXTrackPoint2.getLatitude().floatValue());
                        location2.setLongitude(gPXTrackPoint2.getLongitude().floatValue());
                        TerminalService.this.currentGpx.setDistance(TerminalService.this.currentGpx.getDistance() + location.distanceTo(location2));
                    }
                    gPXSegment.addPoint(gPXTrackPoint);
                    synchronized (TerminalService.this.getBroadcastSync()) {
                        int iBeginBroadcast = TerminalService.this.callbackList.beginBroadcast();
                        for (int i = 0; i < iBeginBroadcast; i++) {
                            try {
                                ((ITerminalServiceCallback) TerminalService.this.callbackList.getBroadcastItem(i)).handleNewGpxTrackPoint(new GeoPos(location.getLatitude(), location.getLongitude()), TerminalService.this.currentGpx.getDistance());
                            } catch (Exception e) {
                                Utils.log(e, "Błąd wysyłania lokalizacji GPX: ");
                                TerminalService.this.showExceptionToUser(e, "Błąd wysyłania lokalizacji GPX: ");
                            }
                        }
                        TerminalService.this.callbackList.finishBroadcast();
                    }
                } catch (Exception e2) {
                    Utils.log(e2);
                }
            }
            TerminalService.this.handleNewLocation(location);
        }
    }
}
