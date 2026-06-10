package pl.net.abakus.eremiza.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.telephony.TelephonyManager;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;
import pl.net.abakus.eremiza.PassThroughActivity;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmCallStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneStateBroadcastReceiver extends BroadcastReceiver {
    private static Long alarmCallStart;
    private static boolean isCallAnswered;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        User currentUser;
        if ("android.intent.action.PHONE_STATE".equals(intent.getAction())) {
            try {
                String stringExtra = intent.getStringExtra("state");
                int i = 0;
                if (TelephonyManager.EXTRA_STATE_RINGING.equals(stringExtra)) {
                    alarmCallStart = null;
                    isCallAnswered = false;
                    String[] strArrSplit = Constants.ALARM_PHONE_NUMBERS.split(",");
                    String stringExtra2 = intent.getStringExtra("incoming_number");
                    int length = strArrSplit.length;
                    while (true) {
                        if (i >= length) {
                            break;
                        }
                        String str = strArrSplit[i];
                        if (stringExtra2 != null && stringExtra2.endsWith(str)) {
                            alarmCallStart = Long.valueOf(Calendar.getInstance().getTimeInMillis());
                            break;
                        }
                        i++;
                    }
                    if (!TerminalService.isRunning() || alarmCallStart == null) {
                        return;
                    }
                    try {
                        Intent intent2 = new Intent(context, (Class<?>) TerminalService.class);
                        intent2.putExtra(Constants.ALARM_CALL_INTENT, AlarmCallStatus.RINGING.getNumber());
                        context.startService(intent2);
                        return;
                    } catch (Exception e) {
                        Utils.log(e);
                        return;
                    }
                }
                boolean z = true;
                if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stringExtra)) {
                    isCallAnswered = alarmCallStart != null;
                    return;
                }
                if (!TelephonyManager.EXTRA_STATE_IDLE.equals(stringExtra) || alarmCallStart == null) {
                    return;
                }
                Object[] objArr = !isCallAnswered && TimeUnit.MILLISECONDS.toSeconds(Calendar.getInstance().getTimeInMillis() - alarmCallStart.longValue()) > 25;
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
                boolean z2 = isCallAnswered;
                BackgroundLoginTask backgroundLoginTask = new BackgroundLoginTask(context, defaultSharedPreferences, !z2, z2);
                if (TerminalService.isRunning() && Operations.getInstance().getCurrentUser() != null) {
                    backgroundLoginTask.startSync();
                } else if (defaultSharedPreferences.getBoolean(context.getString(R.string.ALARM_PHONE_AUTO_START_SETTING), true) && (currentUser = new DatabaseAdapter(context).getCurrentUser()) != null && (isCallAnswered || objArr != false)) {
                    if (Connectivity.isConnected(context)) {
                        String login = currentUser.getLogin();
                        String passwordHash = currentUser.getPasswordHash();
                        Long ccOrgId = currentUser.getCcOrgId();
                        Long lValueOf = Long.valueOf(currentUser.getBsisId());
                        Long lValueOf2 = Long.valueOf(currentUser.getBsisOuId());
                        if (currentUser.getBsisKind() != BsisKind.VEHICLE) {
                            z = false;
                        }
                        backgroundLoginTask.execute(login, passwordHash, ccOrgId, lValueOf, lValueOf2, Boolean.valueOf(z), Boolean.valueOf(currentUser.hasPermission(Permission.SHOW_DESCRIPTION)));
                    } else {
                        Intent intent3 = new Intent(context, (Class<?>) PassThroughActivity.class);
                        intent3.setFlags(335544320);
                        intent3.putExtra(Constants.ALARM_CALL_INTENT, isCallAnswered);
                        context.startActivity(intent3);
                    }
                }
                alarmCallStart = null;
                isCallAnswered = false;
            } catch (Exception e2) {
                Utils.log(e2);
            }
        }
    }
}
