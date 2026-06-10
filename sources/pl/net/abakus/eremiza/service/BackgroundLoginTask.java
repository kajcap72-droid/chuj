package pl.net.abakus.eremiza.service;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.ApiGetResponse;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmCallStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;

/* JADX INFO: loaded from: classes2.dex */
public class BackgroundLoginTask extends AsyncTask<Object, Void, ApiGetResponse> {
    private final Context context;
    private final SharedPreferences prefs;
    private final boolean showAlarmConfirmation;
    private final boolean startPositionReporting;

    public BackgroundLoginTask(Context context, SharedPreferences sharedPreferences, boolean z, boolean z2) {
        this.prefs = sharedPreferences;
        this.context = context;
        this.showAlarmConfirmation = z;
        this.startPositionReporting = z2;
    }

    public void startSync() {
        if (Connectivity.isConnected(this.context)) {
            new Thread(new Runnable() { // from class: pl.net.abakus.eremiza.service.BackgroundLoginTask.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ERemizaFirebaseMessagingService.setCanProcessFCM(false);
                        Operations.getInstance().synchronizeCatalogs();
                        User currentUser = Operations.getInstance().getCurrentUser();
                        if (currentUser != null && currentUser.getCcOrgId() != null) {
                            Operations.getInstance().synchronizeCcNotifications();
                        }
                        Operations.getInstance().synchronizeAlarms(BackgroundLoginTask.this.showAlarmConfirmation);
                        Operations.getInstance().synchronizeFileDbAddress();
                        Operations.getInstance().synchronizeChatMessages();
                        if (currentUser != null && currentUser.getBsisKind() == BsisKind.PERSON) {
                            Operations.getInstance().synchronizeNotes();
                            if (currentUser.getOrgAdmin()) {
                                Operations.getInstance().synchronizeAdmin();
                            }
                        }
                    } finally {
                        ERemizaFirebaseMessagingService.setCanProcessFCM(true);
                    }
                }
            }).start();
            if (this.startPositionReporting && this.prefs.getBoolean(this.context.getString(R.string.AUTO_POSITION_REPORTING_SETTING), true)) {
                try {
                    Intent intent = new Intent(this.context, (Class<?>) TerminalService.class);
                    intent.putExtra(Constants.ALARM_CALL_INTENT, AlarmCallStatus.ANSWERED.getNumber());
                    this.context.startService(intent);
                    return;
                } catch (Exception e) {
                    Utils.log(e);
                    return;
                }
            }
            return;
        }
        ERemizaFirebaseMessagingService.setCanProcessFCM(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Removed duplicated region for block: B:14:0x002c  */
    /* JADX WARN: Removed duplicated region for block: B:20:0x003b  */
    /* JADX WARN: Removed duplicated region for block: B:26:0x004e  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0061  */
    /* JADX WARN: Removed duplicated region for block: B:8:0x001d  */
    @Override // android.os.AsyncTask
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public pl.net.abakus.eremiza.framework.ApiGetResponse doInBackground(java.lang.Object... r14) {
        /*
            r13 = this;
            r1 = 0
            r0 = 0
            r2 = r14[r0]     // Catch: java.lang.Exception -> L86
            java.lang.String r5 = r2.toString()     // Catch: java.lang.Exception -> L86
            r2 = 1
            r3 = r14[r2]     // Catch: java.lang.Exception -> L86
            java.lang.String r6 = r3.toString()     // Catch: java.lang.Exception -> L86
            int r3 = r14.length     // Catch: java.lang.Exception -> L86
            r4 = 2
            if (r3 <= r4) goto L1d
            r3 = r14[r4]     // Catch: java.lang.Exception -> L86
            boolean r4 = r3 instanceof java.lang.Long     // Catch: java.lang.Exception -> L86
            if (r4 == 0) goto L1d
            java.lang.Long r3 = (java.lang.Long) r3     // Catch: java.lang.Exception -> L86
            r7 = r3
            goto L1e
        L1d:
            r7 = r1
        L1e:
            int r3 = r14.length     // Catch: java.lang.Exception -> L86
            r4 = 3
            if (r3 <= r4) goto L2c
            r3 = r14[r4]     // Catch: java.lang.Exception -> L86
            boolean r4 = r3 instanceof java.lang.Long     // Catch: java.lang.Exception -> L86
            if (r4 == 0) goto L2c
            java.lang.Long r3 = (java.lang.Long) r3     // Catch: java.lang.Exception -> L86
            r8 = r3
            goto L2d
        L2c:
            r8 = r1
        L2d:
            int r3 = r14.length     // Catch: java.lang.Exception -> L86
            r4 = 4
            if (r3 <= r4) goto L3b
            r3 = r14[r4]     // Catch: java.lang.Exception -> L86
            boolean r4 = r3 instanceof java.lang.Long     // Catch: java.lang.Exception -> L86
            if (r4 == 0) goto L3b
            java.lang.Long r3 = (java.lang.Long) r3     // Catch: java.lang.Exception -> L86
            r9 = r3
            goto L3c
        L3b:
            r9 = r1
        L3c:
            int r3 = r14.length     // Catch: java.lang.Exception -> L86
            r4 = 5
            if (r3 <= r4) goto L4e
            r3 = r14[r4]     // Catch: java.lang.Exception -> L86
            boolean r4 = r3 instanceof java.lang.Boolean     // Catch: java.lang.Exception -> L86
            if (r4 == 0) goto L4e
            java.lang.Boolean r3 = (java.lang.Boolean) r3     // Catch: java.lang.Exception -> L86
            boolean r3 = r3.booleanValue()     // Catch: java.lang.Exception -> L86
            r10 = r3
            goto L4f
        L4e:
            r10 = r0
        L4f:
            int r3 = r14.length     // Catch: java.lang.Exception -> L86
            r4 = 6
            if (r3 <= r4) goto L61
            r14 = r14[r4]     // Catch: java.lang.Exception -> L86
            boolean r3 = r14 instanceof java.lang.Boolean     // Catch: java.lang.Exception -> L86
            if (r3 == 0) goto L61
            java.lang.Boolean r14 = (java.lang.Boolean) r14     // Catch: java.lang.Exception -> L86
            boolean r14 = r14.booleanValue()     // Catch: java.lang.Exception -> L86
            r11 = r14
            goto L62
        L61:
            r11 = r0
        L62:
            pl.net.abakus.eremiza.framework.Operations r14 = pl.net.abakus.eremiza.framework.Operations.getInstance()     // Catch: java.lang.Exception -> L86
            android.content.Context r3 = r13.context     // Catch: java.lang.Exception -> L86
            android.content.Context r12 = r3.getApplicationContext()     // Catch: java.lang.Exception -> L86
            android.content.SharedPreferences r3 = r13.prefs     // Catch: java.lang.Exception -> L86
            android.content.Context r4 = r13.context     // Catch: java.lang.Exception -> L86
            android.content.res.Resources r4 = r4.getResources()     // Catch: java.lang.Exception -> L86
            pl.net.abakus.eremiza.service.ipc.ServiceConfiguration r3 = pl.net.abakus.eremiza.framework.Utils.createConfig(r3, r4, r5, r6, r7, r8, r9, r10, r11)     // Catch: java.lang.Exception -> L86
            r14.setUp(r12, r3, r2)     // Catch: java.lang.Exception -> L86
            pl.net.abakus.eremiza.framework.Operations r14 = pl.net.abakus.eremiza.framework.Operations.getInstance()     // Catch: java.lang.Exception -> L86
            android.content.SharedPreferences r2 = r13.prefs     // Catch: java.lang.Exception -> L86
            pl.net.abakus.eremiza.framework.ApiGetResponse r14 = r14.login(r2, r5, r6, r0)     // Catch: java.lang.Exception -> L86
            return r14
        L86:
            r0 = move-exception
            r14 = r0
            pl.net.abakus.eremiza.framework.Utils.log(r14)
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.service.BackgroundLoginTask.doInBackground(java.lang.Object[]):pl.net.abakus.eremiza.framework.ApiGetResponse");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(ApiGetResponse apiGetResponse) {
        if (apiGetResponse == null || apiGetResponse.getResult() != ApiSendStatus.OK) {
            return;
        }
        ERemizaFirebaseMessagingService.setCanProcessFCM(false);
        try {
            Operations.getInstance().start(this.context.getApplicationContext());
        } catch (Exception e) {
            ERemizaFirebaseMessagingService.setCanProcessFCM(true);
            Utils.log(e);
        }
        startSync();
    }
}
