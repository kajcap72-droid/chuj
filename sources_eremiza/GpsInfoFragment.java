package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.app.Fragment;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.google.android.material.card.MaterialCardViewHelper;
import java.io.File;
import java.io.FilenameFilter;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import pl.net.abakus.eremiza.events.ILocationReceivedListener;
import pl.net.abakus.eremiza.events.LocationEventObject;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.map.GeocoderAbakus;
import pl.net.abakus.eremiza.model.enums.BsisKind;

/* JADX INFO: loaded from: classes2.dex */
public class GpsInfoFragment extends Fragment {
    private GpsInfoCallbacks activityCallbacks;
    private Button buttonFindAddress;
    private Button buttonGpxRecordings;
    private Button buttonLocalizationReporting;
    private Location currentGpsData;
    private AlertDialog dialog;
    private Handler handler;
    private LocationManager locationManager;
    private SharedPreferences prefs;
    private TextView textViewAccuracy;
    private TextView textViewAltitude;
    private TextView textViewBearing;
    private TextView textViewGpsTime;
    private TextView textViewLatitude;
    private TextView textViewLongitude;
    private TextView textViewProvider;
    private TextView textViewSpeed;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyyyy", Locale.getDefault());
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
    private ILocationReceivedListener locationReceivedListener = new ILocationReceivedListener() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.1
        @Override // pl.net.abakus.eremiza.events.ILocationReceivedListener
        public void onLocationReceived(final LocationEventObject locationEventObject) {
            GpsInfoFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.1.1
                @Override // java.lang.Runnable
                public void run() {
                    if (!GpsInfoFragment.this.isAdded() || locationEventObject.getGpsData() == null) {
                        return;
                    }
                    GpsInfoFragment.this.fillGpsData(locationEventObject.getGpsData());
                }
            });
        }
    };

    public interface GpsInfoCallbacks {
        void onShowMapFragment(File file, Integer num);
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.handler = new Handler();
        this.prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        this.locationManager = (LocationManager) getActivity().getSystemService("location");
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        if (Operations.getInstance().getCurrentLocation() != null) {
            fillGpsData(Operations.getInstance().getCurrentLocation());
        }
        setHandlers();
        Operations.getInstance().addLocationReceivedListener(this.locationReceivedListener);
        int locationReportingState = Operations.getInstance().getLocationReportingState();
        this.buttonLocalizationReporting.setText((this.prefs.getBoolean(getString(R.string.STANDBY_POSITION_REPORTING_SETTING), false) && locationReportingState == 0) ? R.string.localization_reporting_standby : (locationReportingState == 1 || locationReportingState == 3) ? R.string.localization_reporting_off : R.string.localization_reporting_on);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (GpsInfoCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement GpsInfoCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.buttonLocalizationReporting.setVisibility((Operations.getInstance().getCurrentUser() == null || Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE || !this.prefs.getBoolean(getString(R.string.LOCALIZE_SETTING), true)) ? 8 : 0);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 9000 && this.locationManager.isProviderEnabled("gps")) {
            Operations.getInstance().startGpxRecording(false);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_gps_info, viewGroup, false);
        this.buttonFindAddress = (Button) viewInflate.findViewById(R.id.buttonFindAddress);
        this.buttonGpxRecordings = (Button) viewInflate.findViewById(R.id.buttonGpxRecordings);
        this.buttonLocalizationReporting = (Button) viewInflate.findViewById(R.id.buttonLocalizationReporting);
        this.textViewLatitude = (TextView) viewInflate.findViewById(R.id.textViewLatitude);
        this.textViewLongitude = (TextView) viewInflate.findViewById(R.id.textViewLongitude);
        this.textViewSpeed = (TextView) viewInflate.findViewById(R.id.textViewSpeed);
        this.textViewAltitude = (TextView) viewInflate.findViewById(R.id.textViewAltitude);
        this.textViewBearing = (TextView) viewInflate.findViewById(R.id.textViewBearing);
        this.textViewProvider = (TextView) viewInflate.findViewById(R.id.textViewProvider);
        this.textViewAccuracy = (TextView) viewInflate.findViewById(R.id.textViewAccuracy);
        this.textViewGpsTime = (TextView) viewInflate.findViewById(R.id.textViewGpsTime);
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        Operations.getInstance().removeLocationReceivedListener(this.locationReceivedListener);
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

    private void setHandlers() {
        this.buttonFindAddress.setOnClickListener(new ButtonFindAddressOnClickListener());
        this.buttonGpxRecordings.setOnClickListener(new ButtonGpxRecordingsOnClickListener());
        this.buttonLocalizationReporting.setOnClickListener(new ButtonLocalizationReportingOnClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillGpsData(Location location) {
        this.currentGpsData = location;
        this.textViewLatitude.setText(Utils.coordinatesDoubleToString(location.getLatitude()));
        this.textViewLongitude.setText(Utils.coordinatesDoubleToString(location.getLongitude()));
        this.textViewSpeed.setText(Double.toString(Utils.round(((double) location.getSpeed()) * 3.6d, 2)) + " km/h");
        this.textViewAltitude.setText(Double.toString(Utils.round(location.getAltitude(), 2)) + " m.n.p.m");
        this.textViewBearing.setText(Double.toString(Utils.round(location.getBearing(), 2)) + "°");
        this.textViewProvider.setText("gps".equals(location.getProvider()) ? "GPS" : "Sieć komórkowa");
        this.textViewAccuracy.setText(Float.toString(location.getAccuracy()) + " m");
        if (this.dateFormat.format(Calendar.getInstance().getTime()).equals(this.dateFormat.format(new Date(location.getTime())))) {
            this.textViewGpsTime.setText(this.timeFormat.format(new Date(location.getTime())));
        } else {
            this.textViewGpsTime.setText(this.dateTimeFormat.format(new Date(location.getTime())));
        }
        if (location.getLatitude() != 0.0d && location.getLongitude() != 0.0d) {
            if (this.buttonFindAddress.getVisibility() == 8) {
                this.buttonFindAddress.setVisibility(0);
            }
        } else if (this.buttonFindAddress.getVisibility() == 0) {
            this.buttonFindAddress.setVisibility(8);
        }
    }

    private class ButtonFindAddressOnClickListener implements View.OnClickListener {
        private ButtonFindAddressOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (GpsInfoFragment.this.currentGpsData == null || GpsInfoFragment.this.currentGpsData.getLatitude() == 0.0d || GpsInfoFragment.this.currentGpsData.getLongitude() == 0.0d) {
                return;
            }
            GpsInfoFragment gpsInfoFragment = GpsInfoFragment.this;
            gpsInfoFragment.new GeodecodingTask(gpsInfoFragment).execute(new Object[0]);
        }
    }

    private class ButtonGpxRecordingsOnClickListener implements View.OnClickListener {
        private ButtonGpxRecordingsOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            File[] fileArrListFiles = Utils.getGpxDirPath().listFiles(new FilenameFilter() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.ButtonGpxRecordingsOnClickListener.1
                @Override // java.io.FilenameFilter
                public boolean accept(File file, String str) {
                    return str != null && str.endsWith(".gpx");
                }
            });
            if (fileArrListFiles != null && fileArrListFiles.length > 0) {
                final List listAsList = Arrays.asList(fileArrListFiles);
                Collections.reverse(listAsList);
                ArrayList arrayList = new ArrayList();
                Iterator it = listAsList.iterator();
                while (it.hasNext()) {
                    arrayList.add(((File) it.next()).getName());
                }
                GpsInfoFragment.this.dialog = new AlertDialog.Builder(GpsInfoFragment.this.getActivity()).setTitle(R.string.pick_gpx).setItems((CharSequence[]) arrayList.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.ButtonGpxRecordingsOnClickListener.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        GpsInfoFragment.this.activityCallbacks.onShowMapFragment((File) listAsList.get(i), null);
                    }
                }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
                GpsInfoFragment.this.dialog.setOnShowListener(new DialogInterface.OnShowListener() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.ButtonGpxRecordingsOnClickListener.3
                    @Override // android.content.DialogInterface.OnShowListener
                    public void onShow(DialogInterface dialogInterface) {
                        if (GpsInfoFragment.this.dialog == null || GpsInfoFragment.this.dialog.getListView() == null) {
                            return;
                        }
                        GpsInfoFragment.this.dialog.getListView().setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: pl.net.abakus.eremiza.GpsInfoFragment.ButtonGpxRecordingsOnClickListener.3.1
                            @Override // android.widget.AdapterView.OnItemLongClickListener
                            public boolean onItemLongClick(AdapterView<?> adapterView, View view2, int i, long j) {
                                Intent intent = new Intent("android.intent.action.SEND");
                                intent.putExtra("android.intent.extra.STREAM", FileProvider.getUriForFile(GpsInfoFragment.this.getActivity(), "pl.net.abakus.eremiza.provider", (File) listAsList.get(i)));
                                intent.addFlags(1);
                                intent.setType("application/gpx+xml");
                                GpsInfoFragment.this.startActivity(Intent.createChooser(intent, "Udostępnij"));
                                return true;
                            }
                        });
                    }
                });
                GpsInfoFragment.this.dialog.show();
                return;
            }
            Toast.makeText(GpsInfoFragment.this.getActivity(), "Brak zapisanych tras GPX", 1).show();
        }
    }

    private class ButtonLocalizationReportingOnClickListener implements View.OnClickListener {
        private ButtonLocalizationReportingOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            int i;
            int locationReportingState = Operations.getInstance().getLocationReportingState();
            boolean z = GpsInfoFragment.this.prefs.getBoolean(GpsInfoFragment.this.getString(R.string.STANDBY_POSITION_REPORTING_SETTING), false);
            int i2 = R.string.localization_reporting_on;
            if (z && locationReportingState == 0) {
                i = 2;
            } else if (locationReportingState == 1 || locationReportingState == 3) {
                if (z) {
                    i2 = R.string.localization_reporting_standby;
                }
                i = 0;
            } else {
                i2 = R.string.localization_reporting_off;
                i = 1;
            }
            Operations.getInstance().setLocationReporting(i, 0, 0);
            GpsInfoFragment.this.buttonLocalizationReporting.setText(i2);
            if (GpsInfoFragment.this.prefs.getBoolean(GpsInfoFragment.this.getString(R.string.AUTO_SAVE_GPX_SETTING), false)) {
                if (i == 1) {
                    if (GpsInfoFragment.this.locationManager.isProviderEnabled("gps")) {
                        Operations.getInstance().startGpxRecording(false);
                        return;
                    } else {
                        Utils.showDialogGpsDisabled(GpsInfoFragment.this, Constants.GPS_ENABLE_FOR_GPX_REQUEST_CODE);
                        return;
                    }
                }
                Operations.getInstance().stopGpxRecording(false);
            }
        }
    }

    private class GeodecodingTask extends AsyncTask<Object, Void, String> {
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GeodecodingTask(Fragment fragment) {
            this.context = fragment.getActivity();
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Object... objArr) {
            try {
                List<Address> fromLocation = new GeocoderAbakus(Operations.getInstance().getCurrentUser()).getFromLocation(GpsInfoFragment.this.currentGpsData.getLatitude(), GpsInfoFragment.this.currentGpsData.getLongitude(), MaterialCardViewHelper.DEFAULT_FADE_ANIM_DURATION);
                if (fromLocation == null || fromLocation.size() <= 0) {
                    return null;
                }
                String str = "";
                for (int i = 0; i <= fromLocation.get(0).getMaxAddressLineIndex(); i++) {
                    if (i != 0) {
                        str = str + ", ";
                    }
                    str = str + fromLocation.get(0).getAddressLine(i);
                }
                return str;
            } catch (Exception e) {
                Utils.log(e);
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
            if (!Utils.isStringNullOrEmpty(str)) {
                builder.setMessage("Znaleziony adres:\n\n" + str);
                builder.setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null);
                GpsInfoFragment.this.dialog = builder.show();
                return;
            }
            builder.setMessage("Nie znaleziono pasującego adresu");
            builder.setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null);
            GpsInfoFragment.this.dialog = builder.show();
        }
    }
}
