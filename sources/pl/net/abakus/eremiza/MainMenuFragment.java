package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import pl.net.abakus.eremiza.NavigationDrawerFragment;
import pl.net.abakus.eremiza.events.ILocationReceivedListener;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.LocationEventObject;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.AlarmManager;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Encapsulator;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class MainMenuFragment extends Fragment {
    private static final int CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE = 100;
    private static final int SELECT_IMAGE_ACTIVITY_REQUEST_CODE = 101;
    private static File staticImageFile;
    private static File staticImageSavedFile;
    private NavigationDrawerFragment.NavigationDrawerCallbacks activityCallbacks;
    private MenuItem adminMenuItem;
    private AlarmManager alarmManager;
    private Button buttonAlarms;
    private Button buttonChatOrStatuses;
    private Button buttonGpsInfo;
    private Button buttonHydrants;
    private Button buttonMap;
    private Button buttonPictureOrNotesOrChat;
    private Button buttonProgressBar;
    private boolean carMode;
    private Timer checkOngoingAlarmTimer;
    private AlertDialog dialog;
    private Handler handler;
    private boolean hasAlarmAddPermisssion;
    private boolean hasGaleryAddPermisssion;
    private LocationManager locationManager;
    private NotificationManager notificationManager;
    private SharedPreferences prefs;
    private ILocationReceivedListener locationReceivedListener = new ILocationReceivedListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.9
        @Override // pl.net.abakus.eremiza.events.ILocationReceivedListener
        public void onLocationReceived(final LocationEventObject locationEventObject) {
            MainMenuFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.9.1
                @Override // java.lang.Runnable
                public void run() {
                    MainMenuFragment.this.setLocationReportingIcon(locationEventObject.getGpsData(), locationEventObject.getReportingState());
                }
            });
        }
    };
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.10
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM) {
                MainMenuFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainMenuFragment.this.checkOngoingAlarm();
                    }
                });
                return;
            }
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.CHAT_MESSAGE) {
                MainMenuFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.10.2
                    /* JADX WARN: Removed duplicated region for block: B:9:0x0033  */
                    @Override // java.lang.Runnable
                    /*
                        Code decompiled incorrectly, please refer to instructions dump.
                        To view partially-correct code enable 'Show inconsistent code' option in preferences
                    */
                    public void run() {
                        /*
                            r4 = this;
                            pl.net.abakus.eremiza.MainMenuFragment$10 r0 = pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.this
                            pl.net.abakus.eremiza.MainMenuFragment r0 = pl.net.abakus.eremiza.MainMenuFragment.this
                            boolean r0 = r0.isAdded()
                            if (r0 == 0) goto L37
                            pl.net.abakus.eremiza.MainMenuFragment$10 r0 = pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.this
                            pl.net.abakus.eremiza.MainMenuFragment r0 = pl.net.abakus.eremiza.MainMenuFragment.this
                            pl.net.abakus.eremiza.MainMenuFragment$10 r1 = pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.this
                            pl.net.abakus.eremiza.MainMenuFragment r1 = pl.net.abakus.eremiza.MainMenuFragment.this
                            boolean r1 = pl.net.abakus.eremiza.MainMenuFragment.access$1300(r1)
                            if (r1 == 0) goto L33
                            pl.net.abakus.eremiza.MainMenuFragment$10 r1 = pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.this
                            pl.net.abakus.eremiza.MainMenuFragment r1 = pl.net.abakus.eremiza.MainMenuFragment.this
                            android.content.SharedPreferences r1 = pl.net.abakus.eremiza.MainMenuFragment.access$1400(r1)
                            pl.net.abakus.eremiza.MainMenuFragment$10 r2 = pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.this
                            pl.net.abakus.eremiza.MainMenuFragment r2 = pl.net.abakus.eremiza.MainMenuFragment.this
                            r3 = 2131755055(0x7f10002f, float:1.9140978E38)
                            java.lang.String r2 = r2.getString(r3)
                            r3 = 1
                            boolean r1 = r1.getBoolean(r2, r3)
                            if (r1 == 0) goto L33
                            goto L34
                        L33:
                            r3 = 0
                        L34:
                            pl.net.abakus.eremiza.MainMenuFragment.access$1500(r0, r3)
                        L37:
                            return
                        */
                        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.MainMenuFragment.AnonymousClass10.AnonymousClass2.run():void");
                    }
                });
            } else {
                if (MainMenuFragment.this.adminMenuItem == null || syncMessageEventObject.getSyncMessage().getSyncKind() != SyncKind.NEW_USER) {
                    return;
                }
                MainMenuFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.10.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MainMenuFragment.this.isAdded()) {
                            MainMenuFragment.this.adminMenuItem.setVisible(MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.ADMIN_WARNING_SETTING), false));
                        }
                    }
                });
            }
        }
    };

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.handler = new Handler();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        this.alarmManager = new AlarmManager(this, this.handler);
        this.locationManager = (LocationManager) getActivity().getSystemService("location");
        this.notificationManager = (NotificationManager) getActivity().getSystemService(Constants.NOTIFICATION_INTENT);
        setHasOptionsMenu(true);
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        if (Operations.getInstance().getCurrentUser() != null) {
            this.carMode = Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE;
            this.hasAlarmAddPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.ALARM_ADD_ALARM);
            this.hasGaleryAddPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.GALLERY_ADD);
        }
        Operations.getInstance().addLocationReceivedListener(this.locationReceivedListener);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
        int screenOrientation = Utils.getScreenOrientation(getActivity());
        if (screenOrientation == 1 || screenOrientation == 9 || screenOrientation == 7 || screenOrientation == 12) {
            this.buttonChatOrStatuses.setText(this.carMode ? getString(R.string.title_section_statuses) : getString(R.string.title_section_chat_messages));
            if (this.hasGaleryAddPermisssion) {
                this.buttonPictureOrNotesOrChat.setText(getString(R.string.take_picture));
            } else {
                this.buttonPictureOrNotesOrChat.setText(this.carMode ? getString(R.string.title_section_chat_messages) : getString(R.string.title_section_notes));
            }
        }
        Button button = this.buttonChatOrStatuses;
        boolean z = this.carMode;
        int i = R.drawable.chat_message;
        button.setCompoundDrawablesWithIntrinsicBounds(0, z ? R.drawable.status : R.drawable.chat_message, 0, 0);
        if (this.hasGaleryAddPermisssion) {
            this.buttonPictureOrNotesOrChat.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.camera, 0, 0);
        } else {
            Button button2 = this.buttonPictureOrNotesOrChat;
            if (!this.carMode) {
                i = R.drawable.note;
            }
            button2.setCompoundDrawablesWithIntrinsicBounds(0, i, 0, 0);
        }
        checkOngoingAlarm();
        setChatOrStatusesIcon(checkChatNotificationsEnabled() && this.prefs.getBoolean(getString(R.string.SHOW_CHAT_NOTIFICATIONS_SETTING), true));
        setLocationReportingIcon(Operations.getInstance().getCurrentLocation(), Operations.getInstance().getLocationReportingState());
        setHandlers();
        this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.1
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager inputMethodManager;
                if (MainMenuFragment.this.getActivity() == null || (inputMethodManager = (InputMethodManager) MainMenuFragment.this.getActivity().getSystemService("input_method")) == null || MainMenuFragment.this.getView() == null || MainMenuFragment.this.getView().getWindowToken() == null) {
                    return;
                }
                inputMethodManager.hideSoftInputFromWindow(MainMenuFragment.this.getView().getWindowToken(), 0);
            }
        }, 50L);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) throws Throwable {
        File file;
        File file2;
        if (i == 100 && (file = staticImageFile) != null) {
            if (i2 == -1 && (file.exists() || ((file2 = staticImageSavedFile) != null && file2.exists()))) {
                if (staticImageFile.exists()) {
                    sendMediaWithQuestion();
                    return;
                }
                try {
                    Utils.copyFile(staticImageSavedFile, staticImageFile);
                    sendMediaWithQuestion();
                    getActivity().sendBroadcast(new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE", Uri.fromFile(staticImageSavedFile)));
                    staticImageSavedFile = null;
                    return;
                } catch (Exception e) {
                    Utils.log(e);
                    Toast.makeText(getActivity(), "Błąd odczytu obrazu!", 1).show();
                    return;
                }
            }
            if (staticImageFile.exists()) {
                try {
                    staticImageFile.delete();
                } catch (Exception e2) {
                    Utils.log(e2, "Błąd usuwania pliku obrazu: ");
                }
                staticImageFile = null;
                staticImageSavedFile = null;
                return;
            }
            return;
        }
        if (i == 101 && i2 == -1 && staticImageFile != null && intent.getData() != null) {
            try {
                File file3 = new File(Utils.getRealPathFromURI(intent.getData(), getActivity()));
                String lowerCase = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf(".") + 1).toLowerCase(Locale.getDefault());
                if (!"jpg".equals(lowerCase) && !"jpeg".equals(lowerCase) && !"jpe".equals(lowerCase) && !"png".equals(lowerCase)) {
                    Toast.makeText(getActivity(), "Nieobsługiwany typ obrazu!", 1).show();
                    return;
                } else {
                    Utils.copyFile(file3, staticImageFile);
                    sendMediaWithQuestion();
                    return;
                }
            } catch (Exception e3) {
                Utils.log(e3);
                Toast.makeText(getActivity(), "Błąd odczytu obrazu!", 1).show();
                return;
            }
        }
        if (i == 9000 && this.locationManager.isProviderEnabled("gps")) {
            Operations.getInstance().startGpxRecording(false);
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        File file;
        super.onResume();
        if (this.dialog == null && (file = staticImageFile) != null && file.exists()) {
            sendMediaWithQuestion();
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getOrgAdmin()) {
            menuInflater.inflate(R.menu.admin, menu);
            this.adminMenuItem = menu.findItem(R.id.action_admin);
            if (isAdded()) {
                this.adminMenuItem.setVisible(this.prefs.getBoolean(getString(R.string.ADMIN_WARNING_SETTING), false));
            } else {
                this.adminMenuItem.setVisible(false);
            }
        } else {
            menuInflater.inflate(R.menu.refresh, menu);
        }
        menu.findItem(R.id.action_refresh).setVisible(Connectivity.isConnected(getActivity()));
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_refresh) {
            this.activityCallbacks.onSynchronizeTask();
            return true;
        }
        if (menuItem.getItemId() == R.id.action_admin) {
            this.activityCallbacks.onShowNewUser(null, null);
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_main_menu, viewGroup, false);
        Button button = (Button) viewInflate.findViewById(R.id.buttonMap);
        this.buttonMap = button;
        button.setTag(new PositionHolder(this, R.string.title_section_map));
        Button button2 = (Button) viewInflate.findViewById(R.id.buttonHydrants);
        this.buttonHydrants = button2;
        button2.setTag(new PositionHolder(R.string.title_section_map, 1));
        Button button3 = (Button) viewInflate.findViewById(R.id.buttonAlarms);
        this.buttonAlarms = button3;
        button3.setTag(new PositionHolder(this, R.string.title_section_alarms));
        Button button4 = (Button) viewInflate.findViewById(R.id.buttonChatOrStatuses);
        this.buttonChatOrStatuses = button4;
        User currentUser = Operations.getInstance().getCurrentUser();
        int i = R.string.title_section_chat_messages;
        button4.setTag(new PositionHolder(this, (currentUser == null || Operations.getInstance().getCurrentUser().getBsisKind() != BsisKind.VEHICLE) ? R.string.title_section_chat_messages : R.string.title_section_statuses));
        Button button5 = (Button) viewInflate.findViewById(R.id.buttonGpsInfo);
        this.buttonGpsInfo = button5;
        button5.setTag(new PositionHolder(this, R.string.title_section_gps_info));
        Button button6 = (Button) viewInflate.findViewById(R.id.buttonPictureOrNotesOrChat);
        this.buttonPictureOrNotesOrChat = button6;
        if (Operations.getInstance().getCurrentUser() == null || Operations.getInstance().getCurrentUser().getBsisKind() != BsisKind.VEHICLE) {
            i = R.string.title_section_notes;
        }
        button6.setTag(new PositionHolder(this, i));
        this.buttonProgressBar = (Button) viewInflate.findViewById(R.id.buttonProgressBar);
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        Operations.getInstance().removeLocationReceivedListener(this.locationReceivedListener);
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
        Timer timer = this.checkOngoingAlarmTimer;
        if (timer != null) {
            timer.cancel();
            this.checkOngoingAlarmTimer = null;
        }
        this.alarmManager.dismissDialog();
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroyView();
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NavigationDrawerFragment.NavigationDrawerCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NavigationDrawerCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    private void setHandlers() {
        this.buttonMap.setOnClickListener(new ButtonShowFragmentOnClickListener());
        this.buttonHydrants.setOnClickListener(new ButtonShowFragmentOnClickListener());
        this.buttonChatOrStatuses.setOnClickListener(new ButtonShowFragmentOnClickListener());
        this.buttonChatOrStatuses.setOnLongClickListener(new ButtonChatOrStatusesOnLongClickListener());
        this.buttonGpsInfo.setOnClickListener(new ButtonShowFragmentOnClickListener());
        this.buttonGpsInfo.setOnLongClickListener(new ButtonGpsInfoOnLongClickListener());
        if (this.hasAlarmAddPermisssion) {
            this.buttonAlarms.setOnTouchListener(new ButtonAlarmsOnTouchListener());
        } else {
            this.buttonAlarms.setOnClickListener(new ButtonShowFragmentOnClickListener());
        }
        if (this.hasGaleryAddPermisssion) {
            this.buttonPictureOrNotesOrChat.setOnClickListener(new ButtonTakePictureOnClickListener());
        } else {
            this.buttonPictureOrNotesOrChat.setOnClickListener(new ButtonShowFragmentOnClickListener());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLocationReportingIcon(Location location, int i) {
        if (isAdded()) {
            boolean z = this.prefs.getBoolean(getString(R.string.LOCALIZE_SETTING), true);
            boolean z2 = location != null && location.hasAccuracy() && location.getAccuracy() < 250.0f;
            if (!z && !this.carMode) {
                this.buttonGpsInfo.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.gps, 0, 0);
                return;
            }
            if (i == 2) {
                this.buttonGpsInfo.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.gps_standby, 0, 0);
            } else if (i == 1 || i == 3) {
                this.buttonGpsInfo.setCompoundDrawablesWithIntrinsicBounds(0, z2 ? R.drawable.gps_on : R.drawable.gps_inaccurate, 0, 0);
            } else {
                this.buttonGpsInfo.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.gps_off, 0, 0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChatOrStatusesIcon(boolean z) {
        if (Operations.getInstance().getCurrentUser() == null || !isAdded()) {
            return;
        }
        if (!this.carMode) {
            if (new DatabaseAdapter(getActivity()).isUnreadChatMessage(Operations.getInstance().getCurrentUser().getBsisOuId())) {
                this.buttonChatOrStatuses.setCompoundDrawablesWithIntrinsicBounds(0, z ? R.drawable.chat_message_ongoing_enabled : R.drawable.chat_message_ongoing_disabled, 0, 0);
                return;
            } else {
                this.buttonChatOrStatuses.setCompoundDrawablesWithIntrinsicBounds(0, z ? R.drawable.chat_message_enabled : R.drawable.chat_message_disabled, 0, 0);
                return;
            }
        }
        if (this.hasGaleryAddPermisssion) {
            return;
        }
        if (new DatabaseAdapter(getActivity()).isUnreadChatMessage(Operations.getInstance().getCurrentUser().getBsisOuId())) {
            this.buttonPictureOrNotesOrChat.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.chat_message_ongoing, 0, 0);
        } else {
            this.buttonPictureOrNotesOrChat.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.chat_message, 0, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkOngoingAlarm() {
        Timer timer = this.checkOngoingAlarmTimer;
        if (timer != null) {
            timer.cancel();
            this.checkOngoingAlarmTimer = null;
        }
        if (isAdded()) {
            if (Operations.getInstance().getCurrentUser() != null && new DatabaseAdapter(getActivity()).isOngoingAlarm(Operations.getInstance().getCurrentUser().getBsisOuId())) {
                this.buttonAlarms.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.alarm_ongoing, 0, 0);
                Timer timer2 = new Timer();
                this.checkOngoingAlarmTimer = timer2;
                timer2.schedule(new TimerTask() { // from class: pl.net.abakus.eremiza.MainMenuFragment.2
                    @Override // java.util.TimerTask, java.lang.Runnable
                    public void run() {
                        MainMenuFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainMenuFragment.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                MainMenuFragment.this.checkOngoingAlarm();
                            }
                        });
                    }
                }, 60000L);
                return;
            }
            this.buttonAlarms.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.alarm, 0, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkChatNotificationsEnabled() {
        if (Build.VERSION.SDK_INT < 26) {
            return true;
        }
        NotificationChannel notificationChannel = this.notificationManager.getNotificationChannel(Constants.CHAT_MESSAGE_NOTIFICATION_CHANNEL);
        if (notificationChannel == null) {
            Utils.checkNotificationChannels(this.notificationManager);
            notificationChannel = this.notificationManager.getNotificationChannel(Constants.CHAT_MESSAGE_NOTIFICATION_CHANNEL);
        }
        return (notificationChannel == null || notificationChannel.getImportance() == 0) ? false : true;
    }

    private void sendMediaWithQuestion() {
        if (!staticImageFile.exists() || !staticImageFile.canRead() || staticImageFile.length() == 0) {
            Utils.log("Error: Empty media file! " + staticImageFile.toString());
            Toast.makeText(getActivity(), "Błąd odczytu obrazu!", 1).show();
            return;
        }
        if (this.prefs.getBoolean(getString(R.string.ENABLE_SHOW_MEDIA_IN_KM_KP_SETTING), false)) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(10, -2);
            final List<Alarm> alarmList = new DatabaseAdapter(getActivity()).getAlarmList(Operations.getInstance().getCurrentUser().getBsisOuId(), calendar.getTime());
            if (alarmList.size() > 0) {
                ArrayList arrayList = new ArrayList();
                arrayList.add("Nie wiąż z alarmem");
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                for (Alarm alarm : alarmList) {
                    arrayList.add(simpleDateFormat.format(alarm.getAquired()) + (!Utils.isStringNullOrEmpty(alarm.getAddress()) ? ", " + alarm.getAddress() : ""));
                }
                final Encapsulator encapsulator = new Encapsulator();
                this.dialog = new AlertDialog.Builder(getActivity()).setTitle("Czy udostępnić zdjęcie dla TGB i powiązać je z alarmem?").setSingleChoiceItems((CharSequence[]) arrayList.toArray(new CharSequence[0]), 0, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.5
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (i <= 0) {
                            encapsulator.setObject(null);
                        } else {
                            encapsulator.setObject((Alarm) alarmList.get(i - 1));
                        }
                    }
                }).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (MainMenuFragment.staticImageFile != null) {
                            Operations.getInstance().sendMedia(MainMenuFragment.staticImageFile.getAbsolutePath(), Constants.CONTENT_TYPE_IMAGE, encapsulator.getObject() != null ? ((Alarm) encapsulator.getObject()).getId() : null, true);
                            File unused = MainMenuFragment.staticImageFile = null;
                        }
                    }
                }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (MainMenuFragment.staticImageFile != null) {
                            Operations.getInstance().sendMedia(MainMenuFragment.staticImageFile.getAbsolutePath(), Constants.CONTENT_TYPE_IMAGE, null, false);
                            File unused = MainMenuFragment.staticImageFile = null;
                        }
                    }
                }).show();
                return;
            }
            this.dialog = new AlertDialog.Builder(getActivity()).setTitle("Wysyłanie obrazu").setMessage("Czy udostępnić zdjęcie dla TGB?").setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (MainMenuFragment.staticImageFile != null) {
                        Operations.getInstance().sendMedia(MainMenuFragment.staticImageFile.getAbsolutePath(), Constants.CONTENT_TYPE_IMAGE, null, true);
                        File unused = MainMenuFragment.staticImageFile = null;
                    }
                }
            }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.6
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (MainMenuFragment.staticImageFile != null) {
                        Operations.getInstance().sendMedia(MainMenuFragment.staticImageFile.getAbsolutePath(), Constants.CONTENT_TYPE_IMAGE, null, false);
                        File unused = MainMenuFragment.staticImageFile = null;
                    }
                }
            }).show();
            return;
        }
        if (staticImageFile != null) {
            Operations.getInstance().sendMedia(staticImageFile.getAbsolutePath(), Constants.CONTENT_TYPE_IMAGE, null, false);
            staticImageFile = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimationPopOut() {
        Animation animationLoadAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.progress);
        animationLoadAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.8
            private long tapStart;

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                this.tapStart = System.currentTimeMillis();
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                if (this.tapStart + animation.getDuration() <= System.currentTimeMillis()) {
                    MainMenuFragment.this.buttonProgressBar.setVisibility(4);
                    MainMenuFragment.this.alarmManager.sendAlarm(true, AlarmKind.MOBILE, (String) null);
                } else if (MainMenuFragment.this.activityCallbacks != null) {
                    PositionHolder positionHolder = (PositionHolder) MainMenuFragment.this.buttonAlarms.getTag();
                    MainMenuFragment.this.activityCallbacks.onNavigationDrawerItemSelected(positionHolder.getPosition(), true, positionHolder.getUserOption());
                }
            }
        });
        this.buttonProgressBar.setVisibility(0);
        this.buttonProgressBar.startAnimation(animationLoadAnimation);
    }

    private class ButtonShowFragmentOnClickListener implements View.OnClickListener {
        private ButtonShowFragmentOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PositionHolder positionHolder = (PositionHolder) view.getTag();
            MainMenuFragment.this.activityCallbacks.onNavigationDrawerItemSelected(positionHolder.getPosition(), true, positionHolder.getUserOption());
        }
    }

    private class ButtonAlarmsOnTouchListener implements View.OnTouchListener {
        private ButtonAlarmsOnTouchListener() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if (action == 0) {
                MainMenuFragment.this.startAnimationPopOut();
                return false;
            }
            if (action != 1 && action != 3) {
                return false;
            }
            MainMenuFragment.this.buttonProgressBar.clearAnimation();
            MainMenuFragment.this.buttonProgressBar.setVisibility(4);
            return false;
        }
    }

    private class ButtonGpsInfoOnLongClickListener implements View.OnLongClickListener {
        private ButtonGpsInfoOnLongClickListener() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (MainMenuFragment.this.carMode || !MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.LOCALIZE_SETTING), true)) {
                return false;
            }
            int locationReportingState = Operations.getInstance().getLocationReportingState();
            int i = (MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.STANDBY_POSITION_REPORTING_SETTING), false) && locationReportingState == 0) ? 2 : (locationReportingState == 1 || locationReportingState == 3) ? 0 : 1;
            Operations.getInstance().setLocationReporting(i, 0, 0);
            MainMenuFragment.this.setLocationReportingIcon(Operations.getInstance().getCurrentLocation(), i);
            if (MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.AUTO_SAVE_GPX_SETTING), false)) {
                if (i == 1) {
                    if (MainMenuFragment.this.locationManager.isProviderEnabled("gps")) {
                        Operations.getInstance().startGpxRecording(false);
                    } else {
                        Utils.showDialogGpsDisabled(MainMenuFragment.this, Constants.GPS_ENABLE_FOR_GPX_REQUEST_CODE);
                    }
                } else {
                    Operations.getInstance().stopGpxRecording(false);
                }
            }
            return true;
        }
    }

    private class ButtonChatOrStatusesOnLongClickListener implements View.OnLongClickListener {
        private ButtonChatOrStatusesOnLongClickListener() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (MainMenuFragment.this.carMode) {
                return false;
            }
            if (MainMenuFragment.this.checkChatNotificationsEnabled()) {
                boolean z = !MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.SHOW_CHAT_NOTIFICATIONS_SETTING), true);
                MainMenuFragment.this.prefs.edit().putBoolean(MainMenuFragment.this.getString(R.string.SHOW_CHAT_NOTIFICATIONS_SETTING), z).commit();
                MainMenuFragment.this.setChatOrStatusesIcon(z);
            } else {
                MainMenuFragment.this.setChatOrStatusesIcon(false);
            }
            return true;
        }
    }

    private class ButtonTakePictureOnClickListener implements View.OnClickListener {
        private ButtonTakePictureOnClickListener() {
        }

        /* JADX WARN: Type inference fix 'apply assigned field type' failed
        java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
        	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:593)
        	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
        	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
         */
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Uri uriForFile;
            if (Operations.getInstance().isFileDbConfigured()) {
                if (MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.ENABLE_FILE_UPLOAD_SETTING), false)) {
                    MainMenuFragment.this.dialog = new AlertDialog.Builder(MainMenuFragment.this.getActivity()).setTitle("Wysyłanie obrazu").setMessage("Proszę o wybór opcji:").setPositiveButton("Aparat", new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.ButtonTakePictureOnClickListener.2
                        /* JADX WARN: Type inference fix 'apply assigned field type' failed
                        java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
                        	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:593)
                        	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
                        	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
                        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
                        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
                        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
                        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
                         */
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Uri uriForFile2;
                            Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
                            intent.addFlags(1);
                            intent.addFlags(2);
                            File unused = MainMenuFragment.staticImageFile = new File(Utils.getNewImagePath());
                            if (MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.AUTO_SAVE_PICTURE_SETTING), false)) {
                                if (Build.VERSION.SDK_INT < 29) {
                                    File unused2 = MainMenuFragment.staticImageSavedFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), Utils.getNewImageName());
                                    uriForFile2 = FileProvider.getUriForFile(MainMenuFragment.this.getActivity(), "pl.net.abakus.eremiza.provider", MainMenuFragment.staticImageSavedFile);
                                } else {
                                    ContentResolver contentResolver = MainMenuFragment.this.getActivity().getContentResolver();
                                    ContentValues contentValues = new ContentValues();
                                    contentValues.put("_display_name", Utils.getNewImageName());
                                    contentValues.put("mime_type", "image/jpg");
                                    contentValues.put("relative_path", Environment.DIRECTORY_PICTURES);
                                    uriForFile2 = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                                    File unused3 = MainMenuFragment.staticImageSavedFile = new File(Utils.getRealPathFromURI(uriForFile2, MainMenuFragment.this.getActivity()));
                                }
                                intent.putExtra("output", uriForFile2);
                            } else {
                                intent.putExtra("output", FileProvider.getUriForFile(MainMenuFragment.this.getActivity(), "pl.net.abakus.eremiza.provider", MainMenuFragment.staticImageFile));
                            }
                            MainMenuFragment.this.startActivityForResult(intent, 100);
                        }
                    }).setNegativeButton("Album", new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainMenuFragment.ButtonTakePictureOnClickListener.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Intent intent = new Intent("android.intent.action.GET_CONTENT");
                            intent.setType("image/*");
                            File unused = MainMenuFragment.staticImageFile = new File(Utils.getNewImagePath());
                            MainMenuFragment.this.startActivityForResult(Intent.createChooser(intent, "Wybierz obraz"), 101);
                        }
                    }).show();
                    return;
                }
                Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
                intent.addFlags(1);
                intent.addFlags(2);
                File unused = MainMenuFragment.staticImageFile = new File(Utils.getNewImagePath());
                if (MainMenuFragment.this.prefs.getBoolean(MainMenuFragment.this.getString(R.string.AUTO_SAVE_PICTURE_SETTING), false)) {
                    if (Build.VERSION.SDK_INT < 29) {
                        File unused2 = MainMenuFragment.staticImageSavedFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), Utils.getNewImageName());
                        uriForFile = FileProvider.getUriForFile(MainMenuFragment.this.getActivity(), "pl.net.abakus.eremiza.provider", MainMenuFragment.staticImageSavedFile);
                    } else {
                        ContentResolver contentResolver = MainMenuFragment.this.getActivity().getContentResolver();
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("_display_name", Utils.getNewImageName());
                        contentValues.put("mime_type", "image/jpg");
                        contentValues.put("relative_path", Environment.DIRECTORY_PICTURES);
                        uriForFile = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                        File unused3 = MainMenuFragment.staticImageSavedFile = new File(Utils.getRealPathFromURI(uriForFile, MainMenuFragment.this.getActivity()));
                    }
                    intent.putExtra("output", uriForFile);
                } else {
                    intent.putExtra("output", FileProvider.getUriForFile(MainMenuFragment.this.getActivity(), "pl.net.abakus.eremiza.provider", MainMenuFragment.staticImageFile));
                }
                MainMenuFragment.this.startActivityForResult(intent, 100);
                return;
            }
            Toast.makeText(MainMenuFragment.this.getActivity(), "Dostęp do serwera multimediów dla jednostki zostanie wkrótce aktywowany", 1).show();
        }
    }

    private class PositionHolder {
        private int position;
        private Integer userOption;

        public PositionHolder(MainMenuFragment mainMenuFragment, int i) {
            this(i, null);
        }

        public PositionHolder(int i, Integer num) {
            this.position = MainMenuFragment.this.activityCallbacks.onGetFragmentPosition(i);
            this.userOption = num;
        }

        public int getPosition() {
            return this.position;
        }

        public Integer getUserOption() {
            return this.userOption;
        }
    }
}
