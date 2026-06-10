package pl.net.abakus.eremiza.framework;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.lang.ref.WeakReference;
import org.mapsforge.core.model.LatLong;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmManager {
    private OnAlarmResultListener alarmResultListener;
    private OnAlarmStatusResultListener alarmStatusResultListener;
    private Context context;
    private AlertDialog dialog;
    private Fragment fragment;
    private Handler handler;

    public interface OnAlarmResultListener {
        void onResult(Alarm alarm, ApiSendStatus apiSendStatus);
    }

    public interface OnAlarmStatusResultListener {
        void onResult(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus, ApiSendStatus apiSendStatus);
    }

    public AlarmManager(Fragment fragment, Handler handler) {
        this(fragment, handler, null, null);
    }

    public AlarmManager(Fragment fragment, Handler handler, OnAlarmResultListener onAlarmResultListener) {
        this(fragment, handler, onAlarmResultListener, null);
    }

    public AlarmManager(Fragment fragment, Handler handler, OnAlarmStatusResultListener onAlarmStatusResultListener) {
        this(fragment, handler, null, onAlarmStatusResultListener);
    }

    public AlarmManager(Fragment fragment, Handler handler, OnAlarmResultListener onAlarmResultListener, OnAlarmStatusResultListener onAlarmStatusResultListener) {
        this.handler = handler;
        this.fragment = fragment;
        this.context = fragment.getActivity();
        this.alarmResultListener = onAlarmResultListener;
        this.alarmStatusResultListener = onAlarmStatusResultListener;
    }

    public void showSendAlarmStatusDialog(final Alarm alarm, final AlarmNotificationStatus alarmNotificationStatus) {
        this.dialog = new AlertDialog.Builder(this.context).setTitle(R.string.confirmation).setMessage(alarmNotificationStatus == AlarmNotificationStatus.CONFIRMED ? "Czy na pewno chcesz potwierdzić udział w zdarzeniu?" : "Czy na pewno nie weźmiesz udziału w zdarzeniu?").setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                AlarmManager.this.sendAlarmStatus(alarm, alarmNotificationStatus);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    public void dismissDialog() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.dialog.dismiss();
    }

    public void sendAlarmStatus(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus) {
        ProgressDialog progressDialog = new ProgressDialog(this.context);
        this.dialog = progressDialog;
        progressDialog.setCancelable(false);
        this.dialog.setTitle("Wysyłanie");
        this.dialog.setMessage("Trwa wysyłanie statusu alarmu...");
        this.dialog.show();
        new ChangeAlarmStatusTask(this.context, this.fragment, this.dialog).execute(alarm, alarmNotificationStatus);
        Operations.getInstance().clearNotification(alarm.getId().toString(), 3);
    }

    public void sendAlarm(boolean z, AlarmKind alarmKind, String str) {
        sendAlarm(z, null, alarmKind, str);
    }

    public void sendAlarm(boolean z, LatLong latLong, String str) {
        sendAlarm(z, latLong, AlarmKind.MOBILE, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendAlarm(boolean z, final LatLong latLong, final AlarmKind alarmKind, String str) {
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.context);
        if (z && defaultSharedPreferences.getBoolean(this.context.getString(R.string.SHOW_ALARM_CONFIRMATION_SETTING), true)) {
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.context, R.style.AppTheme_Dialog);
            View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(defaultSharedPreferences.getBoolean(this.context.getString(R.string.ENABLE_ALARM_DESCRIPTION_SETTING), false) ? R.layout.dialog_yes_no_description : R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
            AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
            builder.setView(viewInflate);
            builder.setCancelable(false).setTitle(R.string.confirmation).setMessage("Czy na pewno chcesz wysłać " + (alarmKind != AlarmKind.COMBAT_TEST ? "alarm" : "test gotowości") + "?");
            this.dialog = builder.create();
            final EditText editText = (EditText) viewInflate.findViewById(R.id.editTextDescription);
            ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (AlarmManager.this.dialog.isShowing()) {
                        AlarmManager.this.dialog.dismiss();
                    }
                    AlarmManager alarmManager = AlarmManager.this;
                    LatLong latLong2 = latLong;
                    AlarmKind alarmKind2 = alarmKind;
                    EditText editText2 = editText;
                    alarmManager.internalSendAlarm(latLong2, alarmKind2, editText2 != null ? editText2.getText().toString() : null);
                }
            });
            ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (AlarmManager.this.dialog.isShowing()) {
                        AlarmManager.this.dialog.dismiss();
                    }
                }
            });
            this.dialog.show();
            if (editText != null) {
                this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.4
                    @Override // java.lang.Runnable
                    public void run() {
                        InputMethodManager inputMethodManager = (InputMethodManager) AlarmManager.this.context.getSystemService("input_method");
                        if (inputMethodManager != null) {
                            inputMethodManager.showSoftInput(editText, 0);
                        }
                    }
                }, 200L);
                return;
            }
            return;
        }
        internalSendAlarm(latLong, alarmKind, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void internalSendAlarm(LatLong latLong, AlarmKind alarmKind, String str) {
        ProgressDialog progressDialog = new ProgressDialog(this.context);
        this.dialog = progressDialog;
        progressDialog.setCancelable(false);
        this.dialog.setTitle("Wysyłanie");
        this.dialog.setMessage("Trwa wysyłanie " + (alarmKind != AlarmKind.COMBAT_TEST ? "alarmu" : "testu gotowości") + "...");
        this.dialog.show();
        Alarm alarm = new Alarm();
        alarm.setKind(alarmKind);
        alarm.setDescription(str);
        if (latLong != null && latLong.latitude != 0.0d && latLong.longitude != 0.0d) {
            alarm.setLatitude(Double.valueOf(latLong.latitude));
            alarm.setLongitude(Double.valueOf(latLong.longitude));
            alarm.setLocAccuracy(LocationAccuracy.MANUAL);
        } else {
            alarm.setLocAccuracy(LocationAccuracy.TERMINAL);
        }
        new SendAlarmTask(this.context, this.fragment, this.dialog).execute(alarm);
    }

    private class SendAlarmTask extends AsyncTask<Alarm, Void, ApiSendStatus> {
        private Alarm alarm;
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public SendAlarmTask(Context context, Fragment fragment, AlertDialog alertDialog) {
            this.context = context;
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(Alarm... alarmArr) {
            this.alarm = alarmArr[0];
            return Operations.getInstance().sendAlarm(this.alarm, true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            if (AlarmManager.this.alarmResultListener != null) {
                AlarmManager.this.alarmResultListener.onResult(this.alarm, apiSendStatus);
            }
            if (apiSendStatus == ApiSendStatus.OK || apiSendStatus == ApiSendStatus.API_FORBIDDEN) {
                return;
            }
            AlarmManager.this.dialog = new AlertDialog.Builder(this.context).setTitle(R.string.sending_data_error).setMessage("Czy chcesz wysłać " + (this.alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarm" : "test gotowości") + " ponownie?").setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.SendAlarmTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    AlarmManager.this.sendAlarm(false, SendAlarmTask.this.alarm.getLatLong(), SendAlarmTask.this.alarm.getKind(), SendAlarmTask.this.alarm.getDescription());
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
    }

    private class ChangeAlarmStatusTask extends AsyncTask<Object, Void, ApiSendStatus> {
        private Alarm alarm;
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;
        private AlarmNotificationStatus status;

        public ChangeAlarmStatusTask(Context context, Fragment fragment, AlertDialog alertDialog) {
            this.context = context;
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(Object... objArr) {
            this.alarm = (Alarm) objArr[0];
            this.status = (AlarmNotificationStatus) objArr[1];
            return Operations.getInstance().sendAlarmStatusSync(this.alarm, this.status, true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            if (AlarmManager.this.alarmStatusResultListener != null) {
                AlarmManager.this.alarmStatusResultListener.onResult(this.alarm, this.status, apiSendStatus);
            }
            if (apiSendStatus == ApiSendStatus.OK || apiSendStatus == ApiSendStatus.API_FORBIDDEN) {
                return;
            }
            AlarmManager.this.dialog = new AlertDialog.Builder(this.context).setTitle(R.string.sending_data_error).setMessage("Czy chcesz wysłać status " + (this.alarm.getKind() != AlarmKind.COMBAT_TEST ? "alarmu" : "testu gotowości") + " ponownie?").setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.AlarmManager.ChangeAlarmStatusTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    AlarmManager.this.sendAlarmStatus(ChangeAlarmStatusTask.this.alarm, ChangeAlarmStatusTask.this.status);
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
    }
}
