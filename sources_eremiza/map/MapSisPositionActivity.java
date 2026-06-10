package pl.net.abakus.eremiza.map;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.Calendar;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Gps;
import pl.net.abakus.eremiza.model.enums.BsisKind;

/* JADX INFO: loaded from: classes2.dex */
public class MapSisPositionActivity extends AppCompatActivity {
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.dialog_sis_position);
        SisPositionsAdapter sisPositionsAdapter = new SisPositionsAdapter(this, getIntent().getParcelableArrayListExtra(Constants.SIS_POSITION_LIST_INTENT));
        ListView listView = (ListView) findViewById(R.id.items);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: pl.net.abakus.eremiza.map.MapSisPositionActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                Intent intent = new Intent();
                intent.putExtra(Constants.SIS_ID_INTENT, i);
                MapSisPositionActivity.this.setResult(-1, intent);
                MapSisPositionActivity.this.finish();
            }
        });
        listView.setAdapter((ListAdapter) sisPositionsAdapter);
    }

    private class SisPositionsAdapter extends BaseAdapter implements View.OnClickListener {
        private Context context;
        private Drawable personIcon;
        private ArrayList<Gps> sisPositions;
        private Drawable vehicleIcon;

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
        }

        public SisPositionsAdapter(Context context, ArrayList<Gps> arrayList) {
            this.context = context;
            this.sisPositions = arrayList;
            this.personIcon = ContextCompat.getDrawable(context, R.drawable.marker_sis_firefighter);
            this.vehicleIcon = ContextCompat.getDrawable(context, R.drawable.marker_sis_lorry);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            ArrayList<Gps> arrayList = this.sisPositions;
            if (arrayList == null) {
                return 0;
            }
            return arrayList.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            ArrayList<Gps> arrayList = this.sisPositions;
            if (arrayList == null) {
                return null;
            }
            return arrayList.get(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            Gps gps = (Gps) getItem(i);
            if (view == null) {
                view = ((LayoutInflater) this.context.getSystemService("layout_inflater")).inflate(R.layout.sis_position_item, new LinearLayout(MapSisPositionActivity.this));
            }
            ((TextView) view.findViewById(R.id.sis_name)).setText(gps.getBsisName());
            String description = gps.getDescription(Operations.getInstance().getCurrentLocation(), Calendar.getInstance().getTime(), false);
            TextView textView = (TextView) view.findViewById(R.id.sis_description);
            if (!Utils.isStringNullOrEmpty(description)) {
                textView.setVisibility(0);
                textView.setText(description);
            } else {
                textView.setVisibility(8);
            }
            ((ImageView) view.findViewById(R.id.sis_icon)).setImageDrawable(gps.getBsisKind() == BsisKind.PERSON ? this.personIcon : this.vehicleIcon);
            view.findViewById(R.id.view_separator).setVisibility(i == getCount() + (-1) ? 8 : 0);
            return view;
        }
    }
}
