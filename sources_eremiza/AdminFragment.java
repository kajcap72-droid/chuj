package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ListFragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import androidx.core.internal.view.SupportMenu;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import pl.net.abakus.eremiza.NavigationDrawerFragment;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.ApiGetResponse;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.BaseUser;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class AdminFragment extends ListFragment {
    private static boolean showing;
    private NavigationDrawerFragment.NavigationDrawerCallbacks activityCallbacks;
    private AlertDialog dialog;
    private Handler handler;
    private List<BaseUser> userList = new ArrayList();
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.AdminFragment.1
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(final SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() != SyncKind.NEW_USER || syncMessageEventObject.getSyncMessage().getUser() == null) {
                return;
            }
            AdminFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.AdminFragment.1.1
                @Override // java.lang.Runnable
                public void run() {
                    int userIndex = AdminFragment.this.getUserIndex(syncMessageEventObject.getSyncMessage().getUser());
                    if (userIndex >= 0) {
                        AdminFragment.this.userList.remove(userIndex);
                        if (!syncMessageEventObject.getSyncMessage().getUser().isDeleted()) {
                            AdminFragment.this.userList.add(userIndex, syncMessageEventObject.getSyncMessage().getUser());
                        }
                    } else if (!syncMessageEventObject.getSyncMessage().getUser().isDeleted()) {
                        AdminFragment.this.userList.add(0, syncMessageEventObject.getSyncMessage().getUser());
                    }
                    AdminFragment.this.reloadUserList(userIndex);
                }
            });
        }
    };

    public AdminFragment() {
        showing = false;
        setArguments(new Bundle());
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        showing = false;
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        this.handler = new Handler();
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
        loadUserList(false);
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        loadFromArguments(getArguments());
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        showing = true;
        return layoutInflater.inflate(R.layout.fragment_admin, viewGroup, false);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.refresh, menu);
        menu.findItem(R.id.action_refresh).setVisible(Connectivity.isConnected(getActivity()));
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_refresh) {
            loadUserList(true);
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public void onDestroyView() {
        showing = false;
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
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

    public static boolean isShowing() {
        return showing;
    }

    public void loadFromArguments(Bundle bundle) {
        int userIndex;
        if (bundle == null || !bundle.containsKey(Constants.NEW_USER_INTENT) || (userIndex = getUserIndex((BaseUser) bundle.getParcelable(Constants.NEW_USER_INTENT))) < 0 || getView() == null) {
            return;
        }
        setSelection(userIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadUserList(boolean z) {
        if (Connectivity.isConnected(getActivity())) {
            ProgressDialog progressDialog = new ProgressDialog(getActivity());
            this.dialog = progressDialog;
            progressDialog.setTitle("Ładowanie");
            this.dialog.setMessage("Trwa ładowanie listy użytkowników...");
            this.dialog.show();
            new GetUsersTask(this, this.dialog).execute(Boolean.valueOf(z));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadUserList(int i) {
        Activity activity = getActivity();
        if (activity != null) {
            ArrayList arrayList = new ArrayList();
            Iterator<BaseUser> it = this.userList.iterator();
            while (it.hasNext()) {
                addItem(arrayList, it.next());
            }
            setListAdapter(new UserAdapter(activity, arrayList, R.layout.new_user_list_item, new String[]{"org", "name", "phone"}, new int[]{R.id.textViewOrgName, R.id.textViewUserName, R.id.textViewPhoneNumber}));
            if (getView() != null) {
                setSelection(i);
            }
        }
    }

    private void addItem(List<Map<String, Object>> list, BaseUser baseUser) {
        HashMap map = new HashMap();
        map.put("org", baseUser.getOrgName());
        map.put("name", baseUser.getName() + " (" + baseUser.getLogin() + ")");
        map.put("phone", baseUser.getPhoneNumber());
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getUserIndex(BaseUser baseUser) {
        if (baseUser == null || this.userList == null) {
            return -1;
        }
        for (int i = 0; i < this.userList.size(); i++) {
            if (Utils.equals(Long.valueOf(this.userList.get(i).getId()), Long.valueOf(baseUser.getId()))) {
                return i;
            }
        }
        return -1;
    }

    private class ButtonAuthorizeUserOnClickListener implements View.OnClickListener {
        private BaseUser user;

        public ButtonAuthorizeUserOnClickListener(BaseUser baseUser) {
            this.user = baseUser;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Connectivity.isConnected(AdminFragment.this.getActivity())) {
                ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(AdminFragment.this.getActivity(), R.style.AppTheme_Dialog);
                View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
                AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
                builder.setView(viewInflate);
                builder.setCancelable(false).setTitle(R.string.confirmation).setMessage("Czy na pewno chcesz zautoryzować użytkownika \"" + this.user.getName() + "\"?");
                AdminFragment.this.dialog = builder.create();
                ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.AdminFragment.ButtonAuthorizeUserOnClickListener.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (AdminFragment.this.dialog.isShowing()) {
                            AdminFragment.this.dialog.dismiss();
                        }
                        ButtonAuthorizeUserOnClickListener.this.user.setAuthorized(true);
                        AdminFragment.this.dialog = new ProgressDialog(AdminFragment.this.getActivity());
                        AdminFragment.this.dialog.setTitle("Autoryzacja");
                        AdminFragment.this.dialog.setMessage("Trwa autoryzacja użytkownika...");
                        AdminFragment.this.dialog.show();
                        AdminFragment.this.new SaveUserTask(AdminFragment.this, AdminFragment.this.dialog).execute(ButtonAuthorizeUserOnClickListener.this.user);
                    }
                });
                ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.AdminFragment.ButtonAuthorizeUserOnClickListener.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (AdminFragment.this.dialog.isShowing()) {
                            AdminFragment.this.dialog.dismiss();
                        }
                    }
                });
                AdminFragment.this.dialog.show();
            } else {
                Toast.makeText(AdminFragment.this.getActivity(), "Brak połączenia z API!\nProszę spróbować później...", 1).show();
            }
            Operations.getInstance().clearNotification(6);
        }
    }

    private class ButtonRejectUserOnClickListener implements View.OnClickListener {
        private BaseUser user;

        public ButtonRejectUserOnClickListener(BaseUser baseUser) {
            this.user = baseUser;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Connectivity.isConnected(AdminFragment.this.getActivity())) {
                ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(AdminFragment.this.getActivity(), R.style.AppTheme_Dialog);
                View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
                AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
                builder.setView(viewInflate);
                builder.setCancelable(false).setTitle(R.string.confirmation).setMessage("Czy na pewno chcesz odrzucić użytkownika \"" + this.user.getName() + "\"?");
                AdminFragment.this.dialog = builder.create();
                ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.AdminFragment.ButtonRejectUserOnClickListener.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (AdminFragment.this.dialog.isShowing()) {
                            AdminFragment.this.dialog.dismiss();
                        }
                        ButtonRejectUserOnClickListener.this.user.setDeleted(true);
                        AdminFragment.this.dialog = new ProgressDialog(AdminFragment.this.getActivity());
                        AdminFragment.this.dialog.setTitle("Odrzucanie");
                        AdminFragment.this.dialog.setMessage("Trwa odrzucanie użytkownika...");
                        AdminFragment.this.dialog.show();
                        AdminFragment.this.new SaveUserTask(AdminFragment.this, AdminFragment.this.dialog).execute(ButtonRejectUserOnClickListener.this.user);
                    }
                });
                ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.AdminFragment.ButtonRejectUserOnClickListener.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (AdminFragment.this.dialog.isShowing()) {
                            AdminFragment.this.dialog.dismiss();
                        }
                    }
                });
                AdminFragment.this.dialog.show();
            } else {
                Toast.makeText(AdminFragment.this.getActivity(), "Brak połączenia z API!\nProszę spróbować później...", 1).show();
            }
            Operations.getInstance().clearNotification(6);
        }
    }

    private class GetUsersTask extends AsyncTask<Boolean, Void, List<BaseUser>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private boolean force;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetUsersTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<BaseUser> doInBackground(Boolean... boolArr) {
            boolean z = false;
            this.force = (boolArr == null || boolArr.length <= 0) ? false : boolArr[0].booleanValue();
            ApiGetResponse apiGetResponse = new ApiGetResponse();
            List<BaseUser> unauthorizedUserList = Operations.getInstance().getUnauthorizedUserList(apiGetResponse);
            SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(this.context).edit();
            String string = this.context.getString(R.string.ADMIN_WARNING_SETTING);
            if (unauthorizedUserList != null && unauthorizedUserList.size() > 0) {
                z = true;
            }
            editorEdit.putBoolean(string, z).commit();
            if (apiGetResponse.getResult() == ApiSendStatus.API_CONFLICT) {
                return null;
            }
            return unauthorizedUserList;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<BaseUser> list) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list == null) {
                if (AdminFragment.this.activityCallbacks != null) {
                    AdminFragment.this.activityCallbacks.onShowPreviousFragment();
                }
            } else if (list.size() > 0 || this.force) {
                AdminFragment.this.userList = list;
                AdminFragment.this.reloadUserList(0);
            } else {
                Toast.makeText(this.context, "Brak niezautoryzowanych użytkowników", 1).show();
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class SaveUserTask extends AsyncTask<BaseUser, Void, ApiSendStatus> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;
        private BaseUser user;

        public SaveUserTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(BaseUser... baseUserArr) {
            this.user = baseUserArr[0];
            ApiSendStatus apiSendStatusSendUser = Operations.getInstance().sendUser(this.user);
            if (apiSendStatusSendUser == ApiSendStatus.OK && AdminFragment.this.userList != null && AdminFragment.this.userList.size() == 1) {
                PreferenceManager.getDefaultSharedPreferences(this.context).edit().putBoolean(this.context.getString(R.string.ADMIN_WARNING_SETTING), false).commit();
            }
            return apiSendStatusSendUser;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (apiSendStatus == ApiSendStatus.OK) {
                int userIndex = AdminFragment.this.getUserIndex(this.user);
                AdminFragment.this.userList.remove(this.user);
                AdminFragment.this.reloadUserList(userIndex - 1);
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            if (apiSendStatus == ApiSendStatus.API_CONFLICT) {
                if (AdminFragment.this.activityCallbacks != null) {
                    AdminFragment.this.activityCallbacks.onShowPreviousFragment();
                }
            } else if (apiSendStatus != ApiSendStatus.OK) {
                if (this.user.getAuthorized() && !this.user.isDeleted()) {
                    Toast.makeText(AdminFragment.this.getActivity(), "Błąd autoryzacji użytkownika!\nLista użytkowników została przeładowana...", 1).show();
                } else if (!this.user.getAuthorized() && this.user.isDeleted()) {
                    Toast.makeText(AdminFragment.this.getActivity(), "Błąd usuwania użytkownika!\nLista użytkowników została przeładowana...", 1).show();
                }
                AdminFragment.this.loadUserList(true);
            }
        }
    }

    private class UserAdapter extends SimpleAdapter {
        public UserAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
            super(context, list, i, strArr, iArr);
        }

        @Override // android.widget.SimpleAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            View view2 = super.getView(i, view, viewGroup);
            BaseUser baseUser = (BaseUser) AdminFragment.this.userList.get(i);
            ((LinearLayout) view2.findViewById(R.id.layoutPhoneNumber)).setVisibility(Utils.isStringNullOrEmpty(baseUser.getPhoneNumber()) ? 8 : 0);
            Button button = (Button) view2.findViewById(R.id.buttonAuthorize);
            button.setOnClickListener(AdminFragment.this.new ButtonAuthorizeUserOnClickListener(baseUser));
            Utils.changeButtonColor(button, Integer.valueOf(Color.rgb(0, 150, 0)));
            Button button2 = (Button) view2.findViewById(R.id.buttonReject);
            button2.setOnClickListener(AdminFragment.this.new ButtonRejectUserOnClickListener(baseUser));
            Utils.changeButtonColor(button2, Integer.valueOf(SupportMenu.CATEGORY_MASK));
            return view2;
        }
    }
}
