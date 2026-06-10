package pl.net.abakus.eremiza.controls;

import android.app.AlertDialog;

/* JADX INFO: loaded from: classes2.dex */
public class DialogContainer {
    private AlertDialog dialog;

    public AlertDialog getDialog() {
        return this.dialog;
    }

    public void setDialog(AlertDialog alertDialog) {
        dismiss();
        this.dialog = alertDialog;
    }

    public void show() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null) {
            alertDialog.show();
        }
    }

    public void dismiss() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.dialog.dismiss();
    }
}
