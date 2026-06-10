package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.method.LinkMovementMethod;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import pl.net.abakus.eremiza.controls.DialogContainer;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.HttpFileUploadResponse;
import pl.net.abakus.eremiza.framework.InsetManager;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.BaseOrganizationUnit;
import pl.net.abakus.eremiza.model.BaseUser;

/* JADX INFO: loaded from: classes2.dex */
public class RegisterActivity extends AppCompatActivity implements HttpFileUploadResponse {
    private Button buttonRegister;
    private CheckBox checkBoxAcceptRegulations;
    private DialogContainer dialogContainer;
    private EditText editTextFirstName;
    private EditText editTextLastName;
    private EditText editTextLoginMail;
    private EditText editTextOspName;
    private EditText editTextPhoneNumber;
    private Handler handler;
    private SharedPreferences prefs;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.handler = new Handler();
        this.dialogContainer = new DialogContainer();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this);
        setContentView(R.layout.activity_register);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        this.editTextFirstName = (EditText) findViewById(R.id.editTextFirstName);
        this.editTextLastName = (EditText) findViewById(R.id.editTextLastName);
        this.editTextLoginMail = (EditText) findViewById(R.id.editTextLoginMail);
        this.editTextPhoneNumber = (EditText) findViewById(R.id.editTextPhoneNumber);
        this.editTextOspName = (EditText) findViewById(R.id.editTextOspName);
        this.checkBoxAcceptRegulations = (CheckBox) findViewById(R.id.checkBoxAcceptRegulations);
        this.buttonRegister = (Button) findViewById(R.id.buttonRegister);
        ((TextView) findViewById(R.id.textViewRegulations)).setMovementMethod(LinkMovementMethod.getInstance());
        setHandlers();
        if (Build.VERSION.SDK_INT >= 35) {
            InsetManager.handleInsets(findViewById(R.id.appBar), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.PADDING, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE);
            InsetManager.handleInsets(findViewById(R.id.buttonRegister), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.MARGIN);
            InsetManager.handleInsets(findViewById(R.id.scrollViewRegister), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE, true);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (Utils.isStringNullOrEmpty(this.editTextFirstName.getText().toString())) {
            this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.RegisterActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    InputMethodManager inputMethodManager = (InputMethodManager) RegisterActivity.this.getSystemService("input_method");
                    if (inputMethodManager != null) {
                        inputMethodManager.showSoftInput(RegisterActivity.this.editTextFirstName, 0);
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
            this.dialogContainer.setDialog(Utils.showDialogAbout(this, this));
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
        DialogContainer dialogContainer = this.dialogContainer;
        if (dialogContainer != null) {
            dialogContainer.dismiss();
        }
        super.onDestroy();
    }

    @Override // pl.net.abakus.eremiza.framework.HttpFileUploadResponse
    public void uploadResponse(final int i, File file) {
        if (i == 200) {
            file.delete();
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.RegisterActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(RegisterActivity.this, "Log błędów został przesłany poprawnie", 0).show();
                }
            });
        } else {
            this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.RegisterActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(RegisterActivity.this, "UWAGA! Przesyłanie pliku logu błędów nie powiodło się (błąd: " + i + ") SPRÓBUJ PONOWNIE", 0).show();
                }
            });
        }
    }

    private void setHandlers() {
        this.buttonRegister.setOnClickListener(new ButtonRegisterOnClickListener());
        this.editTextOspName.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: pl.net.abakus.eremiza.RegisterActivity.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 6) {
                    return false;
                }
                RegisterActivity.this.registerUser();
                return true;
            }
        });
    }

    private void changeApiPath() {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this, R.style.AppTheme_Dialog);
        final EditText editText = new EditText(contextThemeWrapper);
        this.dialogContainer.setDialog(new AlertDialog.Builder(contextThemeWrapper).setTitle(R.string.change_api_path).setView(editText).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.RegisterActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                RegisterActivity.this.prefs.edit().putString(RegisterActivity.this.getString(R.string.API_PATH_SETTING), editText.getText().toString()).commit();
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create());
        editText.setText(this.prefs.getString(getString(R.string.API_PATH_SETTING), getString(R.string.DEFAULT_API_PATH)));
        if (this.dialogContainer.getDialog().getWindow() != null) {
            this.dialogContainer.getDialog().getWindow().setSoftInputMode(4);
        }
        this.dialogContainer.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerUser() {
        List listAsList = Arrays.asList(Constants.ALARM_PHONE_NUMBERS.split(","));
        if (!Connectivity.isConnected(this)) {
            Toast.makeText(this, "Brak połączenia z internetem!", 1).show();
            return;
        }
        if (Utils.isStringNullOrEmpty(this.editTextFirstName.getText().toString()) || Utils.isStringNullOrEmpty(this.editTextLastName.getText().toString()) || Utils.isStringNullOrEmpty(this.editTextLoginMail.getText().toString()) || Utils.isStringNullOrEmpty(this.editTextOspName.getText().toString())) {
            Toast.makeText(this, "Proszę wypełnić wymagane pola.", 1).show();
            return;
        }
        if (!Utils.isEmailCorrect(this.editTextLoginMail.getText().toString())) {
            Toast.makeText(this, "Proszę podać poprawny adres e-mail.", 1).show();
            return;
        }
        if (this.editTextOspName.getText().length() < 3) {
            Toast.makeText(this, "Nazwa jednostki musi zawierać co najmniej 3 znaki.", 1).show();
            return;
        }
        if (listAsList.contains(this.editTextPhoneNumber.getText().toString().trim())) {
            Toast.makeText(this, "Niepoprawny numer telefonu do alarmowania.", 1).show();
            return;
        }
        if (!this.checkBoxAcceptRegulations.isChecked()) {
            Toast.makeText(this, "Brak akceptacji regulaminu.", 1).show();
            return;
        }
        BaseUser baseUser = new BaseUser();
        baseUser.setLogin(this.editTextLoginMail.getText().toString().trim());
        baseUser.setFirstName(this.editTextFirstName.getText().toString().trim());
        baseUser.setLastName(this.editTextLastName.getText().toString().trim());
        baseUser.setPhoneNumber(this.editTextPhoneNumber.getText().toString().trim());
        baseUser.setBsisOuName(this.editTextOspName.getText().toString().trim());
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Rejestracja");
        progressDialog.setMessage("Trwa rejestracja...");
        this.dialogContainer.setDialog(progressDialog);
        this.dialogContainer.show();
        new ChooseOuTask(this, this.prefs, this.dialogContainer).execute(baseUser);
    }

    private class ButtonRegisterOnClickListener implements View.OnClickListener {
        private ButtonRegisterOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            RegisterActivity.this.registerUser();
        }
    }

    private class ChooseOuTask extends AsyncTask<BaseUser, Void, Pair<List<BaseOrganizationUnit>, String>> {
        private final WeakReference<Activity> activityWeakRef;
        private final DialogContainer dialogContainer;
        private Long orgId;
        private ListView ouListView;
        private ArrayList<Map<String, Object>> ouMapList;
        private final SharedPreferences prefs;
        private BaseUser user;

        public ChooseOuTask(Activity activity, SharedPreferences sharedPreferences, DialogContainer dialogContainer) {
            this.prefs = sharedPreferences;
            this.dialogContainer = dialogContainer;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Pair<List<BaseOrganizationUnit>, String> doInBackground(BaseUser... baseUserArr) {
            BaseUser baseUser = baseUserArr[0];
            this.user = baseUser;
            return getBaseOuList(baseUser.getBsisOuName(), this.user.getLogin());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Pair<List<BaseOrganizationUnit>, String> pair) {
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            this.dialogContainer.dismiss();
            if (pair.first == null) {
                Toast.makeText(this.activityWeakRef.get(), (CharSequence) pair.second, 1).show();
            } else if (((List) pair.first).size() == 0) {
                Toast.makeText(this.activityWeakRef.get(), "Nie znaleziono jednostki o podanej nazwie.", 1).show();
            } else {
                showBaseOuDialog((List) pair.first);
            }
        }

        private Pair<List<BaseOrganizationUnit>, String> getBaseOuList(String str, String str2) {
            String str3 = "Synchronization/GetBaseOuList?name=";
            String string = "Brak połączenia z serwerem API!";
            String string2 = this.prefs.getString(this.activityWeakRef.get().getString(R.string.API_PATH_SETTING), this.activityWeakRef.get().getString(R.string.DEFAULT_API_PATH));
            if (!string2.endsWith("/")) {
                string2 = string2 + "/";
            }
            try {
                str3 = "Synchronization/GetBaseOuList?name=" + URLEncoder.encode(str, "UTF-8");
            } catch (Exception e) {
                Utils.log(e, "Błąd w RegisterActivity: ");
            }
            HttpConnection httpConnection = new HttpConnection();
            try {
                try {
                    httpConnection.open(string2 + str3, HttpConnection.RequestMethod.GET);
                    httpConnection.setHeader("Content-Type", "application/json");
                    httpConnection.setHeader("JWT_REG", Utils.createJwtHeader(str2, Utils.generateSHA(Constants.REG_PASS)));
                } catch (Exception e2) {
                    Utils.log(e2, "Błąd pobierania listy jednostek (request: " + str3 + "): ");
                    if (e2 instanceof NetworkException) {
                        try {
                            if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                                string = new JSONObject(httpConnection.getResponse()).getString("Message");
                            }
                        } catch (Exception e3) {
                            Utils.log(e3, "Błąd w RegisterActivity: ");
                        }
                    }
                }
                if (!httpConnection.execute()) {
                    throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                }
                if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                    return new Pair<>((List) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson(httpConnection.getResponse(), new TypeToken<ArrayList<BaseOrganizationUnit>>() { // from class: pl.net.abakus.eremiza.RegisterActivity.ChooseOuTask.1
                    }.getType()), null);
                }
                httpConnection.close();
                return new Pair<>(null, string);
            } finally {
                httpConnection.close();
            }
        }

        private void showBaseOuDialog(List<BaseOrganizationUnit> list) {
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.activityWeakRef.get(), R.style.AppTheme_Dialog);
            View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_choose_ou, new LinearLayout(contextThemeWrapper));
            AlertDialog.Builder positiveButton = new AlertDialog.Builder(contextThemeWrapper).setView(viewInflate).setTitle(R.string.choose_ou).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.RegisterActivity.ChooseOuTask.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    ChooseOuTask.this.selectBaseOu();
                }
            });
            this.ouListView = (ListView) viewInflate.findViewById(R.id.ouList);
            this.ouMapList = new ArrayList<>();
            for (BaseOrganizationUnit baseOrganizationUnit : list) {
                HashMap map = new HashMap();
                map.put("id", Long.valueOf(baseOrganizationUnit.getId()));
                map.put("orgId", baseOrganizationUnit.getOrgId());
                map.put("name", baseOrganizationUnit.getName());
                map.put("address", baseOrganizationUnit.getAddress());
                this.ouMapList.add(map);
            }
            this.ouListView.setAdapter((ListAdapter) new SimpleAdapter(this.activityWeakRef.get(), this.ouMapList, R.layout.simple_list_item_2_single_choice, new String[]{"name", "address"}, new int[]{android.R.id.text1, android.R.id.text2}));
            this.dialogContainer.setDialog(positiveButton.show());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void selectBaseOu() {
            if (this.ouListView.getCheckedItemPosition() >= 0) {
                Map<String, Object> map = this.ouMapList.get(this.ouListView.getCheckedItemPosition());
                this.orgId = (Long) map.get("orgId");
                this.user.setId(((Long) map.get("id")).longValue());
                this.user.setBsisOuName((String) map.get("name"));
                if (this.orgId != null) {
                    register();
                    return;
                }
                this.dialogContainer.setDialog(new AlertDialog.Builder(this.activityWeakRef.get()).setTitle(R.string.confirmation).setCancelable(false).setMessage("Rejestrując się w systemie e-Remiza oświadczam, że działam za zgodą i wiedzą zarządu " + this.user.getBsisOuName() + ".").setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.RegisterActivity.ChooseOuTask.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ChooseOuTask.this.register();
                    }
                }).create());
                this.dialogContainer.show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void register() {
            ProgressDialog progressDialog = new ProgressDialog(this.activityWeakRef.get());
            progressDialog.setCancelable(false);
            progressDialog.setTitle("Rejestracja");
            progressDialog.setMessage("Trwa rejestracja...");
            this.dialogContainer.setDialog(progressDialog);
            this.dialogContainer.show();
            RegisterActivity.this.new RegisterTask(this.activityWeakRef.get(), this.prefs, this.dialogContainer).execute(new Pair(this.orgId, this.user));
        }
    }

    private class RegisterTask extends AsyncTask<Pair<Long, BaseUser>, Void, Pair<Integer, String>> {
        private final WeakReference<Activity> activityWeakRef;
        private final DialogContainer dialogContainer;
        private Long orgId;
        private final SharedPreferences prefs;
        private BaseUser user;

        public RegisterTask(Activity activity, SharedPreferences sharedPreferences, DialogContainer dialogContainer) {
            this.prefs = sharedPreferences;
            this.dialogContainer = dialogContainer;
            this.activityWeakRef = new WeakReference<>(activity);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        @SafeVarargs
        public final Pair<Integer, String> doInBackground(Pair<Long, BaseUser>... pairArr) {
            this.orgId = (Long) pairArr[0].first;
            this.user = (BaseUser) pairArr[0].second;
            return sendUserRegister();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Pair<Integer, String> pair) {
            String str;
            if (this.activityWeakRef.get() == null || this.activityWeakRef.get().isFinishing()) {
                return;
            }
            this.dialogContainer.dismiss();
            if (((Integer) pair.first).intValue() != 200 && ((Integer) pair.first).intValue() != 204) {
                Toast.makeText(this.activityWeakRef.get(), (CharSequence) pair.second, 1).show();
                return;
            }
            String str2 = "Konto użytkownika " + this.user.getName() + " zostało utworzone w systemie e-Remiza.\n\nAby możliwe było korzystanie z tego konta, konieczne jest ustawienie hasła przy użyciu linku przesłanego na adres " + this.user.getLogin() + ".\n\n";
            if (this.orgId != null) {
                str = str2 + "Jednostka " + this.user.getBsisOuName() + " istnieje już w systemie e-Remiza. Aby możliwe było logowanie się na utworzone konto, musi ono zostać autoryzowane przez administratora systemu e-Remiza w tej jednostce. O autoryzacji system powiadomi w oddzielnej wiadomości e-mail.";
            } else {
                str = str2 + "W systemie e-Remiza utworzono nowe konto dla jednostki " + this.user.getBsisOuName() + ".";
            }
            this.dialogContainer.setDialog(new AlertDialog.Builder(this.activityWeakRef.get()).setTitle(R.string.confirmation).setMessage(str).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.RegisterActivity.RegisterTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (RegisterTask.this.activityWeakRef.get() == null || ((Activity) RegisterTask.this.activityWeakRef.get()).isFinishing()) {
                        return;
                    }
                    ((Activity) RegisterTask.this.activityWeakRef.get()).finish();
                }
            }).show());
        }

        private Pair<Integer, String> sendUserRegister() {
            String string = this.prefs.getString(this.activityWeakRef.get().getString(R.string.API_PATH_SETTING), this.activityWeakRef.get().getString(R.string.DEFAULT_API_PATH));
            if (!string.endsWith("/")) {
                string = string + "/";
            }
            String string2 = "Brak połączenia z serwerem API!";
            HttpConnection httpConnection = new HttpConnection();
            try {
                try {
                    httpConnection.open(string + "User/RegisterUser", HttpConnection.RequestMethod.PUT, 60000);
                    httpConnection.setHeader("Content-Type", "application/json");
                    httpConnection.setHeader("JWT_REG", Utils.createJwtHeader(this.user.getLogin(), Utils.generateSHA(Constants.REG_PASS)));
                    httpConnection.send(new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().toJson(this.user));
                    if (httpConnection.getResponseCode() != 200 && httpConnection.getResponseCode() != 204) {
                        throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                    }
                } catch (Exception e) {
                    Utils.log(e, "Błąd rejestracji użytkownika (request: User/RegisterUser): ");
                    if (e instanceof NetworkException) {
                        try {
                            if (!Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                                string2 = new JSONObject(httpConnection.getResponse()).getString("Message");
                            }
                        } catch (Exception e2) {
                            Utils.log(e2, "Błąd w RegisterActivity: ");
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
