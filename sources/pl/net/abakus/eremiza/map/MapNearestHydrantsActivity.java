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
import java.util.Iterator;
import java.util.List;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.HydrantDescription;

/* JADX INFO: loaded from: classes2.dex */
public class MapNearestHydrantsActivity extends AppCompatActivity {
    private List<HydrantDescription> hydrantList;
    private ListView list;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.dialog_hydrant_position);
        ListView listView = (ListView) findViewById(R.id.items);
        this.list = listView;
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: pl.net.abakus.eremiza.map.MapNearestHydrantsActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                Intent intent = new Intent();
                intent.putExtra("latitude", ((HydrantDescription) MapNearestHydrantsActivity.this.hydrantList.get(i)).getLatitude().doubleValue());
                intent.putExtra("longitude", ((HydrantDescription) MapNearestHydrantsActivity.this.hydrantList.get(i)).getLongitude().doubleValue());
                MapNearestHydrantsActivity.this.setResult(-1, intent);
                MapNearestHydrantsActivity.this.finish();
            }
        });
        this.hydrantList = getIntent().getParcelableArrayListExtra(Constants.HYDRANTS_INTENT);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        Iterator<HydrantDescription> it = this.hydrantList.iterator();
        while (it.hasNext()) {
            try {
                it.next().createIcon(this);
            } catch (Exception e) {
                Utils.log(e, "Błąd tworzenia ikony hydrantu: ");
            }
        }
        this.list.setAdapter((ListAdapter) new HydrantPositionsAdapter(this, this.hydrantList));
    }

    private class HydrantPositionsAdapter extends BaseAdapter implements View.OnClickListener {
        private Context context;
        private List<HydrantDescription> hydrantPositionList;

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
        }

        public HydrantPositionsAdapter(Context context, List<HydrantDescription> list) {
            this.context = context;
            this.hydrantPositionList = list;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            List<HydrantDescription> list = this.hydrantPositionList;
            if (list == null) {
                return 0;
            }
            return list.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            List<HydrantDescription> list = this.hydrantPositionList;
            if (list == null) {
                return null;
            }
            return list.get(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            String str;
            Drawable drawable;
            HydrantDescription hydrantDescription = (HydrantDescription) getItem(i);
            if (view == null) {
                view = ((LayoutInflater) this.context.getSystemService("layout_inflater")).inflate(R.layout.hydrant_position_item, new LinearLayout(MapNearestHydrantsActivity.this));
            }
            String str2 = "";
            if (hydrantDescription.getDiameter() != null) {
                str = "Średnica: " + hydrantDescription.getDiameter();
                if (!Utils.isStringNullOrEmpty(hydrantDescription.getPosition())) {
                    str2 = "Pozycja: " + hydrantDescription.getPosition();
                }
            } else {
                str = !Utils.isStringNullOrEmpty(hydrantDescription.getPosition()) ? "Pozycja: " + hydrantDescription.getPosition() : "Hydrant " + hydrantDescription.getKind().toString();
            }
            ((TextView) view.findViewById(R.id.hydrant_name)).setText(str);
            TextView textView = (TextView) view.findViewById(R.id.hydrant_description);
            if (!Utils.isStringNullOrEmpty(str2)) {
                textView.setVisibility(0);
                textView.setText(str2);
            } else {
                textView.setVisibility(8);
            }
            ImageView imageView = (ImageView) view.findViewById(R.id.hydrant_icon);
            try {
                drawable = hydrantDescription.getIcon(MapNearestHydrantsActivity.this);
            } catch (Exception unused) {
                drawable = ContextCompat.getDrawable(this.context, R.drawable.hydrant);
            }
            imageView.setImageDrawable(drawable);
            view.findViewById(R.id.view_separator).setVisibility(i == getCount() + (-1) ? 8 : 0);
            return view;
        }
    }
}
