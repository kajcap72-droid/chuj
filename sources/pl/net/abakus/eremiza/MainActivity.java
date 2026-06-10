package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.codebutchery.androidgpx.data.GPXDocument;
import com.codebutchery.androidgpx.xml.GpxParser;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.messaging.FirebaseMessaging;
import java.io.File;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import pl.net.abakus.eremiza.AlarmsFragment;
import pl.net.abakus.eremiza.ChatMessagesFragment;
import pl.net.abakus.eremiza.GpsInfoFragment;
import pl.net.abakus.eremiza.MainActivity;
import pl.net.abakus.eremiza.NavigationDrawerFragment;
import pl.net.abakus.eremiza.NotesFragment;
import pl.net.abakus.eremiza.NotificationsFragment;
import pl.net.abakus.eremiza.events.ConnectionStateChangedEventObject;
import pl.net.abakus.eremiza.events.ExceptionEventObject;
import pl.net.abakus.eremiza.events.GpxRecordingChangedEventObject;
import pl.net.abakus.eremiza.events.IConnectionStateChangedListener;
import pl.net.abakus.eremiza.events.IExceptionOccuredListener;
import pl.net.abakus.eremiza.events.IGpxRecordingChangedListener;
import pl.net.abakus.eremiza.events.IShowTextListener;
import pl.net.abakus.eremiza.events.ShowTextEventObject;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.HttpFileUploadResponse;
import pl.net.abakus.eremiza.framework.InsetManager;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.BaseUser;
import pl.net.abakus.eremiza.model.ChatMessage;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.service.TerminalService;

/* JADX INFO: loaded from: classes2.dex */
public class MainActivity extends AppCompatActivity implements NavigationDrawerFragment.NavigationDrawerCallbacks, AlarmsFragment.AlarmCallbacks, NotesFragment.NotesCallbacks, ChatMessagesFragment.ChatMessageCallbacks, GpsInfoFragment.GpsInfoCallbacks, NotificationsFragment.NotificationsCallbacks, HttpFileUploadResponse, ActivityCompat.OnRequestPermissionsResultCallback {
    private static final int BATTERY_REQUEST = 3;
    private static final int OVERLAY_REQUEST = 1;
    private static final int PERMISSION_REQUEST = 2;
    private boolean carMode;
    private float currentGpxDistance;
    private AlertDialog dialog;
    private MenuItem gpxRecordingMenuItem;
    private Handler handler;
    private NavigationDrawerFragment navigationDrawer;
    private Intent pendingIntent;
    private PowerManager powerManager;
    private SharedPreferences prefs;
    private IExceptionOccuredListener exceptionOccuredListener = new IExceptionOccuredListener() { // from class: pl.net.abakus.eremiza.MainActivity.13
        @Override // pl.net.abakus.eremiza.events.IExceptionOccuredListener
        public void onExceptionOccured(final ExceptionEventObject exceptionEventObject) {
            MainActivity.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainActivity.13.1
                @Override // java.lang.Runnable
                public void run() {
                    if ((exceptionEventObject.getException() instanceof NetworkException) && ((NetworkException) exceptionEventObject.getException()).getStatusCode() == 401) {
                        if (Operations.getInstance().getCurrentUser() != null) {
                            Utils.log("Nastąpiło automatyczne wylogowanie użytkownika z powodu błędu autoryzacji!");
                            Operations.getInstance().logout(true, null);
                            Toast.makeText(MainActivity.this, "Brak autoryzacji!\nUżytkownik został wylogowany", 1).show();
                            return;
                        }
                        return;
                    }
                    if ((exceptionEventObject.getException() instanceof NetworkException) && ((NetworkException) exceptionEventObject.getException()).getStatusCode() == 409) {
                        Toast.makeText(MainActivity.this, "Brak uprawnień!\n\nZostały zmienione ustawienia konta zalogowanego użytkownika!\nProszę się przelogować...", 1).show();
                        User currentUser = Operations.getInstance().getCurrentUser();
                        if (currentUser == null || !currentUser.getOrgAdmin()) {
                            return;
                        }
                        currentUser.setOrgAdmin(false);
                        new DatabaseAdapter(MainActivity.this).saveUser(currentUser);
                        MainActivity.this.invalidateOptionsMenu();
                        return;
                    }
                    if ((exceptionEventObject.getException() instanceof NetworkException) && ((NetworkException) exceptionEventObject.getException()).getStatusCode() == 403) {
                        Toast.makeText(MainActivity.this, "Brak uprawnień!\n\nZostały zmienione ustawienia konta zalogowanego użytkownika!\nProszę się przelogować...", 1).show();
                    } else if ((exceptionEventObject.getException() instanceof NetworkException) && ((NetworkException) exceptionEventObject.getException()).getStatusCode() == 412) {
                        Toast.makeText(MainActivity.this, "Błąd! Proszę ustawić poprawną datę i godzinę oraz strefę czasową!", 1).show();
                    } else {
                        Toast.makeText(MainActivity.this, exceptionEventObject.getCustomMessage() + exceptionEventObject.getException().toString(), 1).show();
                    }
                }
            });
        }
    };
    private IShowTextListener showTextListener = new IShowTextListener() { // from class: pl.net.abakus.eremiza.MainActivity.14
        @Override // pl.net.abakus.eremiza.events.IShowTextListener
        public void onShowText(final ShowTextEventObject showTextEventObject) {
            MainActivity.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainActivity.14.1
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(MainActivity.this, showTextEventObject.getTextToShow(), 0).show();
                }
            });
        }
    };
    private IConnectionStateChangedListener connectionStateChangedListener = new IConnectionStateChangedListener() { // from class: pl.net.abakus.eremiza.MainActivity.15
        @Override // pl.net.abakus.eremiza.events.IConnectionStateChangedListener
        public void onConnectionStateChanged(ConnectionStateChangedEventObject connectionStateChangedEventObject) {
            MainActivity.this.invalidateOptionsMenu();
        }
    };
    public IGpxRecordingChangedListener gpxRecordingChangedListener = new IGpxRecordingChangedListener() { // from class: pl.net.abakus.eremiza.MainActivity.16
        @Override // pl.net.abakus.eremiza.events.IGpxRecordingChangedListener
        public void onGpxTrackPointAdded(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
            if (gpxRecordingChangedEventObject.getDistance() != null) {
                MainActivity.this.currentGpxDistance = gpxRecordingChangedEventObject.getDistance().floatValue();
            }
            if (MainActivity.this.gpxRecordingMenuItem != null) {
                MainActivity.this.showGpxDistance();
            }
        }

        @Override // pl.net.abakus.eremiza.events.IGpxRecordingChangedListener
        public void onGpxRecordingStateChanged(GpxRecordingChangedEventObject gpxRecordingChangedEventObject) {
            if (gpxRecordingChangedEventObject.getDistance() != null) {
                MainActivity.this.currentGpxDistance = gpxRecordingChangedEventObject.getDistance().floatValue();
            }
            if (MainActivity.this.gpxRecordingMenuItem != null) {
                MainActivity.this.gpxRecordingMenuItem.setVisible(gpxRecordingChangedEventObject.getRecordingState() == 1);
                MainActivity.this.showGpxDistance();
            }
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        setVolumeControlStream(4);
        this.handler = new Handler();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this);
        this.powerManager = (PowerManager) getApplicationContext().getSystemService("power");
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        boolean z = false;
        if (Operations.getInstance().getCurrentUser() == null) {
            Utils.log("Nastąpiło automatyczne wylogowanie użytkownika z powodu wyłączenia interfejsu!");
            Operations.getInstance().setUp(this, null, false);
            Operations.getInstance().logout(null, getIntent());
            finish();
        } else if (!Operations.getInstance().isStarted()) {
            boolean zIsRunning = TerminalService.isRunning();
            Operations.getInstance().start((Activity) this);
            if (!zIsRunning) {
                onSynchronizeTask();
            }
        } else {
            Operations.getInstance().setMainActivity(this);
        }
        Operations.getInstance().addExceptionOccuredListener(this.exceptionOccuredListener);
        Operations.getInstance().addShowTextListener(this.showTextListener);
        Operations.getInstance().addConnectionStateChangedListener(this.connectionStateChangedListener);
        Operations.getInstance().addGpxRecordingChangedListener(this.gpxRecordingChangedListener);
        NavigationDrawerFragment navigationDrawerFragment = (NavigationDrawerFragment) getFragmentManager().findFragmentById(R.id.navigationDrawer);
        this.navigationDrawer = navigationDrawerFragment;
        navigationDrawerFragment.setUp(R.id.navigationDrawer, toolbar, (DrawerLayout) findViewById(R.id.drawerLayout));
        getFragmentManager().addOnBackStackChangedListener(new FragmentManager.OnBackStackChangedListener() { // from class: pl.net.abakus.eremiza.MainActivity.1
            @Override // android.app.FragmentManager.OnBackStackChangedListener
            public void onBackStackChanged() {
                MainActivity.this.syncBackStackWithDrawer(false);
            }
        });
        syncBackStackWithDrawer(true);
        this.pendingIntent = getIntent();
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE) {
            z = true;
        }
        this.carMode = z;
        if (z) {
            getWindow().addFlags(128);
        } else {
            getWindow().clearFlags(128);
        }
        if (Build.VERSION.SDK_INT >= 35) {
            InsetManager.handleInsets(findViewById(R.id.appBar), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.PADDING, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE);
            InsetManager.handleInsets(findViewById(R.id.drawerLayout), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.MARGIN, true);
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.pendingIntent = intent;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        if (Operations.getInstance().getCurrentUser() == null && !isFinishing()) {
            Utils.log("Nastąpiło automatyczne wylogowanie użytkownika z powodu wyłączenia interfejsu!");
            Operations.getInstance().setUp(this, null, false);
            Operations.getInstance().logout(null, getIntent());
            finish();
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && this.prefs.getBoolean(getString(R.string.CHECK_OVERLAY_PERMISSION_SETTING), true)) {
            this.prefs.edit().putBoolean(getString(R.string.CHECK_OVERLAY_PERMISSION_SETTING), false).commit();
            onCheckPermissions(true);
        } else {
            onCheckPermissions(false);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Operations.getInstance().dismissStatusButton();
        if (Operations.getInstance().getCurrentUser() == null && !isFinishing()) {
            Utils.log("Nastąpiło automatyczne wylogowanie użytkownika z powodu wyłączenia interfejsu!");
            Operations.getInstance().setUp(this, null, false);
            Operations.getInstance().logout(null, getIntent());
            finish();
        } else {
            Intent intent = this.pendingIntent;
            Integer numValueOf = Integer.valueOf(intent != null ? intent.getIntExtra(Constants.USER_OPTION_ARGS, Integer.MIN_VALUE) : Integer.MIN_VALUE);
            Intent intent2 = this.pendingIntent;
            final Integer numValueOf2 = Integer.valueOf(intent2 != null ? intent2.getIntExtra(Constants.USER_SUB_OPTION_ARGS, Integer.MIN_VALUE) : Integer.MIN_VALUE);
            if (numValueOf.intValue() == 3) {
                Alarm alarm = (Alarm) this.pendingIntent.getParcelableExtra("alarm");
                if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                    numValueOf2 = null;
                }
                onShowAlarm(alarm, numValueOf2);
            } else if (numValueOf.intValue() == 2) {
                Note note = (Note) this.pendingIntent.getParcelableExtra(Constants.NOTE_INTENT);
                if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                    numValueOf2 = null;
                }
                onShowNote(note, numValueOf2);
            } else if (numValueOf.intValue() == 4) {
                ChatMessage chatMessage = (ChatMessage) this.pendingIntent.getParcelableExtra("chat_message");
                if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                    numValueOf2 = null;
                }
                onShowChatMessage(chatMessage, numValueOf2);
            } else if (numValueOf.intValue() == 1) {
                final Alarm alarm2 = (Alarm) this.pendingIntent.getParcelableExtra("alarm");
                if (alarm2.getLocAccuracy() == LocationAccuracy.LOCALITY || alarm2.getLocAccuracy() == LocationAccuracy.STREET || alarm2.getLocAccuracy() == LocationAccuracy.NEAREST_ADDRESS_POINT) {
                    this.dialog = new AlertDialog.Builder(this).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + alarm2.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            MainActivity.this.onShowMapFragment(alarm2, numValueOf2.intValue() == Integer.MIN_VALUE ? null : numValueOf2);
                        }
                    }).show();
                } else {
                    if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                        numValueOf2 = null;
                    }
                    onShowMapFragment(alarm2, numValueOf2);
                }
            } else if (numValueOf.intValue() == 5) {
                BaseUser baseUser = (BaseUser) this.pendingIntent.getParcelableExtra(Constants.NEW_USER_INTENT);
                if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                    numValueOf2 = null;
                }
                onShowNewUser(baseUser, numValueOf2);
            } else if (numValueOf.intValue() == 6) {
                Alarm alarm3 = (Alarm) this.pendingIntent.getParcelableExtra(Constants.NOTIFICATION_INTENT);
                if (numValueOf2.intValue() == Integer.MIN_VALUE) {
                    numValueOf2 = null;
                }
                onShowNotification(alarm3, numValueOf2);
            }
            setTitle(Operations.getInstance().getCurrentUser() != null ? Operations.getInstance().getCurrentUser().getBsisName() : getString(R.string.app_name));
        }
        Intent intent3 = this.pendingIntent;
        if (intent3 != null) {
            intent3.removeExtra(Constants.USER_OPTION_ARGS);
            this.pendingIntent.removeExtra(Constants.USER_SUB_OPTION_ARGS);
            this.pendingIntent = null;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i == 1 && !Utils.canDrawOverlays(this)) {
            this.prefs.edit().putBoolean(getString(R.string.SHOW_ALARM_DIALOG_SETTING), false).commit();
        } else {
            if (i == 3) {
                if (i2 != -1) {
                    this.prefs.edit().putBoolean(getString(R.string.CHECK_BATTERY_OPTIMISATION_SETTING), false).commit();
                }
                onCheckPermissions(false);
                return;
            }
            super.onActivityResult(i, i2, intent);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        Operations.getInstance().removeExceptionOccuredListener(this.exceptionOccuredListener);
        Operations.getInstance().removeShowTextListener(this.showTextListener);
        Operations.getInstance().removeConnectionStateChangedListener(this.connectionStateChangedListener);
        Operations.getInstance().removeGpxRecordingChangedListener(this.gpxRecordingChangedListener);
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroy();
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onCheckPermissions(boolean z) {
        String str;
        if ((this.carMode || this.prefs.getBoolean(getString(R.string.SHOW_ALARM_DIALOG_SETTING), true)) && (z || !Utils.canDrawOverlays(this))) {
            AlertDialog.Builder neutralButton = new AlertDialog.Builder(this).setIcon(R.drawable.marker_alarm_small).setCancelable(false).setTitle("Brak uprawnień").setMessage(this.carMode ? "Aby funkcja powrotu z nawigacji działała prawidłowo należy zezwolić aplikacji na wyświetlanie nad innymi aplikacjami!" : "Aby funkcja wyskakującego okienka alarmu działała prawidłowo należy zezwolić aplikacji na wyświetlanie nad innymi aplikacjami!").setNeutralButton(R.string.title_section_settings, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.startActivityForResult(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + MainActivity.this.getPackageName())), 1);
                }
            });
            if (this.carMode) {
                neutralButton.setNegativeButton(R.string.action_close, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        MainActivity.this.onCloseApplication();
                    }
                });
            } else {
                neutralButton.setNegativeButton(R.string.refuse, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.5
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        MainActivity.this.prefs.edit().putBoolean(MainActivity.this.getString(R.string.SHOW_ALARM_DIALOG_SETTING), false).commit();
                        MainActivity.this.onCheckPermissions(false);
                    }
                });
            }
            AlertDialog alertDialog = this.dialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.dialog.dismiss();
            }
            this.dialog = neutralButton.show();
            return;
        }
        if (this.prefs.getBoolean(getString(R.string.CHECK_BATTERY_OPTIMISATION_SETTING), true) && !this.powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
            Intent intent = new Intent();
            intent.setAction("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 3);
            return;
        }
        ArrayList arrayList = new ArrayList();
        if (this.prefs.getBoolean(getString(R.string.LOCALIZE_SETTING), true) && ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") != 0) {
            arrayList.add("android.permission.ACCESS_COARSE_LOCATION");
        }
        if (this.prefs.getBoolean(getString(R.string.LOCALIZE_SETTING), true) && ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") != 0) {
            arrayList.add("android.permission.ACCESS_FINE_LOCATION");
        }
        if (this.prefs.getBoolean(getString(R.string.ALARM_PHONE_AUTO_START_SETTING), true) && ContextCompat.checkSelfPermission(this, "android.permission.READ_PHONE_STATE") != 0) {
            arrayList.add("android.permission.READ_PHONE_STATE");
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") != 0) {
            arrayList.add("android.permission.POST_NOTIFICATIONS");
        }
        if (Build.VERSION.SDK_INT >= 33) {
            str = "android.permission.READ_MEDIA_IMAGES";
        } else if (Build.VERSION.SDK_INT >= 29) {
            str = "android.permission.READ_EXTERNAL_STORAGE";
        } else {
            str = "android.permission.WRITE_EXTERNAL_STORAGE";
        }
        if (ContextCompat.checkSelfPermission(this, str) != 0) {
            arrayList.add(str);
        }
        if (arrayList.size() > 0) {
            ActivityCompat.requestPermissions(this, (String[]) arrayList.toArray(new String[0]), 2);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i == 2) {
            for (int i2 = 0; i2 < strArr.length; i2++) {
                if ("android.permission.ACCESS_FINE_LOCATION".equals(strArr[i2]) && iArr[i2] != 0) {
                    if (!this.carMode) {
                        this.prefs.edit().putBoolean(getString(R.string.LOCALIZE_SETTING), false).commit();
                        Operations.getInstance().setCurrentLocation(null);
                        Toast.makeText(this, "Brak dostępu do dokładnej lokalizacji!\nLokalizacja zostanie wyłączona.", 1).show();
                    } else {
                        AlertDialog alertDialog = this.dialog;
                        if (alertDialog != null && alertDialog.isShowing()) {
                            this.dialog.dismiss();
                        }
                        this.dialog = new AlertDialog.Builder(this).setIcon(R.drawable.marker_alarm_small).setCancelable(false).setTitle("Brak uprawnień").setMessage("Aplikacja wymaga uprawnienia do dokładnej lokalizacji!").setNeutralButton(R.string.title_section_settings, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.7
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface, int i3) {
                                MainActivity.this.startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + MainActivity.this.getPackageName())));
                            }
                        }).setNegativeButton(R.string.action_close, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.6
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface, int i3) {
                                MainActivity.this.onCloseApplication();
                            }
                        }).show();
                    }
                } else if ("android.permission.READ_PHONE_STATE".equals(strArr[i2]) && iArr[i2] != 0) {
                    this.prefs.edit().putBoolean(getString(R.string.ALARM_PHONE_AUTO_START_SETTING), false).commit();
                } else if (("android.permission.READ_MEDIA_IMAGES".equals(strArr[i2]) || "android.permission.READ_EXTERNAL_STORAGE".equals(strArr[i2]) || "android.permission.WRITE_EXTERNAL_STORAGE".equals(strArr[i2])) && iArr[i2] != 0) {
                    AlertDialog alertDialog2 = this.dialog;
                    if (alertDialog2 != null && alertDialog2.isShowing()) {
                        this.dialog.dismiss();
                    }
                    this.dialog = new AlertDialog.Builder(this).setIcon(R.drawable.marker_alarm_small).setCancelable(false).setTitle("Brak uprawnień").setMessage("Aplikacja wymaga uprawnienia do karty pamięci!").setNeutralButton(R.string.title_section_settings, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.9
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i3) {
                            MainActivity.this.startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + MainActivity.this.getPackageName())));
                        }
                    }).setNegativeButton(R.string.action_close, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.MainActivity.8
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i3) {
                            MainActivity.this.onCloseApplication();
                        }
                    }).show();
                }
            }
            return;
        }
        super.onRequestPermissionsResult(i, strArr, iArr);
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public int onGetFragmentPosition(int i) {
        return this.navigationDrawer.getContainer().getFragmentPosition(getString(i));
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onNavigationDrawerItemSelected(int i, boolean z, Integer num) {
        String name = this.navigationDrawer.getContainer().getName(i);
        Fragment fragment = this.navigationDrawer.getContainer().getFragment(i);
        if (fragment.getArguments() != null) {
            fragment.getArguments().clear();
            if (num != null) {
                fragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
        }
        FragmentTransaction fragmentTransactionReplace = getFragmentManager().beginTransaction().replace(R.id.container, fragment, name);
        if (z) {
            fragmentTransactionReplace.addToBackStack(name).commit();
        } else {
            fragmentTransactionReplace.commit();
        }
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onShowAboutDialog() {
        this.dialog = Utils.showDialogAbout(this, this);
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onCloseApplication() {
        Operations.getInstance().close(true);
        stopService(new Intent(this, (Class<?>) TerminalService.class));
        finish();
    }

    @Override // pl.net.abakus.eremiza.AlarmsFragment.AlarmCallbacks, pl.net.abakus.eremiza.NotificationsFragment.NotificationsCallbacks
    public void onShowMapFragment(Alarm alarm, Integer num) {
        String string = getString(R.string.title_section_map);
        Fragment fragment = this.navigationDrawer.getContainer().getFragment(string);
        if (fragment.getArguments() != null) {
            fragment.getArguments().clear();
            if (num != null) {
                fragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
            if (alarm != null) {
                fragment.getArguments().putParcelable("alarm", alarm);
            }
        }
        getFragmentManager().beginTransaction().replace(R.id.container, fragment, string).addToBackStack(string).commit();
    }

    @Override // pl.net.abakus.eremiza.GpsInfoFragment.GpsInfoCallbacks
    public void onShowMapFragment(File file, final Integer num) {
        if (file != null) {
            try {
                new GpxParser(new FileInputStream(file), new GpxParser.GpxParserListener() { // from class: pl.net.abakus.eremiza.MainActivity.10
                    @Override // com.codebutchery.androidgpx.xml.GpxParser.GpxParserListener
                    public void onGpxParseStarted() {
                    }

                    @Override // com.codebutchery.androidgpx.xml.GpxParser.GpxParserListener
                    public void onGpxParseError(String str, String str2, int i, int i2) {
                        Utils.log("Błąd przetwarzania trasy GPX: " + str2);
                        Toast.makeText(MainActivity.this, "Błąd przetwarzania trasy GPX", 1).show();
                    }

                    @Override // com.codebutchery.androidgpx.xml.GpxParser.GpxParserListener
                    public void onGpxParseCompleted(GPXDocument gPXDocument) {
                        String string = MainActivity.this.getString(R.string.title_section_map);
                        Fragment fragment = MainActivity.this.navigationDrawer.getContainer().getFragment(string);
                        if (fragment.getArguments() != null) {
                            fragment.getArguments().clear();
                            if (num != null) {
                                fragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
                            }
                            fragment.getArguments().putParcelableArrayList("gpx", Utils.convertGpxDocument(gPXDocument));
                        }
                        MainActivity.this.getFragmentManager().beginTransaction().replace(R.id.container, fragment, string).addToBackStack(string).commit();
                    }
                }, null).parse();
            } catch (Exception e) {
                Utils.log(e, "Błąd przetwarzania trasy GPX: ");
                Toast.makeText(this, "Błąd przetwarzania trasy GPX", 1).show();
            }
        }
    }

    @Override // pl.net.abakus.eremiza.AlarmsFragment.AlarmCallbacks
    public void onShowAlarm(Alarm alarm, Integer num) {
        String string = getString(R.string.title_section_alarms);
        AlarmsFragment alarmsFragment = (AlarmsFragment) this.navigationDrawer.getContainer().getFragment(string);
        if (alarmsFragment.getArguments() != null) {
            alarmsFragment.getArguments().clear();
            if (num != null) {
                alarmsFragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
            if (alarm != null) {
                alarmsFragment.getArguments().putParcelable("alarm", alarm);
            }
        }
        if (AlarmsFragment.isShowing()) {
            alarmsFragment.loadFromArguments(alarmsFragment.getArguments());
        } else {
            getFragmentManager().beginTransaction().replace(R.id.container, alarmsFragment, string).addToBackStack(string).commit();
        }
    }

    @Override // pl.net.abakus.eremiza.NotificationsFragment.NotificationsCallbacks
    public void onShowNotification(Alarm alarm, Integer num) {
        String string = getString(R.string.title_section_notifications);
        NotificationsFragment notificationsFragment = (NotificationsFragment) this.navigationDrawer.getContainer().getFragment(string);
        if (notificationsFragment.getArguments() != null) {
            notificationsFragment.getArguments().clear();
            if (num != null) {
                notificationsFragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
            if (alarm != null) {
                notificationsFragment.getArguments().putParcelable(Constants.NOTIFICATION_INTENT, alarm);
            }
        }
        if (NotificationsFragment.isShowing()) {
            notificationsFragment.loadFromArguments(notificationsFragment.getArguments());
        } else {
            getFragmentManager().beginTransaction().replace(R.id.container, notificationsFragment, string).addToBackStack(string).commit();
        }
    }

    @Override // pl.net.abakus.eremiza.NotesFragment.NotesCallbacks
    public void onShowNote(Note note, Integer num) {
        String noteEditName = this.navigationDrawer.getContainer().getNoteEditName();
        Fragment noteEditFragment = this.navigationDrawer.getContainer().getNoteEditFragment();
        if (noteEditFragment.getArguments() != null) {
            noteEditFragment.getArguments().clear();
            if (num != null) {
                noteEditFragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
            if (note != null) {
                noteEditFragment.getArguments().putParcelable(Constants.NOTE_INTENT, note);
            }
        }
        getFragmentManager().beginTransaction().replace(R.id.container, noteEditFragment, noteEditName).addToBackStack(noteEditName).commit();
    }

    @Override // pl.net.abakus.eremiza.ChatMessagesFragment.ChatMessageCallbacks
    public void onShowChatMessage(ChatMessage chatMessage, Integer num) {
        String string = getString(R.string.title_section_chat_messages);
        ChatMessagesFragment chatMessagesFragment = (ChatMessagesFragment) this.navigationDrawer.getContainer().getFragment(string);
        if (chatMessagesFragment.getArguments() != null) {
            chatMessagesFragment.getArguments().clear();
            if (num != null) {
                chatMessagesFragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
            }
            if (chatMessage != null) {
                chatMessagesFragment.getArguments().putParcelable("chat_message", chatMessage);
            }
        }
        if (ChatMessagesFragment.isShowing()) {
            chatMessagesFragment.loadFromArguments(chatMessagesFragment.getArguments());
        } else {
            getFragmentManager().beginTransaction().replace(R.id.container, chatMessagesFragment, string).addToBackStack(string).commit();
        }
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onShowNewUser(BaseUser baseUser, Integer num) {
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getOrgAdmin()) {
            String string = getString(R.string.title_section_admin);
            AdminFragment adminFragment = (AdminFragment) this.navigationDrawer.getContainer().getFragment(string);
            if (adminFragment.getArguments() != null) {
                adminFragment.getArguments().clear();
                if (num != null) {
                    adminFragment.getArguments().putInt(Constants.USER_SUB_OPTION_ARGS, num.intValue());
                }
                if (baseUser != null) {
                    adminFragment.getArguments().putParcelable(Constants.NEW_USER_INTENT, baseUser);
                }
            }
            if (AdminFragment.isShowing()) {
                adminFragment.loadFromArguments(adminFragment.getArguments());
                return;
            } else {
                getFragmentManager().beginTransaction().replace(R.id.container, adminFragment, string).addToBackStack(string).commit();
                return;
            }
        }
        Toast.makeText(this, "Zostały zmienione ustawienia konta zalogowanego użytkownika! Proszę się przelogować...", 1).show();
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks, pl.net.abakus.eremiza.NotesFragment.NotesCallbacks
    public void onShowPreviousFragment() {
        getFragmentManager().popBackStack();
    }

    @Override // pl.net.abakus.eremiza.NavigationDrawerFragment.NavigationDrawerCallbacks
    public void onSynchronizeTask() {
        if (Connectivity.isConnected(this)) {
            ProgressDialog progressDialog = new ProgressDialog(this);
            this.dialog = progressDialog;
            progressDialog.setCancelable(false);
            this.dialog.setTitle("Aktualizacja danych");
            this.dialog.setMessage("Trwa pobieranie danych stanu urządzenia...");
            this.dialog.show();
            new SynchronizeStatusTask(this, this.prefs, this.dialog).execute(new Void[0]);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.global, menu);
        MenuItem menuItemFindItem = menu.findItem(R.id.action_gpx_recording);
        this.gpxRecordingMenuItem = menuItemFindItem;
        menuItemFindItem.setVisible(Operations.getInstance().getGpxRecordingState() == 1);
        showGpxDistance();
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_gpx_recording) {
            Toast.makeText(this, "Trwa nagrywanie trasy GPX", 0).show();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // pl.net.abakus.eremiza.framework.HttpFileUploadResponse
    public void uploadResponse(final int i, File file) {
        if (i == 200) {
            file.delete();
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainActivity.11
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(MainActivity.this, "Log błędów został przesłany poprawnie", 0).show();
                }
            });
        } else {
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.MainActivity.12
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(MainActivity.this, "UWAGA! Przesyłanie pliku logu błędów nie powiodło się (błąd: " + i + ") SPRÓBUJ PONOWNIE", 0).show();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncBackStackWithDrawer(boolean z) {
        int backStackEntryCount = getFragmentManager().getBackStackEntryCount();
        if (backStackEntryCount <= 0) {
            if (z) {
                return;
            }
            this.navigationDrawer.selectItem(0, getFragmentManager().findFragmentByTag(this.navigationDrawer.getContainer().getName(0)));
            return;
        }
        if (z) {
            for (int i = 0; i < backStackEntryCount - 1; i++) {
                this.navigationDrawer.addItem(getFragmentManager().findFragmentByTag(getFragmentManager().getBackStackEntryAt(i).getName()));
            }
        }
        FragmentManager.BackStackEntry backStackEntryAt = getFragmentManager().getBackStackEntryAt(backStackEntryCount - 1);
        this.navigationDrawer.selectItem(backStackEntryAt.getName(), getFragmentManager().findFragmentByTag(backStackEntryAt.getName()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGpxDistance() {
        TextView textView = (TextView) this.gpxRecordingMenuItem.getActionView();
        if (this.currentGpxDistance < 1000.0f) {
            textView.setText(" " + Math.round(this.currentGpxDistance) + "m ");
        } else {
            textView.setText(" " + Utils.round(this.currentGpxDistance, 1) + "km ");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    class SynchronizeStatusTask extends AsyncTask<Void, Void, Void> {
        private final WeakReference<Activity> activityWeakRef;
        private AlertDialog busyDialog;
        private SharedPreferences prefs;

        public SynchronizeStatusTask(Activity activity, SharedPreferences sharedPreferences, AlertDialog alertDialog) {
            this.prefs = sharedPreferences;
            this.busyDialog = alertDialog;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... voidArr) {
            User currentUser = Operations.getInstance().getCurrentUser();
            if (currentUser != null && currentUser.getCcOrgId() != null) {
                Operations.getInstance().synchronizeCcNotifications();
            }
            Operations.getInstance().synchronizeAlarms(true);
            Operations.getInstance().synchronizeFileDbAddress();
            Operations.getInstance().synchronizeChatMessages();
            if (currentUser == null || currentUser.getBsisKind() != BsisKind.PERSON) {
                return null;
            }
            Operations.getInstance().synchronizeNotes();
            if (!currentUser.getOrgAdmin()) {
                return null;
            }
            Operations.getInstance().synchronizeAdmin();
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void r12) {
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            User currentUser = Operations.getInstance().getCurrentUser();
            if (currentUser != null) {
                Operations.getInstance().setUp(Utils.createConfig(this.prefs, MainActivity.this.getResources(), currentUser.getLogin(), currentUser.getPasswordHash(), currentUser.getCcOrgId(), Long.valueOf(currentUser.getBsisId()), Long.valueOf(currentUser.getBsisOuId()), currentUser.getBsisKind() == BsisKind.VEHICLE, currentUser.hasPermission(Permission.SHOW_DESCRIPTION)), false);
            }
            FirebaseMessaging.getInstance().getToken().addOnSuccessListener(new OnSuccessListener() { // from class: pl.net.abakus.eremiza.MainActivity$SynchronizeStatusTask$$ExternalSyntheticLambda0
                @Override // com.google.android.gms.tasks.OnSuccessListener
                public final void onSuccess(Object obj) {
                    MainActivity.SynchronizeStatusTask.lambda$onPostExecute$0((String) obj);
                }
            });
        }

        static /* synthetic */ void lambda$onPostExecute$0(String str) {
            if (Utils.isStringNullOrEmptyOrWhitespace(str)) {
                return;
            }
            Operations.getInstance().sendFcmId(str);
        }
    }
}
