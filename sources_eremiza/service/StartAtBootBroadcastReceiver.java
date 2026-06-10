package pl.net.abakus.eremiza.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import pl.net.abakus.eremiza.LoginActivity;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;

/* JADX INFO: loaded from: classes2.dex */
public class StartAtBootBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction()) || "android.intent.action.QUICKBOOT_POWERON".equals(intent.getAction())) {
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
                if (!defaultSharedPreferences.getBoolean(context.getString(R.string.AUTO_START_SETTING), false) || TerminalService.isRunning()) {
                    return;
                }
                User currentUser = new DatabaseAdapter(context).getCurrentUser();
                if (currentUser != null) {
                    new BackgroundLoginTask(context, defaultSharedPreferences, true, false).execute(currentUser.getLogin(), currentUser.getPasswordHash(), currentUser.getCcOrgId(), Long.valueOf(currentUser.getBsisId()), Long.valueOf(currentUser.getBsisOuId()), Boolean.valueOf(currentUser.getBsisKind() == BsisKind.VEHICLE), Boolean.valueOf(currentUser.hasPermission(Permission.SHOW_DESCRIPTION)));
                    return;
                }
                Intent intent2 = new Intent(context, (Class<?>) LoginActivity.class);
                intent2.setFlags(268435456);
                context.startActivity(intent2);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
    }
}
