package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.service.BackgroundLoginTask;

/* JADX INFO: loaded from: classes2.dex */
public class PassThroughActivity extends AppCompatActivity {
    private AlertDialog dialog;
    private volatile boolean isStarting;
    private BroadcastReceiver phoneStateBroadcastReceiver;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisKind() != BsisKind.VEHICLE) {
            getWindow().addFlags(4194304);
            getWindow().addFlags(2097152);
        }
        setContentView(R.layout.activity_pass_through);
        if (getIntent() != null && getIntent().hasExtra(Constants.ALARM_CALL_INTENT)) {
            final boolean booleanExtra = getIntent().getBooleanExtra(Constants.ALARM_CALL_INTENT, false);
            ((TextView) findViewById(R.id.textViewMessage)).setText("Oczekiwanie na włączenie dostępu do internetu.");
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this, R.style.AppTheme_Dialog);
            View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
            this.dialog = new AlertDialog.Builder(contextThemeWrapper).setView(viewInflate).setCancelable(false).setTitle(R.string.confirmation).setMessage("Wykryto alarm z systemu e-Remiza.\nAby pobrać dane aplikacja wymaga połączenia z internetem.\nCzy chcesz włączyć Internet?").create();
            ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.PassThroughActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (PassThroughActivity.this.dialog.isShowing()) {
                        PassThroughActivity.this.dialog.dismiss();
                    }
                    try {
                        Intent intent = new Intent();
                        intent.setComponent(new ComponentName("com.android.settings", "com.android.settings.Settings$DataUsageSummaryActivity"));
                        PassThroughActivity.this.startActivity(intent);
                    } catch (Exception e) {
                        Utils.log(e, "Błąd otwierania ustawień danych, fallback do ustawień sieci: ");
                        PassThroughActivity.this.startActivity(new Intent("android.settings.WIRELESS_SETTINGS"));
                    }
                }
            });
            ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.PassThroughActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (PassThroughActivity.this.dialog.isShowing()) {
                        PassThroughActivity.this.dialog.dismiss();
                    }
                    PassThroughActivity.this.finish();
                }
            });
            this.dialog.show();
            BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: pl.net.abakus.eremiza.PassThroughActivity.3
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if (PassThroughActivity.this.isStarting || !Connectivity.isConnected(PassThroughActivity.this)) {
                        return;
                    }
                    PassThroughActivity.this.isStarting = true;
                    User currentUser = new DatabaseAdapter(PassThroughActivity.this).getCurrentUser();
                    if (currentUser != null) {
                        PassThroughActivity passThroughActivity = PassThroughActivity.this;
                        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(passThroughActivity);
                        boolean z = booleanExtra;
                        new BackgroundLoginTask(passThroughActivity, defaultSharedPreferences, !z, z).execute(currentUser.getLogin(), currentUser.getPasswordHash(), currentUser.getCcOrgId(), Long.valueOf(currentUser.getBsisId()), Long.valueOf(currentUser.getBsisOuId()), Boolean.valueOf(currentUser.getBsisKind() == BsisKind.VEHICLE), Boolean.valueOf(currentUser.hasPermission(Permission.SHOW_DESCRIPTION)));
                    }
                    PassThroughActivity.this.finish();
                }
            };
            this.phoneStateBroadcastReceiver = broadcastReceiver;
            registerReceiver(broadcastReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
            return;
        }
        new Handler().postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.PassThroughActivity.4
            @Override // java.lang.Runnable
            public void run() {
                Intent intent = new Intent(PassThroughActivity.this.getApplicationContext(), (Class<?>) MainActivity.class);
                intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
                intent.putExtras(PassThroughActivity.this.getIntent());
                PassThroughActivity.this.startActivity(intent);
                PassThroughActivity.this.finish();
            }
        }, 250L);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        BroadcastReceiver broadcastReceiver = this.phoneStateBroadcastReceiver;
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
        }
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroy();
    }
}
