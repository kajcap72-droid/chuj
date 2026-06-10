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
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.SimpleAdapter;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import pl.net.abakus.eremiza.events.ConnectionStateChangedEventObject;
import pl.net.abakus.eremiza.events.IConnectionStateChangedListener;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.AlarmManager;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.AlarmedPerson;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.AlarmingMethod;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;
import pl.net.abakus.eremiza.model.enums.Permission;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmsFragment extends ListFragment {
    private static Alarm navigateAlarm;
    private static boolean showing;
    private AlarmCallbacks activityCallbacks;
    private AlarmManager alarmManager;
    private Button buttonAlarm;
    private Button buttonCombatAlarm;
    private Button buttonCombatProgressBar;
    private Button buttonMore;
    private Button buttonProgressBar;
    private AlertDialog dialog;
    private Handler handler;
    private boolean hasAlarmAddPermisssion;
    private boolean hasTestAddPermisssion;
    private RelativeLayout layoutAlarm;
    private LinearLayout layoutAlarmButtons;
    private RelativeLayout layoutCombatAlarm;
    private LocationManager locationManager;
    private PowerManager powerManager;
    private List<Alarm> alarmList = new ArrayList();
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.3
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(final SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM || syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM_STATUS || syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.ALARM_DELIVERY) {
                AlarmsFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.AlarmsFragment.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        User currentUser = Operations.getInstance().getCurrentUser();
                        if (currentUser != null) {
                            int i = 0;
                            if (syncMessageEventObject.getSyncMessage().getAlarm() != null) {
                                int alarmIndex = AlarmsFragment.this.getAlarmIndex(syncMessageEventObject.getSyncMessage().getAlarm());
                                if (alarmIndex >= 0) {
                                    AlarmsFragment.this.alarmList.remove(alarmIndex);
                                    if (!syncMessageEventObject.getSyncMessage().getAlarm().isDeleted()) {
                                        AlarmsFragment.this.alarmList.add(alarmIndex, syncMessageEventObject.getSyncMessage().getAlarm());
                                    }
                                } else if (!syncMessageEventObject.getSyncMessage().getAlarm().isDeleted() && syncMessageEventObject.getSyncMessage().getAlarm().getOuId() == currentUser.getBsisOuId()) {
                                    AlarmsFragment.this.alarmList.add(0, syncMessageEventObject.getSyncMessage().getAlarm());
                                }
                                i = alarmIndex;
                            } else if (AlarmsFragment.this.getActivity() != null) {
                                AlarmsFragment.this.alarmList = new DatabaseAdapter(AlarmsFragment.this.getActivity()).getAlarmList(currentUser.getBsisOuId(), 3, 0);
                                if (AlarmsFragment.this.alarmList.size() < 3) {
                                    AlarmsFragment.this.buttonMore.setEnabled(false);
                                }
                            }
                            AlarmsFragment.this.reloadAlarmList(i);
                        }
                    }
                });
            }
        }
    };
    private IConnectionStateChangedListener connectionStateChangedListener = new IConnectionStateChangedListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.4
        @Override // pl.net.abakus.eremiza.events.IConnectionStateChangedListener
        public void onConnectionStateChanged(ConnectionStateChangedEventObject connectionStateChangedEventObject) {
            AlarmsFragment.this.layoutAlarmButtons.setVisibility((connectionStateChangedEventObject.isConnected() && (AlarmsFragment.this.hasAlarmAddPermisssion || AlarmsFragment.this.hasTestAddPermisssion)) ? 0 : 8);
        }
    };

    public interface AlarmCallbacks {
        void onShowAlarm(Alarm alarm, Integer num);

        void onShowMapFragment(Alarm alarm, Integer num);
    }

    public AlarmsFragment() {
        showing = false;
        setArguments(new Bundle());
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        showing = false;
        super.onCreate(bundle);
        this.handler = new Handler();
        this.alarmManager = new AlarmManager(this, this.handler);
        this.powerManager = (PowerManager) getActivity().getSystemService("power");
        this.locationManager = (LocationManager) getActivity().getSystemService("location");
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHandlers();
        if (Operations.getInstance().getCurrentUser() != null) {
            this.hasTestAddPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.ALARM_ADD_TEST);
            this.hasAlarmAddPermisssion = Operations.getInstance().getCurrentUser().hasPermission(Permission.ALARM_ADD_ALARM);
            List<Alarm> alarmList = new DatabaseAdapter(getActivity()).getAlarmList(Operations.getInstance().getCurrentUser().getBsisOuId(), 3, 0);
            this.alarmList = alarmList;
            if (alarmList.size() < 3) {
                this.buttonMore.setEnabled(false);
            }
            this.layoutAlarmButtons.setVisibility((Operations.getInstance().isConnected() && (this.hasAlarmAddPermisssion || this.hasTestAddPermisssion)) ? 0 : 8);
            this.layoutAlarm.setVisibility(this.hasAlarmAddPermisssion ? 0 : 8);
            this.layoutCombatAlarm.setVisibility(this.hasTestAddPermisssion ? 0 : 8);
        } else {
            this.layoutAlarmButtons.setVisibility(8);
        }
        reloadAlarmList(0);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
        Operations.getInstance().addConnectionStateChangedListener(this.connectionStateChangedListener);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 9001 && navigateAlarm != null && this.locationManager.isProviderEnabled("gps")) {
            Operations.getInstance().navigateWithDirections(this, navigateAlarm.getGeoPos(), false);
            navigateAlarm = null;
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
            this.activityCallbacks = (AlarmCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement AlarmCallbacks.");
        }
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        showing = true;
        View viewInflate = layoutInflater.inflate(R.layout.fragment_alarms, viewGroup, false);
        this.buttonMore = (Button) viewInflate.findViewById(R.id.buttonMore);
        this.buttonAlarm = (Button) viewInflate.findViewById(R.id.buttonAlarm);
        this.buttonProgressBar = (Button) viewInflate.findViewById(R.id.buttonProgressBar);
        this.buttonCombatAlarm = (Button) viewInflate.findViewById(R.id.buttonCombatAlarm);
        this.buttonCombatProgressBar = (Button) viewInflate.findViewById(R.id.buttonCombatProgressBar);
        this.layoutAlarm = (RelativeLayout) viewInflate.findViewById(R.id.layoutAlarm);
        this.layoutCombatAlarm = (RelativeLayout) viewInflate.findViewById(R.id.layoutCombatAlarm);
        this.layoutAlarmButtons = (LinearLayout) viewInflate.findViewById(R.id.layoutAlarmButtons);
        return viewInflate;
    }

    @Override // android.app.ListFragment
    public void onListItemClick(ListView listView, View view, int i, long j) {
        View view2;
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(getActivity(), R.style.AppTheme_Dialog);
        View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_alarm_view, new LinearLayout(contextThemeWrapper));
        AlertDialog.Builder view3 = new AlertDialog.Builder(contextThemeWrapper).setView(viewInflate);
        TextView textView = (TextView) viewInflate.findViewById(R.id.textViewDateAndTime);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.textViewAddress);
        TextView textView3 = (TextView) viewInflate.findViewById(R.id.textViewKind);
        TextView textView4 = (TextView) viewInflate.findViewById(R.id.textViewDescription);
        TextView textView5 = (TextView) viewInflate.findViewById(R.id.textViewDelivered);
        TextView textView6 = (TextView) viewInflate.findViewById(R.id.textViewConfirmed);
        TextView textView7 = (TextView) viewInflate.findViewById(R.id.textViewDeclined);
        TextView textView8 = (TextView) viewInflate.findViewById(R.id.textViewDriversCatB);
        TextView textView9 = (TextView) viewInflate.findViewById(R.id.textViewDriversCatC);
        TextView textView10 = (TextView) viewInflate.findViewById(R.id.textViewFirstAid);
        TextView textView11 = (TextView) viewInflate.findViewById(R.id.textViewDispatchedBsis);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.imageViewCommanders);
        TableRow tableRow = (TableRow) viewInflate.findViewById(R.id.tableRowDriversCatB);
        TableRow tableRow2 = (TableRow) viewInflate.findViewById(R.id.tableRowDriversCatC);
        Alarm alarm = this.alarmList.get(i);
        textView.setText(this.sdf.format(alarm.getAquired()));
        textView5.setText(Integer.toString(alarm.getDelivered()));
        textView6.setText(Integer.toString(alarm.getConfirmed()));
        textView7.setText(Integer.toString(alarm.getDeclined()));
        textView10.setText(Integer.toString(alarm.getFirstAid()));
        imageView.setImageResource(alarm.getCommanders() > 0 ? R.drawable.apply : R.drawable.error);
        if (alarm.getDrivers() == alarm.getDriversCatC()) {
            tableRow.setVisibility(8);
            tableRow2.setVisibility(0);
            textView9.setText(Integer.toString(alarm.getDriversCatC()));
        } else if (alarm.getDriversCatC() == 0) {
            tableRow2.setVisibility(8);
            tableRow.setVisibility(0);
            textView8.setText(Integer.toString(alarm.getDrivers()));
        } else {
            tableRow2.setVisibility(0);
            tableRow.setVisibility(0);
            textView9.setText(Integer.toString(alarm.getDriversCatC()));
            textView8.setText(Integer.toString(alarm.getDrivers() - alarm.getDriversCatC()));
        }
        if (!Utils.isStringNullOrEmpty(alarm.getAddressNewLine())) {
            textView2.setText(alarm.getAddressNewLine());
        } else {
            textView2.setVisibility(8);
        }
        if (!Utils.isStringNullOrEmpty(alarm.getSubKindShortcut())) {
            textView3.setText(alarm.getSubKindShortcut());
        } else {
            textView3.setVisibility(8);
        }
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().hasPermission(Permission.SHOW_DESCRIPTION) && !Utils.isStringNullOrEmpty(alarm.getDescription())) {
            textView4.setText(alarm.getDescription());
            view2 = viewInflate;
        } else {
            textView4.setVisibility(8);
            view2 = viewInflate;
            view2.findViewById(R.id.textViewDescriptionHeader).setVisibility(8);
        }
        if (!Utils.isStringNullOrEmpty(alarm.getDispatchedBsisName())) {
            textView11.setText(alarm.getDispatchedBsisName());
        } else {
            textView11.setVisibility(8);
            view2.findViewById(R.id.textViewDispatchedBsisHeader).setVisibility(8);
        }
        AlertDialog alertDialogCreate = view3.create();
        this.dialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public void onDestroyView() {
        showing = false;
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
        Operations.getInstance().removeConnectionStateChangedListener(this.connectionStateChangedListener);
        this.alarmManager.dismissDialog();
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
        if (bundle == null || !bundle.containsKey("alarm")) {
            return;
        }
        final Alarm alarm = (Alarm) bundle.getParcelable("alarm");
        if (bundle.containsKey(Constants.USER_SUB_OPTION_ARGS)) {
            if (alarm != null && alarm.getId() != null && this.alarmManager != null) {
                if (bundle.getInt(Constants.USER_SUB_OPTION_ARGS) == 2) {
                    this.alarmManager.sendAlarmStatus(alarm, AlarmNotificationStatus.CONFIRMED);
                    bundle.remove(Constants.USER_SUB_OPTION_ARGS);
                } else if (bundle.getInt(Constants.USER_SUB_OPTION_ARGS) == 3) {
                    this.alarmManager.sendAlarmStatus(alarm, AlarmNotificationStatus.DECLINED);
                    bundle.remove(Constants.USER_SUB_OPTION_ARGS);
                } else if (bundle.getInt(Constants.USER_SUB_OPTION_ARGS) == 4) {
                    if (this.powerManager.isInteractive()) {
                        if (alarm.getLocAccuracy() == LocationAccuracy.LOCALITY || alarm.getLocAccuracy() == LocationAccuracy.STREET || alarm.getLocAccuracy() == LocationAccuracy.NEAREST_ADDRESS_POINT) {
                            this.dialog = new AlertDialog.Builder(getActivity()).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + alarm.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.1
                                @Override // android.content.DialogInterface.OnClickListener
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    if (!Operations.getInstance().navigateWithDirections(AlarmsFragment.this, alarm.getGeoPos(), true)) {
                                        Alarm unused = AlarmsFragment.navigateAlarm = alarm;
                                    } else {
                                        Alarm unused2 = AlarmsFragment.navigateAlarm = null;
                                    }
                                }
                            }).show();
                        } else if (!Operations.getInstance().navigateWithDirections(this, alarm.getGeoPos(), true)) {
                            navigateAlarm = alarm;
                        } else {
                            navigateAlarm = null;
                        }
                        bundle.remove(Constants.USER_SUB_OPTION_ARGS);
                    }
                } else {
                    bundle.remove(Constants.USER_SUB_OPTION_ARGS);
                }
            } else {
                bundle.remove(Constants.USER_SUB_OPTION_ARGS);
            }
        }
        int alarmIndex = getAlarmIndex(alarm);
        if (alarmIndex < 0 || getView() == null) {
            return;
        }
        setSelection(alarmIndex);
    }

    private void setHandlers() {
        this.buttonMore.setOnClickListener(new ButtonMoreOnClickListener());
        this.buttonAlarm.setOnTouchListener(new ButtonAlarmOnTouchListener());
        this.buttonCombatAlarm.setOnTouchListener(new ButtonCombatAlarmOnTouchListener());
        if (Operations.getInstance().getCurrentUser() == null || !Operations.getInstance().getCurrentUser().hasPermission(Permission.ALARM_REPORT)) {
            return;
        }
        getListView().setOnItemLongClickListener(new ListViewOnItemLongClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimationPopOut(final AlarmKind alarmKind) {
        Animation animationLoadAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.progress);
        animationLoadAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.2
            private long tapStart;

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                this.tapStart = System.currentTimeMillis();
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                if (this.tapStart + animation.getDuration() <= System.currentTimeMillis()) {
                    if (alarmKind != AlarmKind.COMBAT_TEST) {
                        AlarmsFragment.this.buttonProgressBar.setVisibility(4);
                    } else {
                        AlarmsFragment.this.buttonCombatProgressBar.setVisibility(4);
                    }
                    AlarmsFragment.this.alarmManager.sendAlarm(true, alarmKind, (String) null);
                }
            }
        });
        if (alarmKind != AlarmKind.COMBAT_TEST) {
            this.buttonProgressBar.setVisibility(0);
            this.buttonProgressBar.startAnimation(animationLoadAnimation);
        } else {
            this.buttonCombatProgressBar.setVisibility(0);
            this.buttonCombatProgressBar.startAnimation(animationLoadAnimation);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadAlarmList(int i) {
        Activity activity = getActivity();
        if (activity != null) {
            ArrayList arrayList = new ArrayList();
            Iterator<Alarm> it = this.alarmList.iterator();
            while (it.hasNext()) {
                addItem(arrayList, it.next());
            }
            setListAdapter(new ColorAdapter(activity, arrayList, R.layout.alarm_list_item, new String[]{DatabaseAdapter.COL_NOTE_TITLE, "info1", "info2", "delivered", DatabaseAdapter.COL_ALARM_CONFIRMED, "driversCatB", "driversCatC", "firstAid"}, new int[]{R.id.textTitle, R.id.textInfo1, R.id.textInfo2, R.id.textDelivered, R.id.textConfirmed, R.id.textDriversCatB, R.id.textDriversCatC, R.id.textFirstAid}));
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
        String str = (Utils.isStringNullOrEmpty(alarm.getTimeCostString()) || alarm.getExpiration().getTime() <= System.currentTimeMillis()) ? "" : "\n" + alarm.getTimeCostString();
        String address = alarm.getAddress();
        if (!Utils.isStringNullOrEmpty(address)) {
            map.put("info1", alarm.getBsisName());
            map.put("info2", address + str);
        } else {
            map.put("info1", alarm.getBsisName());
            map.put("info2", "");
        }
        map.put("delivered", Integer.valueOf(alarm.getDelivered()));
        map.put(DatabaseAdapter.COL_ALARM_CONFIRMED, Integer.valueOf(alarm.getConfirmed()));
        map.put("driversCatB", Integer.valueOf(alarm.getDrivers() - alarm.getDriversCatC()));
        map.put("driversCatC", Integer.valueOf(alarm.getDriversCatC()));
        map.put("firstAid", Integer.valueOf(alarm.getFirstAid()));
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getAlarmIndex(Alarm alarm) {
        if (alarm == null || this.alarmList == null) {
            return -1;
        }
        for (int i = 0; i < this.alarmList.size(); i++) {
            if (Utils.equals(this.alarmList.get(i).getId(), alarm.getId())) {
                return i;
            }
        }
        return -1;
    }

    private class ListViewOnItemLongClickListener implements AdapterView.OnItemLongClickListener {
        private ListViewOnItemLongClickListener() {
        }

        @Override // android.widget.AdapterView.OnItemLongClickListener
        public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long j) {
            if (!Connectivity.isConnected(AlarmsFragment.this.getActivity())) {
                return false;
            }
            AlarmsFragment.this.dialog = new ProgressDialog(AlarmsFragment.this.getActivity());
            AlarmsFragment.this.dialog.setTitle("Ładowanie");
            AlarmsFragment.this.dialog.setMessage("Trwa ładowanie raportu alarmowania...");
            AlarmsFragment.this.dialog.show();
            AlarmsFragment alarmsFragment = AlarmsFragment.this;
            alarmsFragment.new GetAlarmedPeopleTask(alarmsFragment, alarmsFragment.dialog).execute(((Alarm) AlarmsFragment.this.alarmList.get(i)).getId());
            return true;
        }
    }

    private class ButtonMoreOnClickListener implements View.OnClickListener {
        private ButtonMoreOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Connectivity.isConnected(AlarmsFragment.this.getActivity())) {
                AlarmsFragment.this.dialog = new ProgressDialog(AlarmsFragment.this.getActivity());
                AlarmsFragment.this.dialog.setTitle("Ładowanie");
                AlarmsFragment.this.dialog.setMessage("Trwa ładowanie listy alarmów...");
                AlarmsFragment.this.dialog.show();
                AlarmsFragment alarmsFragment = AlarmsFragment.this;
                alarmsFragment.new GetAlarmsTask(alarmsFragment, alarmsFragment.dialog).execute(3, Integer.valueOf(AlarmsFragment.this.alarmList.size()));
                return;
            }
            if (Operations.getInstance().getCurrentUser() != null) {
                List<Alarm> alarmList = new DatabaseAdapter(AlarmsFragment.this.getActivity()).getAlarmList(Operations.getInstance().getCurrentUser().getBsisOuId(), 3, AlarmsFragment.this.alarmList.size());
                if (alarmList.size() > 0) {
                    AlarmsFragment.this.alarmList.addAll(alarmList);
                    AlarmsFragment alarmsFragment2 = AlarmsFragment.this;
                    alarmsFragment2.reloadAlarmList(alarmsFragment2.alarmList.size() - alarmList.size());
                    if (alarmList.size() < 3) {
                        AlarmsFragment.this.buttonMore.setEnabled(false);
                        return;
                    }
                    return;
                }
                Toast.makeText(AlarmsFragment.this.getActivity(), "Brak kolejnych alarmów", 1).show();
                AlarmsFragment.this.buttonMore.setEnabled(false);
            }
        }
    }

    private class ButtonAlarmOnTouchListener implements View.OnTouchListener {
        private ButtonAlarmOnTouchListener() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if (action == 0) {
                AlarmsFragment.this.startAnimationPopOut(AlarmKind.MOBILE);
                return false;
            }
            if (action != 1 && action != 3) {
                return false;
            }
            AlarmsFragment.this.buttonProgressBar.clearAnimation();
            AlarmsFragment.this.buttonProgressBar.setVisibility(4);
            return false;
        }
    }

    private class ButtonCombatAlarmOnTouchListener implements View.OnTouchListener {
        private ButtonCombatAlarmOnTouchListener() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if (action == 0) {
                AlarmsFragment.this.startAnimationPopOut(AlarmKind.COMBAT_TEST);
                return false;
            }
            if (action != 1 && action != 3) {
                return false;
            }
            AlarmsFragment.this.buttonCombatProgressBar.clearAnimation();
            AlarmsFragment.this.buttonCombatProgressBar.setVisibility(4);
            return false;
        }
    }

    private class ButtonMapOnClickListener implements View.OnClickListener {
        private final Alarm alarm;
        private final boolean showLocAccuracyQuestion;

        public ButtonMapOnClickListener(Alarm alarm, boolean z) {
            this.alarm = alarm;
            this.showLocAccuracyQuestion = z;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!this.showLocAccuracyQuestion) {
                AlarmsFragment.this.activityCallbacks.onShowMapFragment(this.alarm, null);
                return;
            }
            AlarmsFragment.this.dialog = new AlertDialog.Builder(AlarmsFragment.this.getActivity()).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + this.alarm.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.ButtonMapOnClickListener.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (AlarmsFragment.this.activityCallbacks != null) {
                        AlarmsFragment.this.activityCallbacks.onShowMapFragment(ButtonMapOnClickListener.this.alarm, null);
                    }
                }
            }).show();
        }
    }

    private class ButtonMapOnLongClickListener implements View.OnLongClickListener {
        private Alarm alarm;
        private final boolean showLocAccuracyQuestion;

        public ButtonMapOnLongClickListener(Alarm alarm, boolean z) {
            this.alarm = alarm;
            this.showLocAccuracyQuestion = z;
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (this.showLocAccuracyQuestion) {
                AlarmsFragment.this.dialog = new AlertDialog.Builder(AlarmsFragment.this.getActivity()).setTitle(R.string.location_warning).setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + this.alarm.getLocAccuracy().toString()).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.AlarmsFragment.ButtonMapOnLongClickListener.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (!Operations.getInstance().navigateWithDirections(AlarmsFragment.this, ButtonMapOnLongClickListener.this.alarm.getGeoPos(), true)) {
                            Alarm unused = AlarmsFragment.navigateAlarm = ButtonMapOnLongClickListener.this.alarm;
                        } else {
                            Alarm unused2 = AlarmsFragment.navigateAlarm = null;
                        }
                    }
                }).show();
            } else if (!Operations.getInstance().navigateWithDirections(AlarmsFragment.this, this.alarm.getGeoPos(), true)) {
                Alarm unused = AlarmsFragment.navigateAlarm = this.alarm;
            } else {
                Alarm unused2 = AlarmsFragment.navigateAlarm = null;
            }
            return true;
        }
    }

    private class ButtonNotificationStatusOnClickListener implements View.OnClickListener {
        private Alarm alarm;
        private AlarmNotificationStatus status;

        public ButtonNotificationStatusOnClickListener(Alarm alarm, AlarmNotificationStatus alarmNotificationStatus) {
            this.alarm = alarm;
            this.status = alarmNotificationStatus;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            AlarmsFragment.this.alarmManager.showSendAlarmStatusDialog(this.alarm, this.status);
        }
    }

    private class GetAlarmsTask extends AsyncTask<Integer, Void, Pair<List<Alarm>, Integer>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetAlarmsTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Pair<List<Alarm>, Integer> doInBackground(Integer... numArr) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.context);
            List<Alarm> alarmList = Operations.getInstance().getAlarmList(numArr[0].intValue(), numArr[1].intValue());
            Integer numValueOf = Integer.valueOf(alarmList.size());
            for (int iIntValue = numValueOf.intValue() - 1; iIntValue >= 0; iIntValue--) {
                try {
                    if (alarmList.get(iIntValue).isValid()) {
                        alarmList.get(iIntValue).setTimeCost(databaseAdapter.getAlarmTimeCost(alarmList.get(iIntValue).getId()));
                        databaseAdapter.saveAlarm(alarmList.get(iIntValue));
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
                if (alarmList.get(iIntValue).isDeleted() || !alarmList.get(iIntValue).isValid()) {
                    alarmList.remove(iIntValue);
                }
            }
            return Pair.create(alarmList, numValueOf);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Pair<List<Alarm>, Integer> pair) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (((Integer) pair.second).intValue() > 0) {
                if (((List) pair.first).size() > 0) {
                    AlarmsFragment.this.alarmList.addAll((Collection) pair.first);
                    AlarmsFragment alarmsFragment = AlarmsFragment.this;
                    alarmsFragment.reloadAlarmList(alarmsFragment.alarmList.size() - ((List) pair.first).size());
                }
                if (((Integer) pair.second).intValue() < 3) {
                    AlarmsFragment.this.buttonMore.setEnabled(false);
                }
            } else {
                Toast.makeText(this.context, "Brak kolejnych alarmów", 1).show();
                AlarmsFragment.this.buttonMore.setEnabled(false);
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class GetAlarmedPeopleTask extends AsyncTask<Long, Void, List<AlarmedPerson>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetAlarmedPeopleTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<AlarmedPerson> doInBackground(Long... lArr) {
            if (lArr[0] != null) {
                return Operations.getInstance().getAlarmedPersonList(lArr[0].longValue());
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<AlarmedPerson> list) {
            GetAlarmedPeopleTask getAlarmedPeopleTask;
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list == null || list.size() <= 0) {
                getAlarmedPeopleTask = this;
            } else {
                ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.context, R.style.AppTheme_Dialog);
                ArrayList arrayList = new ArrayList();
                Iterator<AlarmedPerson> it = list.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    AlarmedPerson next = it.next();
                    HashMap map = new HashMap();
                    String bsisName = next.getBsisName();
                    if (next.isDriver() && next.isCommander()) {
                        bsisName = bsisName + " (KD)";
                    } else if (next.isCommander()) {
                        bsisName = bsisName + " (D)";
                    } else if (next.isDriver()) {
                        bsisName = bsisName + " (K)";
                    }
                    map.put("name", bsisName);
                    map.put("status", next.getStatus());
                    map.put("is_sms", Boolean.valueOf(next.getAlarmMethod() == AlarmingMethod.NONE && next.getMobileDelivered() == null));
                    if (next.getAquired() != null) {
                        map.put("aquired", (next.getStatus() == AlarmNotificationStatus.DELIVERED ? "Dostarczono: " : "") + AlarmsFragment.this.sdf.format(next.getAquired()));
                    } else if (next.getCallTime() != null) {
                        map.put("aquired", "Brak reakcji / odrzucenie");
                    } else {
                        map.put("aquired", "Niedostarczono");
                    }
                    arrayList.add(map);
                }
                getAlarmedPeopleTask = this;
                AlarmsFragment.this.dialog = new AlertDialog.Builder(contextThemeWrapper).setAdapter(getAlarmedPeopleTask.new AlarmedPeopleListAdapter(this.context, arrayList, R.layout.alarmed_person_list_item, new String[]{"name", "aquired"}, new int[]{R.id.textTitle, R.id.textInfo}), null).setTitle(R.string.alarmed_people_report).show();
            }
            AlertDialog alertDialog = getAlarmedPeopleTask.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            getAlarmedPeopleTask.busyDialog.dismiss();
        }

        private class AlarmedPeopleListAdapter extends SimpleAdapter {
            private Drawable confirmedIcon;
            private List<? extends Map<String, ?>> data;
            private Drawable declinedIcon;
            private Drawable notifiedIcon;
            private Drawable smsIcon;

            public AlarmedPeopleListAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
                super(context, list, i, strArr, iArr);
                this.data = list;
                this.smsIcon = ContextCompat.getDrawable(context, R.drawable.sms);
                this.notifiedIcon = ContextCompat.getDrawable(context, R.drawable.question);
                this.declinedIcon = ContextCompat.getDrawable(context, R.drawable.error);
                this.confirmedIcon = ContextCompat.getDrawable(context, R.drawable.apply);
            }

            @Override // android.widget.SimpleAdapter, android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i, view, viewGroup);
                Boolean bool = (Boolean) this.data.get(i).get("is_sms");
                AlarmNotificationStatus alarmNotificationStatus = (AlarmNotificationStatus) this.data.get(i).get("status");
                Drawable drawable = this.notifiedIcon;
                if (alarmNotificationStatus != null) {
                    int i2 = AnonymousClass5.$SwitchMap$pl$net$abakus$eremiza$model$enums$AlarmNotificationStatus[alarmNotificationStatus.ordinal()];
                    if (i2 == 1) {
                        drawable = this.confirmedIcon;
                    } else if (i2 == 2) {
                        drawable = this.declinedIcon;
                    } else if (i2 == 3) {
                        drawable = bool.booleanValue() ? this.smsIcon : this.notifiedIcon;
                    } else {
                        drawable = this.notifiedIcon;
                    }
                }
                ((TextView) view2.findViewById(R.id.textTitle)).setCompoundDrawablesWithIntrinsicBounds((Drawable) null, (Drawable) null, drawable, (Drawable) null);
                ((TextView) view2.findViewById(R.id.textInfo)).setVisibility(this.data.get(i).get("aquired") != null ? 0 : 8);
                return view2;
            }
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.AlarmsFragment$5, reason: invalid class name */
    static /* synthetic */ class AnonymousClass5 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$AlarmNotificationStatus;

        static {
            int[] iArr = new int[AlarmNotificationStatus.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$AlarmNotificationStatus = iArr;
            try {
                iArr[AlarmNotificationStatus.CONFIRMED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$AlarmNotificationStatus[AlarmNotificationStatus.DECLINED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$AlarmNotificationStatus[AlarmNotificationStatus.DELIVERED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private class ColorAdapter extends SimpleAdapter {
        private Drawable alarmCombatIcon;
        private Drawable alarmIcon;
        private Drawable applyIcon;
        private ColorStateList defaultTextColor;
        private Drawable errorIcon;

        public ColorAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
            super(context, list, i, strArr, iArr);
            this.applyIcon = ContextCompat.getDrawable(context, R.drawable.apply);
            this.errorIcon = ContextCompat.getDrawable(context, R.drawable.error);
            this.alarmIcon = ContextCompat.getDrawable(context, R.drawable.alarm_list_item);
            this.alarmCombatIcon = ContextCompat.getDrawable(context, R.drawable.alarm_combat_list_item);
        }

        @Override // android.widget.SimpleAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            int i2;
            View view2 = super.getView(i, view, viewGroup);
            Alarm alarm = (Alarm) AlarmsFragment.this.alarmList.get(i);
            ImageView imageView = (ImageView) view2.findViewById(R.id.imageIcon);
            TextView textView = (TextView) view2.findViewById(R.id.textTitle);
            TextView textView2 = (TextView) view2.findViewById(R.id.textInfo1);
            TextView textView3 = (TextView) view2.findViewById(R.id.textInfo2);
            textView3.setVisibility(!Utils.isStringNullOrEmpty(alarm.getAddress()) ? 0 : 8);
            if (this.defaultTextColor == null) {
                this.defaultTextColor = textView.getTextColors();
            }
            Button button = (Button) view2.findViewById(R.id.buttonMap);
            if (alarm.getLatLong() != null) {
                button.setVisibility(0);
                if (alarm.getLocAccuracy() == LocationAccuracy.LOCALITY || alarm.getLocAccuracy() == LocationAccuracy.STREET || alarm.getLocAccuracy() == LocationAccuracy.NEAREST_ADDRESS_POINT) {
                    button.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.map_small_warning, 0, 0);
                    button.setOnClickListener(AlarmsFragment.this.new ButtonMapOnClickListener(alarm, true));
                    button.setOnLongClickListener(AlarmsFragment.this.new ButtonMapOnLongClickListener(alarm, true));
                } else {
                    button.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.map_small, 0, 0);
                    button.setOnClickListener(AlarmsFragment.this.new ButtonMapOnClickListener(alarm, false));
                    button.setOnLongClickListener(AlarmsFragment.this.new ButtonMapOnLongClickListener(alarm, false));
                }
            } else {
                button.setVisibility(8);
            }
            ((TextView) view2.findViewById(R.id.textConfirmed)).setTextColor(alarm.getConfirmed() > 0 ? Color.rgb(0, 150, 0) : SupportMenu.CATEGORY_MASK);
            TextView textView4 = (TextView) view2.findViewById(R.id.textDriversCatC);
            textView4.setTextColor(alarm.getDrivers() > 0 ? Color.rgb(0, 150, 0) : SupportMenu.CATEGORY_MASK);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView4.getLayoutParams();
            TextView textView5 = (TextView) view2.findViewById(R.id.textDriversCatB);
            textView5.setTextColor(alarm.getDrivers() > 0 ? Color.rgb(0, 150, 0) : SupportMenu.CATEGORY_MASK);
            TextView textView6 = (TextView) view2.findViewById(R.id.textDriversCatCHeader);
            TextView textView7 = (TextView) view2.findViewById(R.id.textDriversCatBHeader);
            if (alarm.getDrivers() == alarm.getDriversCatC()) {
                textView7.setVisibility(8);
                textView5.setVisibility(8);
                i2 = 0;
                textView6.setVisibility(0);
                textView4.setVisibility(0);
                layoutParams.weight = 0.66f;
                textView4.setLayoutParams(layoutParams);
            } else {
                i2 = 0;
                if (alarm.getDriversCatC() == 0) {
                    textView7.setVisibility(0);
                    textView5.setVisibility(0);
                    textView6.setVisibility(8);
                    textView4.setVisibility(8);
                } else {
                    textView7.setVisibility(0);
                    textView5.setVisibility(0);
                    textView6.setVisibility(0);
                    textView4.setVisibility(0);
                    layoutParams.weight = 0.33f;
                    textView4.setLayoutParams(layoutParams);
                }
            }
            ((TextView) view2.findViewById(R.id.textFirstAid)).setTextColor(alarm.getFirstAid() > 0 ? Color.rgb(i2, 150, i2) : -65536);
            ((ImageView) view2.findViewById(R.id.imageCommanders)).setImageDrawable(alarm.getCommanders() > 0 ? this.applyIcon : this.errorIcon);
            Button button2 = (Button) view2.findViewById(R.id.buttonConfirm);
            button2.setOnClickListener(AlarmsFragment.this.new ButtonNotificationStatusOnClickListener(alarm, AlarmNotificationStatus.CONFIRMED));
            Utils.changeButtonColor(button2, Integer.valueOf(Color.rgb(0, 150, 0)));
            Button button3 = (Button) view2.findViewById(R.id.buttonDecline);
            button3.setOnClickListener(AlarmsFragment.this.new ButtonNotificationStatusOnClickListener(alarm, AlarmNotificationStatus.DECLINED));
            Utils.changeButtonColor(button3, Integer.valueOf(SupportMenu.CATEGORY_MASK));
            boolean z = System.currentTimeMillis() >= alarm.getExpiration().getTime();
            view2.findViewById(R.id.layoutCount1).setVisibility((i == 0 || !z) ? 0 : 8);
            view2.findViewById(R.id.layoutCount2).setVisibility((i == 0 || !z) ? 0 : 8);
            if (z) {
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
                button2.setText(R.string.alarm_notification_confirm);
                button3.setText(R.string.alarm_notification_decline);
            } else {
                imageView.setImageDrawable(this.alarmCombatIcon);
                button2.setText(R.string.combat_test_notification_confirm);
                button3.setText(R.string.combat_test_notification_decline);
            }
            if (!z && ((alarm.getStatus() == AlarmNotificationStatus.NOTIFIED || alarm.getStatus() == AlarmNotificationStatus.DELIVERED) && Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisKind() != BsisKind.VEHICLE)) {
                view2.findViewById(R.id.layoutConfirmation).setVisibility(0);
                return view2;
            }
            view2.findViewById(R.id.layoutConfirmation).setVisibility(8);
            return view2;
        }
    }
}
