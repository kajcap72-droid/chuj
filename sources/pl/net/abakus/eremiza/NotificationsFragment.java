package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ListFragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationsFragment extends ListFragment {
    private static Alarm navigateNotification;
    private static boolean showing;
    private NotificationsCallbacks activityCallbacks;
    private Button buttonMore;
    private AlertDialog dialog;
    private Handler handler;
    private LocationManager locationManager;
    private List<Alarm> notificationList = new ArrayList();
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.NotificationsFragment.1
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(final SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM) {
                NotificationsFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.NotificationsFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        User currentUser = Operations.getInstance().getCurrentUser();
                        if (currentUser != null) {
                            if (syncMessageEventObject.getSyncMessage().getAlarm() == null) {
                                if (NotificationsFragment.this.getActivity() != null) {
                                    NotificationsFragment.this.notificationList = new DatabaseAdapter(NotificationsFragment.this.getActivity()).getCcNotificationList(currentUser.getBsisOuId(), currentUser.getBsisId(), 5, 0);
                                    if (NotificationsFragment.this.notificationList.size() < 5) {
                                        NotificationsFragment.this.buttonMore.setEnabled(false);
                                    }
                                    NotificationsFragment.this.reloadNotificationList(0);
                                    return;
                                }
                                return;
                            }
                            if (syncMessageEventObject.getSyncMessage().getAlarm().getOuId() != currentUser.getBsisOuId()) {
                                int notificationIndex = NotificationsFragment.this.getNotificationIndex(syncMessageEventObject.getSyncMessage().getAlarm());
                                if (notificationIndex >= 0) {
                                    NotificationsFragment.this.notificationList.remove(notificationIndex);
                                    if (!syncMessageEventObject.getSyncMessage().getAlarm().isDeleted()) {
                                        NotificationsFragment.this.notificationList.add(notificationIndex, syncMessageEventObject.getSyncMessage().getAlarm());
                                    }
                                } else if (!syncMessageEventObject.getSyncMessage().getAlarm().isDeleted()) {
                                    NotificationsFragment.this.notificationList.add(0, syncMessageEventObject.getSyncMessage().getAlarm());
                                }
                                NotificationsFragment.this.reloadNotificationList(notificationIndex);
                            }
                        }
                    }
                });
            }
        }
    };

    public interface NotificationsCallbacks {
        void onShowMapFragment(Alarm alarm, Integer num);

        void onShowNotification(Alarm alarm, Integer num);
    }

    public NotificationsFragment() {
        showing = false;
        setArguments(new Bundle());
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        showing = false;
        super.onCreate(bundle);
        this.handler = new Handler();
        this.locationManager = (LocationManager) getActivity().getSystemService("location");
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHandlers();
        if (Operations.getInstance().getCurrentUser() != null) {
            List<Alarm> ccNotificationList = new DatabaseAdapter(getActivity()).getCcNotificationList(Operations.getInstance().getCurrentUser().getBsisOuId(), Operations.getInstance().getCurrentUser().getBsisId(), 5, 0);
            this.notificationList = ccNotificationList;
            if (ccNotificationList.size() < 5) {
                this.buttonMore.setEnabled(false);
            }
        }
        reloadNotificationList(0);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 9001 && navigateNotification != null && this.locationManager.isProviderEnabled("gps")) {
            Operations.getInstance().navigateWithDirections(this, navigateNotification.getGeoPos(), false);
            navigateNotification = null;
        }
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        loadFromArguments(getArguments());
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NotificationsCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NotificationsCallbacks.");
        }
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        showing = true;
        View viewInflate = layoutInflater.inflate(R.layout.fragment_notifications, viewGroup, false);
        this.buttonMore = (Button) viewInflate.findViewById(R.id.buttonMore);
        return viewInflate;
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

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    public static boolean isShowing() {
        return showing;
    }

    public void loadFromArguments(Bundle bundle) {
        int notificationIndex;
        if (bundle == null || !bundle.containsKey(Constants.NOTIFICATION_INTENT) || (notificationIndex = getNotificationIndex((Alarm) bundle.getParcelable(Constants.NOTIFICATION_INTENT))) < 0 || getView() == null) {
            return;
        }
        setSelection(notificationIndex);
    }

    private void setHandlers() {
        this.buttonMore.setOnClickListener(new ButtonMoreOnClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadNotificationList(int i) {
        Activity activity = getActivity();
        if (activity != null) {
            ArrayList arrayList = new ArrayList();
            Iterator<Alarm> it = this.notificationList.iterator();
            while (it.hasNext()) {
                addItem(arrayList, it.next());
            }
            setListAdapter(new ColorAdapter(activity, arrayList, R.layout.notification_list_item, new String[]{DatabaseAdapter.COL_NOTE_TITLE, "info1", "info2", "desc"}, new int[]{R.id.textTitle, R.id.textInfo1, R.id.textInfo2, R.id.textDescription}));
            if (getView() != null) {
                setSelection(i);
            }
        }
    }

    private void addItem(List<Map<String, Object>> list, Alarm alarm) {
        HashMap map = new HashMap();
        String subKindShortcut = alarm.getSubKindShortcut();
        if (!Utils.isStringNullOrEmpty(subKindShortcut)) {
            map.put(DatabaseAdapter.COL_NOTE_TITLE, this.sdf.format(alarm.getAquired()) + " (" + subKindShortcut + ")");
        } else {
            map.put(DatabaseAdapter.COL_NOTE_TITLE, this.sdf.format(alarm.getAquired()));
        }
        String address = alarm.getAddress();
        if (!Utils.isStringNullOrEmpty(address)) {
            map.put("info1", alarm.getOuName());
            map.put("info2", address);
        } else {
            map.put("info1", alarm.getOuName());
            map.put("info2", "");
        }
        if (!Utils.isStringNullOrEmpty(alarm.getDescription())) {
            map.put("desc", alarm.getDescription());
        } else {
            map.put("desc", "");
        }
        map.put("desc", alarm.getDescription());
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getNotificationIndex(Alarm alarm) {
        if (alarm == null || this.notificationList == null) {
            return -1;
        }
        for (int i = 0; i < this.notificationList.size(); i++) {
            if (Utils.equals(this.notificationList.get(i).getId(), alarm.getId())) {
                return i;
            }
        }
        return -1;
    }

    private class ButtonMoreOnClickListener implements View.OnClickListener {
        private ButtonMoreOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Operations.getInstance().getCurrentUser() != null) {
                if (Connectivity.isConnected(NotificationsFragment.this.getActivity())) {
                    NotificationsFragment.this.dialog = new ProgressDialog(NotificationsFragment.this.getActivity());
                    NotificationsFragment.this.dialog.setTitle("Ładowanie");
                    NotificationsFragment.this.dialog.setMessage("Trwa ładowanie listy powiadomień...");
                    NotificationsFragment.this.dialog.show();
                    NotificationsFragment notificationsFragment = NotificationsFragment.this;
                    notificationsFragment.new GetNotificationsTask(notificationsFragment, notificationsFragment.dialog, Operations.getInstance().getCurrentUser()).execute(5, Integer.valueOf(NotificationsFragment.this.notificationList.size()));
                    return;
                }
                List<Alarm> ccNotificationList = new DatabaseAdapter(NotificationsFragment.this.getActivity()).getCcNotificationList(Operations.getInstance().getCurrentUser().getBsisOuId(), Operations.getInstance().getCurrentUser().getBsisId(), 5, NotificationsFragment.this.notificationList.size());
                if (ccNotificationList.size() > 0) {
                    NotificationsFragment.this.notificationList.addAll(ccNotificationList);
                    NotificationsFragment notificationsFragment2 = NotificationsFragment.this;
                    notificationsFragment2.reloadNotificationList(notificationsFragment2.notificationList.size() - ccNotificationList.size());
                    if (ccNotificationList.size() < 5) {
                        NotificationsFragment.this.buttonMore.setEnabled(false);
                        return;
                    }
                    return;
                }
                Toast.makeText(NotificationsFragment.this.getActivity(), "Brak kolejnych powiadomień", 1).show();
                NotificationsFragment.this.buttonMore.setEnabled(false);
            }
        }
    }

    private class ButtonMapOnClickListener implements View.OnClickListener {
        private Alarm notification;
        private final boolean showLocAccuracyQuestion;

        public ButtonMapOnClickListener(Alarm alarm, boolean z) {
            this.notification = alarm;
            this.showLocAccuracyQuestion = z;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!this.showLocAccuracyQuestion) {
                NotificationsFragment.this.activityCallbacks.onShowMapFragment(this.notification, null);
                return;
            }
            NotificationsFragment.this.dialog = new AlertDialog.Builder(NotificationsFragment.this.getActivity()).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + this.notification.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.NotificationsFragment.ButtonMapOnClickListener.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (NotificationsFragment.this.activityCallbacks != null) {
                        NotificationsFragment.this.activityCallbacks.onShowMapFragment(ButtonMapOnClickListener.this.notification, null);
                    }
                }
            }).show();
        }
    }

    private class ButtonMapOnLongClickListener implements View.OnLongClickListener {
        private Alarm notification;
        private final boolean showLocAccuracyQuestion;

        public ButtonMapOnLongClickListener(Alarm alarm, boolean z) {
            this.notification = alarm;
            this.showLocAccuracyQuestion = z;
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (this.showLocAccuracyQuestion) {
                NotificationsFragment.this.dialog = new AlertDialog.Builder(NotificationsFragment.this.getActivity()).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + this.notification.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.NotificationsFragment.ButtonMapOnLongClickListener.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (!Operations.getInstance().navigateWithDirections(NotificationsFragment.this, ButtonMapOnLongClickListener.this.notification.getGeoPos(), true)) {
                            Alarm unused = NotificationsFragment.navigateNotification = ButtonMapOnLongClickListener.this.notification;
                        } else {
                            Alarm unused2 = NotificationsFragment.navigateNotification = null;
                        }
                    }
                }).show();
            } else if (!Operations.getInstance().navigateWithDirections(NotificationsFragment.this, this.notification.getGeoPos(), true)) {
                Alarm unused = NotificationsFragment.navigateNotification = this.notification;
            } else {
                Alarm unused2 = NotificationsFragment.navigateNotification = null;
            }
            return true;
        }
    }

    private class GetNotificationsTask extends AsyncTask<Integer, Void, List<Alarm>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final User currentUser;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetNotificationsTask(Fragment fragment, AlertDialog alertDialog, User user) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.currentUser = user;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<Alarm> doInBackground(Integer... numArr) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.context);
            List<Alarm> ccNotificationList = Operations.getInstance().getCcNotificationList(numArr[0].intValue(), numArr[1].intValue());
            for (int size = ccNotificationList.size() - 1; size >= 0; size--) {
                try {
                    if (ccNotificationList.get(size).isValid()) {
                        ccNotificationList.get(size).setStatus(AlarmNotificationStatus.DELIVERED);
                        ccNotificationList.get(size).setBsisId(Long.valueOf(this.currentUser.getBsisId()));
                        databaseAdapter.saveAlarm(ccNotificationList.get(size));
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
                if (ccNotificationList.get(size).isDeleted() || !ccNotificationList.get(size).isValid()) {
                    ccNotificationList.remove(size);
                }
            }
            return ccNotificationList;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<Alarm> list) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list.size() > 0) {
                NotificationsFragment.this.notificationList.addAll(list);
                NotificationsFragment notificationsFragment = NotificationsFragment.this;
                notificationsFragment.reloadNotificationList(notificationsFragment.notificationList.size() - list.size());
                if (list.size() < 5) {
                    NotificationsFragment.this.buttonMore.setEnabled(false);
                }
            } else {
                Toast.makeText(this.context, "Brak kolejnych powiadomień", 1).show();
                NotificationsFragment.this.buttonMore.setEnabled(false);
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class ColorAdapter extends SimpleAdapter {
        private Drawable alarmCombatIcon;
        private Drawable alarmIcon;
        private ColorStateList defaultTextColor;

        public ColorAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
            super(context, list, i, strArr, iArr);
            this.alarmIcon = ContextCompat.getDrawable(context, R.drawable.alarm_list_item);
            this.alarmCombatIcon = ContextCompat.getDrawable(context, R.drawable.alarm_combat_list_item);
        }

        @Override // android.widget.SimpleAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            View view2 = super.getView(i, view, viewGroup);
            Alarm alarm = (Alarm) NotificationsFragment.this.notificationList.get(i);
            ImageView imageView = (ImageView) view2.findViewById(R.id.imageIcon);
            TextView textView = (TextView) view2.findViewById(R.id.textTitle);
            TextView textView2 = (TextView) view2.findViewById(R.id.textInfo1);
            TextView textView3 = (TextView) view2.findViewById(R.id.textInfo2);
            textView3.setVisibility(!Utils.isStringNullOrEmpty(alarm.getAddress()) ? 0 : 8);
            ((TextView) view2.findViewById(R.id.textDescription)).setVisibility(!Utils.isStringNullOrEmpty(alarm.getDescription()) ? 0 : 8);
            if (this.defaultTextColor == null) {
                this.defaultTextColor = textView.getTextColors();
            }
            Button button = (Button) view2.findViewById(R.id.buttonMap);
            if (alarm.getLatLong() != null) {
                button.setVisibility(0);
                if (alarm.getLocAccuracy() == LocationAccuracy.LOCALITY || alarm.getLocAccuracy() == LocationAccuracy.STREET || alarm.getLocAccuracy() == LocationAccuracy.NEAREST_ADDRESS_POINT) {
                    button.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.map_small_warning, 0, 0);
                    button.setOnClickListener(NotificationsFragment.this.new ButtonMapOnClickListener(alarm, true));
                    button.setOnLongClickListener(NotificationsFragment.this.new ButtonMapOnLongClickListener(alarm, true));
                } else {
                    button.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.map_small, 0, 0);
                    button.setOnClickListener(NotificationsFragment.this.new ButtonMapOnClickListener(alarm, false));
                    button.setOnLongClickListener(NotificationsFragment.this.new ButtonMapOnLongClickListener(alarm, false));
                }
            } else {
                button.setVisibility(8);
            }
            if (System.currentTimeMillis() >= alarm.getExpiration().getTime()) {
                textView.setTextColor(this.defaultTextColor);
                textView2.setTextColor(this.defaultTextColor);
                textView3.setTextColor(this.defaultTextColor);
            } else if (alarm.getKind() != AlarmKind.COMBAT_TEST) {
                textView.setTextColor(SupportMenu.CATEGORY_MASK);
                textView2.setTextColor(SupportMenu.CATEGORY_MASK);
                textView3.setTextColor(SupportMenu.CATEGORY_MASK);
            } else {
                textView.setTextColor(-16776961);
                textView2.setTextColor(-16776961);
                textView3.setTextColor(-16776961);
            }
            if (alarm.getKind() != AlarmKind.COMBAT_TEST) {
                imageView.setImageDrawable(this.alarmIcon);
                return view2;
            }
            imageView.setImageDrawable(this.alarmCombatIcon);
            return view2;
        }
    }
}
