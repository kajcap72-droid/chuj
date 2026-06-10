package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Handler;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import org.json.JSONException;
import org.json.JSONObject;
import pl.net.abakus.eremiza.events.ExceptionEventObject;
import pl.net.abakus.eremiza.events.IExceptionOccuredListener;
import pl.net.abakus.eremiza.events.IShowTextListener;
import pl.net.abakus.eremiza.events.ShowTextEventObject;
import pl.net.abakus.eremiza.framework.ApiGetResponse;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.HttpFileUploadResponse;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.UserSecurityLevel;

/* JADX INFO: loaded from: classes2.dex */
public class LoginActivity extends AppCompatActivity implements HttpFileUploadResponse {
    private Button button2FaCancel;
    private Button button2FaConfirm;
    private Button buttonLogin;
    private Button buttonRegister;
    private Button buttonResetPassword;
    private AlertDialog dialog;
    private EditText editText2FaCode;
    private EditText editTextUserLogin;
    private EditText editTextUserPassword;
    private Handler handler;
    private SharedPreferences prefs;
    private TextView textViewSubtitle;
    private TextView textViewTitle;
    private IExceptionOccuredListener exceptionOccuredListener = new IExceptionOccuredListener() { // from class: pl.net.abakus.eremiza.LoginActivity.12
        @Override // pl.net.abakus.eremiza.events.IExceptionOccuredListener
        public void onExceptionOccured(final ExceptionEventObject exceptionEventObject) {
            LoginActivity.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.12.1
                @Override // java.lang.Runnable
                public void run() {
                    if ((exceptionEventObject.getException() instanceof NetworkException) && (((NetworkException) exceptionEventObject.getException()).getStatusCode() == 401 || ((NetworkException) exceptionEventObject.getException()).getStatusCode() == 412)) {
                        return;
                    }
                    Toast.makeText(LoginActivity.this, exceptionEventObject.getCustomMessage() + exceptionEventObject.getException().toString(), 1).show();
                }
            });
        }
    };
    private IShowTextListener showTextListener = new IShowTextListener() { // from class: pl.net.abakus.eremiza.LoginActivity.13
        @Override // pl.net.abakus.eremiza.events.IShowTextListener
        public void onShowText(final ShowTextEventObject showTextEventObject) {
            LoginActivity.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.13.1
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(LoginActivity.this, showTextEventObject.getTextToShow(), 0).show();
                }
            });
        }
    };

    /* JADX WARN: Removed duplicated region for block: B:21:0x01b6  */
    /* JADX WARN: Removed duplicated region for block: B:23:? A[RETURN, SYNTHETIC] */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void onCreate(android.os.Bundle r13) {
        /*
            Method dump skipped, instruction units count: 477
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.LoginActivity.onCreate(android.os.Bundle):void");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Operations.getInstance().dismissStatusButton();
        if (Utils.isStringNullOrEmpty(this.editTextUserLogin.getText().toString()) && Utils.isStringNullOrEmpty(this.editTextUserPassword.getText().toString())) {
            this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    InputMethodManager inputMethodManager = (InputMethodManager) LoginActivity.this.getSystemService("input_method");
                    if (inputMethodManager != null) {
                        inputMethodManager.showSoftInput(LoginActivity.this.editTextUserLogin, 0);
                    }
                }
            }, 200L);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.login, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_about) {
            this.dialog = Utils.showDialogAbout(this, this);
            return true;
        }
        if (itemId == R.id.action_change_api_path) {
            changeApiPath();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        Operations.getInstance().removeExceptionOccuredListener(this.exceptionOccuredListener);
        Operations.getInstance().removeShowTextListener(this.showTextListener);
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroy();
    }

    @Override // pl.net.abakus.eremiza.framework.HttpFileUploadResponse
    public void uploadResponse(final int i, File file) {
        if (i == 200) {
            file.delete();
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(LoginActivity.this, "Log błędów został przesłany poprawnie", 0).show();
                }
            });
        } else {
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(LoginActivity.this, "UWAGA! Przesyłanie pliku logu błędów nie powiodło się (błąd: " + i + ") SPRÓBUJ PONOWNIE", 0).show();
                }
            });
        }
    }

    private void setHandlers() {
        this.buttonLogin.setOnClickListener(new ButtonLoginOnClickListener());
        this.buttonRegister.setOnClickListener(new ButtonRegisterOnClickListener());
        this.buttonResetPassword.setOnClickListener(new ButtonResetPasswordOnClickListener());
        this.button2FaConfirm.setOnClickListener(new Button2FaConfirmOnClickListener());
        this.button2FaCancel.setOnClickListener(new Button2FaCancelOnClickListener());
        this.editTextUserPassword.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: pl.net.abakus.eremiza.LoginActivity.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 6) {
                    return false;
                }
                LoginActivity.this.loginUser();
                return true;
            }
        });
        this.editText2FaCode.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: pl.net.abakus.eremiza.LoginActivity.5
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 6) {
                    return false;
                }
                LoginActivity.this.check2FaCode();
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loginUser() {
        String string = this.editTextUserLogin.getText().toString();
        String string2 = this.editTextUserPassword.getText().toString();
        if (Utils.isStringNullOrEmpty(string)) {
            Toast.makeText(this, "Błąd! Przekazany login jest pusty!", 1).show();
            return;
        }
        if (Utils.isStringNullOrEmpty(string2)) {
            Toast.makeText(this, "Błąd! Przekazane hasło jest puste!", 1).show();
            return;
        }
        ProgressDialog progressDialog = new ProgressDialog(this);
        this.dialog = progressDialog;
        progressDialog.setCancelable(false);
        this.dialog.setTitle("Logowanie");
        this.dialog.setMessage("Trwa logowanie...");
        this.dialog.show();
        new LoginTask(this, this.prefs, this.dialog, true).execute(string, string2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetUserPassword(boolean z) {
        String string = this.editTextUserLogin.getText().toString();
        if (Utils.isStringNullOrEmpty(string)) {
            Toast.makeText(this, "Błąd! Przekazany login jest pusty!", 1).show();
            return;
        }
        ProgressDialog progressDialog = new ProgressDialog(this);
        this.dialog = progressDialog;
        progressDialog.setCancelable(false);
        this.dialog.setTitle("Resetowanie hasła");
        this.dialog.setMessage("Trwa resetowanie hasła...");
        this.dialog.show();
        new ResetPasswordTask(this, this.prefs, this.dialog, z).execute(string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void check2FaCode() {
        String string = this.editText2FaCode.getText().toString();
        User currentUser = Operations.getInstance().getCurrentUser();
        if (Utils.isStringNullOrEmpty(string)) {
            Toast.makeText(this, "Błąd! Przekazany kod jest pusty!", 1).show();
            return;
        }
        if (currentUser != null) {
            ProgressDialog progressDialog = new ProgressDialog(this);
            this.dialog = progressDialog;
            progressDialog.setCancelable(false);
            this.dialog.setTitle("Sprawdzanie");
            this.dialog.setMessage("Trwa sprawdzanie kodu...");
            this.dialog.show();
            new Check2FaCodeTask(this, this.prefs, this.dialog).execute(string, currentUser.getLogin(), Long.valueOf(currentUser.getId()));
        }
    }

    private void changeApiPath() {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this, R.style.AppTheme_Dialog);
        final EditText editText = new EditText(contextThemeWrapper);
        this.dialog = new AlertDialog.Builder(contextThemeWrapper).setTitle(R.string.change_api_path).setView(editText).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.LoginActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                LoginActivity.this.prefs.edit().putString(LoginActivity.this.getString(R.string.API_PATH_SETTING), editText.getText().toString()).commit();
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        editText.setText(this.prefs.getString(getString(R.string.API_PATH_SETTING), getString(R.string.DEFAULT_API_PATH)));
        if (this.dialog.getWindow() != null) {
            this.dialog.getWindow().setSoftInputMode(4);
        }
        this.dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMainScreen() {
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
        intent.putExtras(getIntent());
        startActivity(intent);
        if (Connectivity.isConnected(this)) {
            new Thread(new Runnable() { // from class: pl.net.abakus.eremiza.LoginActivity.7
                @Override // java.lang.Runnable
                public void run() {
                    Operations.getInstance().synchronizeCatalogs();
                }
            }).start();
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showChangePasswordScreen() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        this.dialog = new AlertDialog.Builder(this).setIcon(R.drawable.marker_alarm_small).setCancelable(false).setTitle(R.string.change_password).setMessage(R.string.change_password_message).setPositiveButton(R.string.change_password, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.LoginActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                LoginActivity.this.resetUserPassword(true);
            }
        }).setNeutralButton(R.string.skip, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.LoginActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                LoginActivity.this.showMainScreen();
            }
        }).show();
    }

    private void show2FaTokenEntry() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        this.dialog = new AlertDialog.Builder(this).setIcon(R.drawable.marker_alarm_small).setCancelable(false).setTitle(R.string.change_password).setMessage(R.string.change_password_message).setPositiveButton(R.string.change_password, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.LoginActivity.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                LoginActivity.this.resetUserPassword(true);
            }
        }).setNeutralButton(R.string.skip, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.LoginActivity.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                LoginActivity.this.showMainScreen();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setUpViewForLogin() {
        this.textViewTitle.setText(R.string.login_text);
        this.textViewSubtitle.setVisibility(8);
        this.editTextUserLogin.setVisibility(0);
        this.editText2FaCode.setVisibility(8);
        this.buttonLogin.setVisibility(0);
        this.buttonRegister.setVisibility(0);
        this.buttonResetPassword.setVisibility(0);
        this.button2FaConfirm.setVisibility(8);
        this.button2FaCancel.setVisibility(8);
        this.editTextUserPassword.setVisibility(0);
        this.editTextUserPassword.setText("");
        this.editTextUserPassword.requestFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setUpViewFor2Fa() {
        this.textViewTitle.setText(R.string.code2FaTitle);
        this.textViewSubtitle.setVisibility(0);
        this.editTextUserLogin.setVisibility(8);
        this.editTextUserPassword.setVisibility(8);
        this.buttonLogin.setVisibility(8);
        this.buttonRegister.setVisibility(8);
        this.buttonResetPassword.setVisibility(8);
        this.button2FaConfirm.setVisibility(0);
        this.button2FaCancel.setVisibility(0);
        this.editText2FaCode.setVisibility(0);
        this.editText2FaCode.setText("");
        this.editText2FaCode.requestFocus();
    }

    private class ButtonLoginOnClickListener implements View.OnClickListener {
        private ButtonLoginOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity.this.loginUser();
        }
    }

    private class ButtonRegisterOnClickListener implements View.OnClickListener {
        private ButtonRegisterOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(LoginActivity.this, (Class<?>) RegisterActivity.class);
            intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            LoginActivity.this.startActivity(intent);
        }
    }

    private class ButtonResetPasswordOnClickListener implements View.OnClickListener {
        private ButtonResetPasswordOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity.this.resetUserPassword(false);
        }
    }

    private class Button2FaConfirmOnClickListener implements View.OnClickListener {
        private Button2FaConfirmOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity.this.check2FaCode();
        }
    }

    private class Button2FaCancelOnClickListener implements View.OnClickListener {
        private Button2FaCancelOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity.this.setUpViewForLogin();
        }
    }

    private class LoginTask extends AsyncTask<Object, Void, ApiGetResponse> {
        private final WeakReference<Activity> activityWeakRef;
        private final AlertDialog busyDialog;
        private final boolean checkSecurityLevel;
        private final SharedPreferences prefs;

        public LoginTask(Activity activity, SharedPreferences sharedPreferences, AlertDialog alertDialog, boolean z) {
            this.prefs = sharedPreferences;
            this.busyDialog = alertDialog;
            this.checkSecurityLevel = z;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Removed duplicated region for block: B:13:0x002c  */
        /* JADX WARN: Removed duplicated region for block: B:24:0x004d  */
        /* JADX WARN: Removed duplicated region for block: B:30:0x0060  */
        /* JADX WARN: Removed duplicated region for block: B:7:0x001d  */
        @Override // android.os.AsyncTask
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public pl.net.abakus.eremiza.framework.ApiGetResponse doInBackground(java.lang.Object... r14) throws org.json.JSONException {
            /*
                Method dump skipped, instruction units count: 337
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.LoginActivity.LoginTask.doInBackground(java.lang.Object[]):pl.net.abakus.eremiza.framework.ApiGetResponse");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiGetResponse apiGetResponse) {
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            if (apiGetResponse.getResult() != ApiSendStatus.OK) {
                Toast.makeText(this.activityWeakRef.get(), apiGetResponse.getError(), 1).show();
            } else {
                User currentUser = Operations.getInstance().getCurrentUser();
                if (currentUser != null && currentUser.getPassMustChange()) {
                    LoginActivity.this.showChangePasswordScreen();
                } else if (currentUser == null || !currentUser.get2FaEnabled() || !this.checkSecurityLevel) {
                    LoginActivity.this.showMainScreen();
                } else {
                    LoginActivity.this.setUpViewFor2Fa();
                }
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }

        private Pair<ApiGetResponse, UserSecurityLevel> getUserSecurityLevel(String str) throws JSONException {
            String string = this.prefs.getString(this.activityWeakRef.get().getString(R.string.API_PATH_SETTING), this.activityWeakRef.get().getString(R.string.DEFAULT_API_PATH));
            if (!string.endsWith("/")) {
                string = string + "/";
            }
            HttpConnection httpConnection = new HttpConnection();
            try {
                try {
                    httpConnection.open(string + "User/GetUserSecurityLevel", HttpConnection.RequestMethod.GET);
                    httpConnection.setHeader("Content-Type", "application/json");
                    httpConnection.setHeader("JWT_REG", Utils.createJwtHeader(str, Utils.generateSHA(Constants.REG_PASS)));
                    if (!httpConnection.execute()) {
                        throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                    }
                    try {
                        Pair<ApiGetResponse, UserSecurityLevel> pair = new Pair<>(new ApiGetResponse(ApiSendStatus.OK, null), (UserSecurityLevel) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson(httpConnection.getResponse(), UserSecurityLevel.class));
                        httpConnection.close();
                        return pair;
                    } catch (Exception unused) {
                        ApiGetResponse apiGetResponse = new ApiGetResponse(ApiSendStatus.OK, null);
                        boolean z = true;
                        if (Integer.parseInt(httpConnection.getResponse()) != 1) {
                            z = false;
                        }
                        Pair<ApiGetResponse, UserSecurityLevel> pair2 = new Pair<>(apiGetResponse, new UserSecurityLevel(z, false));
                        httpConnection.close();
                        return pair2;
                    }
                } catch (Exception e) {
                    Utils.log(e, "Błąd pobierania poziomu zabezpieczeń użytkowniuka (request: User/GetUserSecurityLevel): ");
                    String string2 = "Brak połączenia z serwerem API!";
                    if (!(e instanceof NetworkException)) {
                        Pair<ApiGetResponse, UserSecurityLevel> pair3 = new Pair<>(new ApiGetResponse(ApiSendStatus.API_ERROR, "Brak połączenia z serwerem API!"), null);
                        httpConnection.close();
                        return pair3;
                    }
                    try {
                        if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                            string2 = new JSONObject(httpConnection.getResponse()).getString("Message");
                        }
                    } catch (Exception e2) {
                        Utils.log(e2, "Błąd parsowania odpowiedzi logowania: ");
                    }
                    Pair<ApiGetResponse, UserSecurityLevel> pair4 = new Pair<>(new ApiGetResponse(ApiSendStatus.NETWORK_ERROR, string2), null);
                    httpConnection.close();
                    return pair4;
                }
            } catch (Throwable th) {
                httpConnection.close();
                throw th;
            }
        }
    }

    private class ResetPasswordTask extends AsyncTask<String, Void, Pair<Integer, String>> {
        private final WeakReference<Activity> activityWeakRef;
        private final AlertDialog busyDialog;
        private String email;
        private final SharedPreferences prefs;
        private final boolean showMainScreen;

        public ResetPasswordTask(Activity activity, SharedPreferences sharedPreferences, AlertDialog alertDialog, boolean z) {
            this.prefs = sharedPreferences;
            this.busyDialog = alertDialog;
            this.showMainScreen = z;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public final Pair<Integer, String> doInBackground(String... strArr) {
            this.email = strArr[0];
            return sendUserResetPassword();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Pair<Integer, String> pair) {
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            if (((Integer) pair.first).intValue() != 200 && ((Integer) pair.first).intValue() != 204) {
                Toast.makeText(this.activityWeakRef.get(), (CharSequence) pair.second, 1).show();
            } else {
                Toast.makeText(this.activityWeakRef.get(), "Na powiązany adres e-mail wysłano wiadomość z instrukcjami do zmiany hasła.", 1).show();
            }
            if (this.showMainScreen) {
                LoginActivity.this.showMainScreen();
            }
        }

        private Pair<Integer, String> sendUserResetPassword() {
            String str = "User/ResetUserPassword?email=";
            String string = this.prefs.getString(this.activityWeakRef.get().getString(R.string.API_PATH_SETTING), this.activityWeakRef.get().getString(R.string.DEFAULT_API_PATH));
            if (!string.endsWith("/")) {
                string = string + "/";
            }
            String string2 = "Brak połączenia z serwerem API!";
            try {
                str = "User/ResetUserPassword?email=" + URLEncoder.encode(this.email, "UTF-8");
            } catch (Exception e) {
                Utils.log(e, "Błąd kodowania adresu email: ");
            }
            HttpConnection httpConnection = new HttpConnection();
            try {
                try {
                    httpConnection.open(string + str, HttpConnection.RequestMethod.POST, 60000);
                    httpConnection.setHeader("Content-Type", "application/json");
                    httpConnection.setHeader("JWT_REG", Utils.createJwtHeader(this.email, Utils.generateSHA(Constants.REG_PASS)));
                    httpConnection.execute();
                    if (httpConnection.getResponseCode() == 400) {
                        string2 = "Użytkownik o podanym adresie e-mail nie został znaleziony w systemie!";
                    } else if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                        throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                    }
                } catch (Exception e2) {
                    Utils.log(e2, "Błąd resetowania hasła użytkownika (request: " + str + "): ");
                    if (e2 instanceof NetworkException) {
                        try {
                            if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                                string2 = new JSONObject(httpConnection.getResponse()).getString("Message");
                            }
                        } catch (Exception e3) {
                            Utils.log(e3, "Błąd parsowania odpowiedzi resetu hasła: ");
                        }
                    }
                }
                httpConnection.close();
                return new Pair<>(Integer.valueOf(httpConnection.getResponseCode()), string2);
            } catch (Throwable th) {
                httpConnection.close();
                throw th;
            }
        }
    }

    private class Check2FaCodeTask extends AsyncTask<Object, Void, Pair<Integer, String>> {
        private final WeakReference<Activity> activityWeakRef;
        private final AlertDialog busyDialog;
        private String code;
        private final SharedPreferences prefs;
        private Long userId;
        private String userLogin;

        public Check2FaCodeTask(Activity activity, SharedPreferences sharedPreferences, AlertDialog alertDialog) {
            this.prefs = sharedPreferences;
            this.busyDialog = alertDialog;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.AsyncTask
        public final Pair<Integer, String> doInBackground(Object... objArr) {
            Long l = null;
            this.code = objArr.length > 0 ? objArr[0].toString() : null;
            this.userLogin = objArr.length > 1 ? objArr[1].toString() : null;
            if (objArr.length > 2) {
                Object obj = objArr[2];
                if (obj instanceof Long) {
                    l = (Long) obj;
                }
            }
            this.userId = l;
            return sendCheck2FaCode();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Pair<Integer, String> pair) {
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            if (((Integer) pair.first).intValue() != 200 && ((Integer) pair.first).intValue() != 204) {
                Toast.makeText(this.activityWeakRef.get(), (CharSequence) pair.second, 1).show();
            } else {
                Operations.getInstance().setCurrentUserLoggedIn();
                LoginActivity.this.showMainScreen();
            }
        }

        private Pair<Integer, String> sendCheck2FaCode() {
            String string = this.prefs.getString(this.activityWeakRef.get().getString(R.string.API_PATH_SETTING), this.activityWeakRef.get().getString(R.string.DEFAULT_API_PATH));
            if (!string.endsWith("/")) {
                string = string + "/";
            }
            String str = "User/Check2FaToken?userId=" + this.userId + "&token=" + this.code;
            String string2 = "Brak połączenia z serwerem API!";
            HttpConnection httpConnection = new HttpConnection();
            try {
                try {
                    httpConnection.open(string + str, HttpConnection.RequestMethod.POST, 60000);
                    httpConnection.setHeader("Content-Type", "application/json");
                    httpConnection.setHeader("JWT_REG", Utils.createJwtHeader(this.userLogin, Utils.generateSHA(Constants.REG_PASS)));
                    httpConnection.execute();
                    if (httpConnection.getResponseCode() == 400) {
                        string2 = new JSONObject(httpConnection.getResponse()).getString("Message");
                    } else if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                        throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                    }
                } catch (Exception e) {
                    Utils.log(e, "Błąd resetowania hasła użytkownika (request: " + str + "): ");
                    if (e instanceof NetworkException) {
                        try {
                            if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                                string2 = new JSONObject(httpConnection.getResponse()).getString("Message");
                            }
                        } catch (Exception e2) {
                            Utils.log(e2, "Błąd parsowania odpowiedzi logowania: ");
                        }
                    }
                }
                httpConnection.close();
                return new Pair<>(Integer.valueOf(httpConnection.getResponseCode()), string2);
            } catch (Throwable th) {
                httpConnection.close();
                throw th;
            }
        }
    }
}
