package pl.net.abakus.eremiza.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.text.Html;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.GsonBuilder;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import pl.net.abakus.eremiza.LoginActivity;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.map.GeocoderAbakus;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.BaseUser;
import pl.net.abakus.eremiza.model.ChatMessage;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.SyncMessage;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.NoteStatus;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.model.enums.SyncKind;
import pl.net.abakus.eremiza.service.ipc.ServiceConfiguration;

/* JADX INFO: loaded from: classes2.dex */
public class ERemizaFirebaseMessagingService extends FirebaseMessagingService {
    private static final String MESSAGE = "message";
    private static boolean canProcessFCM = true;
    private boolean alarmNotificationsEnabled;
    private ServiceConfiguration config;
    private Location currentLocation;
    private NotificationManager notificationManager;
    private SharedPreferences prefs;

    public static void setCanProcessFCM(boolean z) {
        canProcessFCM = z;
    }

    @Override // com.google.firebase.messaging.FirebaseMessagingService
    public void onMessageReceived(RemoteMessage remoteMessage) {
        User currentUser;
        SyncMessage syncMessage;
        if (!canProcessFCM || (currentUser = new DatabaseAdapter(this).getCurrentUser()) == null) {
            return;
        }
        this.config = new ServiceConfiguration();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this);
        this.notificationManager = (NotificationManager) getSystemService(Constants.NOTIFICATION_INTENT);
        boolean zProcessAlarmRequest = false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = this.notificationManager.getNotificationChannel(Constants.ALARM_NOTIFICATION_CHANNEL);
            if (notificationChannel == null) {
                Utils.checkNotificationChannels(this.notificationManager);
                notificationChannel = this.notificationManager.getNotificationChannel(Constants.ALARM_NOTIFICATION_CHANNEL);
            }
            this.alarmNotificationsEnabled = (notificationChannel == null || notificationChannel.getImportance() == 0) ? false : true;
        } else {
            this.alarmNotificationsEnabled = true;
        }
        String string = this.prefs.getString(getString(R.string.API_PATH_SETTING), getString(R.string.DEFAULT_API_PATH));
        if (!string.endsWith("/")) {
            string = string + "/";
        }
        this.config.setApiPath(string);
        this.config.setShowAlarmDialog(this.prefs.getBoolean(getString(R.string.SHOW_ALARM_DIALOG_SETTING), true));
        this.config.setCarAutoNavigate(this.prefs.getBoolean(getString(R.string.CAR_AUTO_NAVIGATE_SETTING), true));
        this.config.setApiPasswordHash(currentUser.getPasswordHash());
        this.config.setApiUserLogin(currentUser.getLogin());
        this.config.setUserCcOrgId(currentUser.getCcOrgId());
        this.config.setUserBsisId(Long.valueOf(currentUser.getBsisId()));
        this.config.setUserBsisOuId(Long.valueOf(currentUser.getBsisOuId()));
        this.config.setCarMode(currentUser.getBsisKind() == BsisKind.VEHICLE);
        this.config.setShowDescription(currentUser.hasPermission(Permission.SHOW_DESCRIPTION));
        if (ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0) {
            LocationManager locationManager = (LocationManager) getSystemService("location");
            List<String> allProviders = locationManager.getAllProviders();
            Collections.sort(allProviders);
            Iterator<String> it = allProviders.iterator();
            while (it.hasNext()) {
                Location lastKnownLocation = locationManager.getLastKnownLocation(it.next());
                if (lastKnownLocation != null && TimeUnit.MILLISECONDS.toDays(Math.abs(lastKnownLocation.getTime() - System.currentTimeMillis())) <= 7) {
                    if (this.currentLocation == null) {
                        this.currentLocation = lastKnownLocation;
                    } else if (lastKnownLocation.getTime() - this.currentLocation.getTime() > 180000) {
                        this.currentLocation = lastKnownLocation;
                    }
                }
            }
        }
        if (remoteMessage != null) {
            try {
                if (remoteMessage.getData() == null || remoteMessage.getData().size() <= 0 || (syncMessage = (SyncMessage) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson(remoteMessage.getData().get(MESSAGE), SyncMessage.class)) == null || syncMessage.getSyncKind() == null) {
                    return;
                }
                switch (AnonymousClass2.$SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[syncMessage.getSyncKind().ordinal()]) {
                    case 1:
                    case 2:
                    case 3:
                        zProcessAlarmRequest = processAlarmRequest(syncMessage, currentUser);
                        break;
                    case 4:
                        zProcessAlarmRequest = processNoteRequest(syncMessage);
                        break;
                    case 5:
                        zProcessAlarmRequest = processChatMessageRequest(syncMessage);
                        break;
                    case 6:
                        zProcessAlarmRequest = processNewUserRequest(syncMessage);
                        break;
                }
                if (zProcessAlarmRequest && TerminalService.isRunning()) {
                    try {
                        Intent intent = new Intent(this, (Class<?>) TerminalService.class);
                        intent.putExtra(Constants.SYNC_INTENT, syncMessage);
                        startService(intent);
                    } catch (Exception e) {
                        Utils.log(e);
                    }
                }
            } catch (Exception e2) {
                Utils.log(e2, "Błąd przetwarzania żądania API: ");
            }
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.service.ERemizaFirebaseMessagingService$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind;

        static {
            int[] iArr = new int[SyncKind.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind = iArr;
            try {
                iArr[SyncKind.ALARM.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.ALARM_STATUS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.ALARM_DELIVERY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.NOTE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.CHAT_MESSAGE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.NEW_USER.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    @Override // com.google.firebase.messaging.FirebaseMessagingService
    public void onNewToken(String str) {
        try {
            if (Utils.isStringNullOrEmptyOrWhitespace(str)) {
                return;
            }
            sendRegistrationToServer(str);
        } catch (Exception e) {
            Utils.log(e);
        }
    }

    private void sendRegistrationToServer(String str) {
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        User currentUser = new DatabaseAdapter(this).getCurrentUser();
        if (!Connectivity.isConnected(this) || currentUser == null) {
            return;
        }
        String string = defaultSharedPreferences.getString(getString(R.string.API_PATH_SETTING), getString(R.string.DEFAULT_API_PATH));
        if (!string.endsWith("/")) {
            string = string + "/";
        }
        String str2 = string + "Terminal/RegisterGcmId?gcmId=" + str;
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(str2, HttpConnection.RequestMethod.POST);
            httpConnection.setHeader("Content-Type", "application/json");
            httpConnection.setHeader("JWT", Utils.createJwtHeader(currentUser.getLogin(), currentUser.getPasswordHash()));
            httpConnection.send(new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().toJson(Utils.createUserNotificationConfig()));
            if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
            }
        } catch (Exception e) {
            Utils.log(e, "Request: " + str2);
        } finally {
            httpConnection.close();
        }
    }

    private void showCcNotification(Alarm alarm) {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
        intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent.putExtra(Constants.USER_OPTION_ARGS, 6);
        intent.putExtra(Constants.NOTIFICATION_INTENT, alarm);
        PendingIntent activity = PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688);
        String str = alarm.getOuName() + ": " + (alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarm" : "test gotowości");
        String str2 = !Utils.isStringNullOrEmpty(alarm.getSubKind()) ? alarm.getOuName() + ": " + alarm.getSubKind() : str;
        String address = alarm.getAddress();
        if (!Utils.isStringNullOrEmpty(address)) {
            str2 = str2 + ". " + address;
        }
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
        inboxStyle.setBigContentTitle(str2);
        inboxStyle.setSummaryText("Kliknij aby otworzyć");
        if (this.config.getShowDescription() && !Utils.isStringNullOrEmpty(alarm.getDescription())) {
            for (String str3 : alarm.getDescription().split("\n")) {
                inboxStyle.addLine(str3);
            }
        }
        NotificationCompat.Builder contentIntent = new NotificationCompat.Builder(getApplicationContext(), Constants.CC_ALARM_NOTIFICATION_CHANNEL).setTicker(str).setContentTitle(str2).setContentText("Kliknij aby otworzyć").setStyle(inboxStyle).setPriority(0).setSmallIcon(R.drawable.alarm_notification).setDefaults(6).setAutoCancel(true).setContentIntent(activity);
        String string = this.prefs.getString(getString(R.string.CC_ALARM_NOTIFICATION_SETTING), null);
        if (string == null || string.startsWith("file")) {
            contentIntent.setSound(Settings.System.DEFAULT_NOTIFICATION_URI);
        } else if (!string.isEmpty()) {
            contentIntent.setSound(Uri.parse(string));
        }
        this.notificationManager.notify(alarm.getId().toString(), 4, contentIntent.build());
    }

    private void showAlarmNotification(Alarm alarm) {
        String string;
        long j;
        String str;
        StringBuilder sbAppend;
        String bsisName;
        Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
        intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent.putExtra(Constants.USER_OPTION_ARGS, 3);
        intent.putExtra("alarm", alarm);
        PendingIntent activity = PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688);
        String str2 = alarm.getKind() == AlarmKind.MOBILE ? " od " : " z ";
        String str3 = "Nowy " + (alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarm" : "test gotowości") + (!Utils.isStringNullOrEmpty(alarm.getBsisName()) ? str2 + alarm.getBsisName() : "");
        if (!Utils.isStringNullOrEmpty(alarm.getSubKind())) {
            if (Utils.isStringNullOrEmpty(alarm.getAddress())) {
                sbAppend = new StringBuilder().append(alarm.getSubKind()).append(str2);
                bsisName = alarm.getBsisName();
            } else {
                sbAppend = new StringBuilder().append(alarm.getSubKind()).append(": ");
                bsisName = alarm.getAddress();
            }
            string = sbAppend.append(bsisName).toString();
        } else {
            String str4 = alarm.getKind() != AlarmKind.COMBAT_TEST ? "Alarm" : "Test gotowości";
            string = !Utils.isStringNullOrEmpty(alarm.getAddress()) ? str4 + ": " + alarm.getAddress() : str4 + str2 + alarm.getBsisName();
        }
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
        inboxStyle.setBigContentTitle(string);
        inboxStyle.setSummaryText("Kliknij aby otworzyć");
        if (!this.config.getShowDescription() || Utils.isStringNullOrEmpty(alarm.getDescription())) {
            j = 1000;
        } else {
            j = 1000;
            for (String str5 : alarm.getDescription().split("\n")) {
                inboxStyle.addLine(str5);
            }
        }
        Context applicationContext = getApplicationContext();
        if (alarm.getKind() == AlarmKind.COMBAT_TEST) {
            str = Constants.COMBAT_TEST_NOTIFICATION_CHANNEL;
        } else {
            str = Constants.ALARM_NOTIFICATION_CHANNEL;
        }
        NotificationCompat.Builder contentIntent = new NotificationCompat.Builder(applicationContext, str).setTicker(str3).setContentTitle(string).setContentText("Kliknij aby otworzyć").setStyle(inboxStyle).setPriority(1).setSmallIcon(R.drawable.alarm_notification).setDefaults(6).setAutoCancel(true).setContentIntent(activity);
        Intent intent2 = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
        intent2.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent2.putExtra(Constants.USER_OPTION_ARGS, 3);
        intent2.putExtra(Constants.USER_SUB_OPTION_ARGS, 2);
        intent2.putExtra("alarm", alarm);
        PendingIntent activity2 = PendingIntent.getActivity(getApplicationContext(), ((int) (Calendar.getInstance().getTimeInMillis() / j)) + 1, intent2, 1140850688);
        Intent intent3 = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
        intent3.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent3.putExtra(Constants.USER_OPTION_ARGS, 3);
        intent3.putExtra(Constants.USER_SUB_OPTION_ARGS, 3);
        intent3.putExtra("alarm", alarm);
        contentIntent.addAction(R.drawable.apply, getString(R.string.confirm), activity2).addAction(R.drawable.error, getString(R.string.decline), PendingIntent.getActivity(getApplicationContext(), ((int) (Calendar.getInstance().getTimeInMillis() / j)) + 2, intent3, 1140850688));
        String string2 = this.prefs.getString(getString(alarm.getKind() == AlarmKind.COMBAT_TEST ? R.string.COMBAT_TEST_NOTIFICATION_SETTING : R.string.ALARM_NOTIFICATION_SETTING), null);
        if (Utils.isStringNullOrEmpty(string2) || Settings.System.DEFAULT_ALARM_ALERT_URI.toString().equals(string2) || Settings.System.DEFAULT_NOTIFICATION_URI.toString().equals(string2) || string2.startsWith("file")) {
            contentIntent.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/alarm"), 4);
        } else {
            contentIntent.setSound(Uri.parse(string2), 4);
        }
        this.notificationManager.notify(alarm.getId().toString(), 3, contentIntent.build());
    }

    private void showAlarmStatusNotification(Alarm alarm) {
        String string;
        StringBuilder sbAppend;
        String bsisName;
        Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
        intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent.putExtra(Constants.USER_OPTION_ARGS, 3);
        intent.putExtra("alarm", alarm);
        PendingIntent activity = PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688);
        String str = alarm.getKind() == AlarmKind.MOBILE ? " od " : " z ";
        String str2 = "Aktualizacja statusu " + (alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarmu" : "testu gotowości") + (!Utils.isStringNullOrEmpty(alarm.getBsisName()) ? str + alarm.getBsisName() : "");
        if (!Utils.isStringNullOrEmpty(alarm.getSubKind())) {
            if (Utils.isStringNullOrEmpty(alarm.getAddress())) {
                sbAppend = new StringBuilder().append(alarm.getSubKind()).append(str);
                bsisName = alarm.getBsisName();
            } else {
                sbAppend = new StringBuilder().append(alarm.getSubKind()).append(": ");
                bsisName = alarm.getAddress();
            }
            string = sbAppend.append(bsisName).toString();
        } else {
            String str3 = alarm.getKind() != AlarmKind.COMBAT_TEST ? "Alarm" : "Test gotowości";
            string = !Utils.isStringNullOrEmpty(alarm.getAddress()) ? str3 + ": " + alarm.getAddress() : str3 + str + alarm.getBsisName();
        }
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
        inboxStyle.setBigContentTitle(string);
        inboxStyle.setSummaryText("Twój status: " + alarm.getStatus().toString());
        inboxStyle.addLine("Alarmowano: " + alarm.getDelivered());
        inboxStyle.addLine("Potwierdziło: " + alarm.getConfirmed());
        inboxStyle.addLine("Odrzuciło: " + alarm.getDeclined());
        if (alarm.getDrivers() == alarm.getDriversCatC()) {
            inboxStyle.addLine("Kierowcy C: " + alarm.getDriversCatC());
        } else if (alarm.getDriversCatC() == 0) {
            inboxStyle.addLine("Kierowcy B: " + alarm.getDrivers());
        } else {
            inboxStyle.addLine("Kierowcy C: " + alarm.getDriversCatC());
            inboxStyle.addLine("Kierowcy B: " + (alarm.getDrivers() - alarm.getDriversCatC()));
        }
        inboxStyle.addLine("Dowódcy: " + alarm.getCommanders());
        inboxStyle.addLine("Pierwsza pomoc: " + alarm.getFirstAid());
        NotificationCompat.Builder contentIntent = new NotificationCompat.Builder(getApplicationContext(), Constants.ALARM_STATUS_NOTIFICATION_CHANNEL).setTicker(str2).setContentTitle(string).setContentText("Kliknij aby otworzyć").setStyle(inboxStyle).setPriority(-1).setSmallIcon(R.drawable.alarm_status_notification).setDefaults(6).setAutoCancel(true).setContentIntent(activity);
        String string2 = this.prefs.getString(getString(R.string.ALARM_STATUS_NOTIFICATION_SETTING), null);
        if (string2 == null || Settings.System.DEFAULT_NOTIFICATION_URI.toString().equals(string2) || string2.startsWith("file")) {
            contentIntent.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/status"));
        } else if (!string2.isEmpty()) {
            contentIntent.setSound(Uri.parse(string2));
        }
        this.notificationManager.notify(5, contentIntent.build());
    }

    private void sendAlarmDelivered(Alarm alarm) {
        String str = this.config.getApiPath() + "Alarm/Status?bsisId=" + this.config.getUserBsisId() + "&alarmId=" + alarm.getId() + "&status=" + AlarmNotificationStatus.DELIVERED.getNumber();
        if (Utils.isLocationAccurate(this.currentLocation)) {
            str = str + "&latitude=" + this.currentLocation.getLatitude() + "&longitude=" + this.currentLocation.getLongitude();
        }
        HttpConnection httpConnection = new HttpConnection();
        try {
            try {
                httpConnection.open(str, HttpConnection.RequestMethod.POST);
                httpConnection.setHeader("Content-Type", "application/json");
                httpConnection.setHeader("JWT", Utils.createJwtHeader(this.config.getApiUserLogin(), this.config.getApiPasswordHash()));
                httpConnection.execute();
                if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                    throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                }
                JSONObject jSONObject = new JSONObject(httpConnection.getResponse());
                alarm.setStatus(AlarmNotificationStatus.DELIVERED);
                try {
                    alarm.setDelivered(jSONObject.getInt(DatabaseAdapter.COL_ALARM_DELIVERED));
                } catch (Exception e) {
                    Utils.log(e);
                }
                try {
                    alarm.setConfirmed(jSONObject.getInt(DatabaseAdapter.COL_ALARM_CONFIRMED));
                } catch (Exception e2) {
                    Utils.log(e2);
                }
                try {
                    alarm.setDeclined(jSONObject.getInt(DatabaseAdapter.COL_ALARM_DECLINED));
                } catch (Exception e3) {
                    Utils.log(e3);
                }
                try {
                    alarm.setCommanders(jSONObject.getInt(DatabaseAdapter.COL_ALARM_COMMANDERS));
                } catch (Exception e4) {
                    Utils.log(e4);
                }
                try {
                    alarm.setDrivers(jSONObject.getInt(DatabaseAdapter.COL_ALARM_DRIVERS));
                } catch (Exception e5) {
                    Utils.log(e5);
                }
                try {
                    alarm.setDriversCatC(jSONObject.getInt("driversCatC"));
                } catch (Exception e6) {
                    Utils.log(e6);
                }
                try {
                    alarm.setFirstAid(jSONObject.getInt("firstAid"));
                } catch (Exception e7) {
                    Utils.log(e7);
                }
                try {
                    new DatabaseAdapter(this).saveAlarm(alarm);
                } catch (Exception e8) {
                    Utils.log(e8);
                }
                if (TerminalService.isRunning()) {
                    try {
                        Intent intent = new Intent(this, (Class<?>) TerminalService.class);
                        intent.putExtra(Constants.SYNC_INTENT, new SyncMessage(alarm));
                        startService(intent);
                    } catch (Exception e9) {
                        Utils.log(e9);
                    }
                }
            } catch (Exception e10) {
                Utils.log(e10, "Request: " + str);
            }
        } finally {
            httpConnection.close();
        }
    }

    private synchronized boolean processAlarmRequest(SyncMessage syncMessage, User user) {
        Uri uri;
        String str;
        Alarm alarm = syncMessage.getAlarm();
        if (alarm == null || !alarm.isValid()) {
            return false;
        }
        if (!Utils.equals(Long.valueOf(alarm.getOuId()), this.config.getUserBsisOuId())) {
            if (this.config.getUserCcOrgId() == null || this.config.getUserBsisId() == null) {
                return false;
            }
            try {
                alarm.setStatus(AlarmNotificationStatus.DELIVERED);
                alarm.setBsisId(this.config.getUserBsisId());
                new DatabaseAdapter(this).saveAlarm(alarm);
                if (syncMessage.getSyncKind() == SyncKind.ALARM && this.prefs.getBoolean(getString(R.string.SHOW_CC_ALARM_NOTIFICATIONS_SETTING), true)) {
                    showCcNotification(alarm);
                }
            } catch (Exception e) {
                Utils.log(e);
            }
            return true;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this);
        boolean zIsAlarmPersisted = databaseAdapter.isAlarmPersisted(alarm);
        try {
            if (zIsAlarmPersisted) {
                alarm.setStatus(databaseAdapter.getAlarmNotificationStatus(alarm.getId()));
                alarm.setTimeCost(databaseAdapter.getAlarmTimeCost(alarm.getId()));
            } else {
                alarm.setStatus(AlarmNotificationStatus.DELIVERED);
                if (alarm.getLatLong() != null && this.currentLocation != null) {
                    try {
                        alarm.setTimeCost(new GeocoderAbakus(user).getTimeCost(alarm.getLatitude().doubleValue(), alarm.getLongitude().doubleValue(), this.currentLocation.getLatitude(), this.currentLocation.getLongitude()));
                    } catch (Exception e2) {
                        Utils.log(e2);
                    }
                }
            }
            databaseAdapter.saveAlarm(alarm);
        } catch (Exception e3) {
            Utils.log(e3);
        }
        if (!alarm.isDeleted() && !zIsAlarmPersisted && !this.config.getCarMode() && System.currentTimeMillis() < alarm.getExpiration().getTime()) {
            if (TerminalService.isRunning()) {
                if (this.config.getShowAlarmDialog() && Utils.canDrawOverlays(this)) {
                    try {
                        Intent intent = new Intent(this, (Class<?>) TerminalService.class);
                        intent.putExtra("alarm", alarm);
                        startService(intent);
                    } catch (Exception e4) {
                        Utils.log(e4);
                    }
                } else if (this.alarmNotificationsEnabled && this.prefs.getBoolean(getString(R.string.SHOW_ALARM_NOTIFICATIONS_SETTING), true)) {
                    showAlarmNotification(alarm);
                } else {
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
                            string = this.prefs.getString(getString(alarm.getKind() == AlarmKind.COMBAT_TEST ? R.string.COMBAT_TEST_NOTIFICATION_SETTING : R.string.ALARM_NOTIFICATION_SETTING), null);
                        }
                        if (Utils.isStringNullOrEmpty(string) || Settings.System.DEFAULT_ALARM_ALERT_URI.toString().equals(string) || Settings.System.DEFAULT_NOTIFICATION_URI.toString().equals(string)) {
                            uri = Uri.parse("android.resource://pl.net.abakus.eremiza/raw/alarm");
                        } else {
                            uri = Uri.parse(string);
                        }
                        final Ringtone ringtone = RingtoneManager.getRingtone(getApplicationContext(), uri);
                        ringtone.setAudioAttributes(new AudioAttributes.Builder().setContentType(4).setUsage(4).build());
                        ringtone.play();
                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.service.ERemizaFirebaseMessagingService.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (ringtone.isPlaying()) {
                                    ringtone.stop();
                                }
                            }
                        }, 30000L);
                    } catch (Exception e5) {
                        Utils.log(e5, "Błąd odtwarzania powiadomienia o alarmie: ");
                    }
                    ((Vibrator) getSystemService("vibrator")).vibrate(new long[]{0, 500, 500, 750, 500, 1000, 500, 500, 500, 750, 500, 1000}, -1, new AudioAttributes.Builder().setContentType(4).setUsage(4).build());
                }
            } else if (this.alarmNotificationsEnabled && this.prefs.getBoolean(getString(R.string.SHOW_ALARM_NOTIFICATIONS_SETTING), true)) {
                showAlarmNotification(alarm);
            }
            if (!zIsAlarmPersisted) {
                sendAlarmDelivered(alarm);
            }
        } else {
            if (syncMessage.getSyncKind() == SyncKind.ALARM_STATUS && !this.config.getCarMode() && ((Utils.equals(alarm.getBsisId(), this.config.getUserBsisId()) || alarm.getStatus() == AlarmNotificationStatus.CONFIRMED) && this.prefs.getBoolean(getString(R.string.SHOW_PARTICIPATION_NOTIFICATIONS_SETTING), false))) {
                showAlarmStatusNotification(alarm);
            } else if (!alarm.isDeleted() && !zIsAlarmPersisted && this.config.getCarMode()) {
                if (TerminalService.isRunning()) {
                    if (this.config.getCarAutoNavigate() && alarm.getLatLong() != null && System.currentTimeMillis() < alarm.getExpiration().getTime()) {
                        try {
                            Intent intent2 = new Intent(this, (Class<?>) TerminalService.class);
                            intent2.putExtra("alarm", alarm);
                            startService(intent2);
                        } catch (Exception e6) {
                            Utils.log(e6);
                        }
                    }
                }
            }
            if (!zIsAlarmPersisted && this.config.getUserBsisId() != null && !Utils.isStringNullOrEmpty(this.config.getApiPath()) && Connectivity.isConnected(this)) {
                sendAlarmDelivered(alarm);
            }
        }
        return true;
    }

    private synchronized boolean processNoteRequest(SyncMessage syncMessage) {
        boolean z;
        Note note = syncMessage.getNote();
        if (note == null || !note.isValid() || !Utils.equals(Long.valueOf(note.getBsisId()), this.config.getUserBsisId())) {
            return false;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this);
        try {
            note.setId(databaseAdapter.getNoteId(note.getRemizaId()));
            note.setStatus(NoteStatus.SENT);
            z = note.getId() != null;
        } catch (Exception e) {
            e = e;
            z = false;
        }
        try {
            note.setId(Long.valueOf(databaseAdapter.saveNote(note)));
        } catch (Exception e2) {
            e = e2;
            Utils.log(e);
        }
        if (!note.isDeleted() && this.prefs.getBoolean(getString(R.string.SHOW_NOTE_NOTIFICATIONS_SETTING), false)) {
            Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
            intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            intent.putExtra(Constants.USER_OPTION_ARGS, 2);
            intent.putExtra(Constants.NOTE_INTENT, note);
            this.notificationManager.notify(8, new NotificationCompat.Builder(getApplicationContext(), Constants.OTHER_NOTIFICATION_CHANNEL).setTicker(z ? "Aktualizacja notatki" : "Nowa notatka").setContentTitle(note.getContent()).setContentText("Kliknij aby otworzyć").setSmallIcon(R.drawable.note_notification).setDefaults(-1).setPriority(0).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688)).build());
        }
        return true;
    }

    private synchronized boolean processChatMessageRequest(SyncMessage syncMessage) {
        boolean z;
        CharSequence[] charSequenceArray;
        ChatMessage chatMessage = syncMessage.getChatMessage();
        if (chatMessage == null || !chatMessage.isValid() || !Utils.equals(Long.valueOf(chatMessage.getOuId()), this.config.getUserBsisOuId())) {
            return false;
        }
        DatabaseAdapter databaseAdapter = new DatabaseAdapter(this);
        try {
            chatMessage.setId(databaseAdapter.getChatMessageId(chatMessage.getRemizaId()));
            chatMessage.setRead(databaseAdapter.isChatMessageRead(chatMessage.getId()));
            chatMessage.setStatus(NoteStatus.SENT);
            z = chatMessage.getId() != null;
        } catch (Exception e) {
            e = e;
            z = false;
        }
        try {
            chatMessage.setId(Long.valueOf(databaseAdapter.saveChatMessage(chatMessage)));
        } catch (Exception e2) {
            e = e2;
            Utils.log(e);
        }
        if (!this.config.getCarMode() && !chatMessage.isDeleted() && Calendar.getInstance().getTimeInMillis() - chatMessage.getAquired().getTime() <= 3600000 && this.prefs.getBoolean(getString(R.string.SHOW_CHAT_NOTIFICATIONS_SETTING), true)) {
            Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
            intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            intent.putExtra(Constants.USER_OPTION_ARGS, 4);
            intent.putExtra("chat_message", chatMessage);
            String str = z ? "Aktualizacja wiadomości" : "Nowa wiadomość";
            String string = Html.fromHtml(chatMessage.getContent(), 0).toString();
            NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
            inboxStyle.setBigContentTitle("Nowe wiadomości");
            inboxStyle.setSummaryText("Kliknij aby otworzyć");
            for (StatusBarNotification statusBarNotification : this.notificationManager.getActiveNotifications()) {
                if (statusBarNotification.getId() == 7 && statusBarNotification.getNotification().extras.containsKey(NotificationCompat.EXTRA_TEXT_LINES) && (charSequenceArray = statusBarNotification.getNotification().extras.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES)) != null && charSequenceArray.length > 0) {
                    for (CharSequence charSequence : charSequenceArray) {
                        inboxStyle.addLine(charSequence);
                    }
                }
            }
            inboxStyle.addLine(string);
            NotificationCompat.Builder contentIntent = new NotificationCompat.Builder(getApplicationContext(), Constants.CHAT_MESSAGE_NOTIFICATION_CHANNEL).setTicker(str).setContentTitle(string).setContentText("Kliknij aby otworzyć").setStyle(inboxStyle).setPriority(0).setSmallIcon(R.drawable.chat_message_notification).setDefaults(6).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688));
            String string2 = this.prefs.getString(getString(R.string.CHAT_MESSAGE_NOTIFICATION_SETTING), null);
            if (string2 == null || Settings.System.DEFAULT_NOTIFICATION_URI.toString().equals(string2) || string2.startsWith("file")) {
                contentIntent.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/chat_message"));
            } else if (!string2.isEmpty()) {
                contentIntent.setSound(Uri.parse(string2));
            }
            this.notificationManager.notify(7, contentIntent.build());
        }
        return true;
    }

    private synchronized boolean processNewUserRequest(SyncMessage syncMessage) {
        BaseUser user = syncMessage.getUser();
        if (user == null || !user.isValid()) {
            return false;
        }
        this.prefs.edit().putBoolean(getString(R.string.ADMIN_WARNING_SETTING), true).commit();
        if (this.prefs.getBoolean(getString(R.string.SHOW_ADMINISTRATION_NOTIFICATIONS_SETTING), true)) {
            Intent intent = new Intent(getApplicationContext(), (Class<?>) LoginActivity.class);
            intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            intent.putExtra(Constants.USER_OPTION_ARGS, 5);
            intent.putExtra(Constants.NEW_USER_INTENT, user);
            this.notificationManager.notify(6, new NotificationCompat.Builder(getApplicationContext(), Constants.OTHER_NOTIFICATION_CHANNEL).setTicker("Nowy użytkownik e-Remiza").setContentTitle("Nowy użytkownik e-Remiza: " + user.getName() + " z jednostki: " + user.getOrgName()).setContentText("Kliknij aby zautoryzować").setSmallIcon(R.drawable.new_user_notification).setDefaults(-1).setPriority(0).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 1140850688)).build());
        }
        return true;
    }
}
