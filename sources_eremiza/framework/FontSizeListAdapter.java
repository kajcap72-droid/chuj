package pl.net.abakus.eremiza.framework;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import java.util.List;
import java.util.Map;
import pl.net.abakus.eremiza.R;

/* JADX INFO: loaded from: classes2.dex */
public class FontSizeListAdapter extends SimpleAdapter {
    private float textSize;

    public FontSizeListAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
        this(context, list, i, strArr, iArr, R.dimen.text_size);
    }

    public FontSizeListAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr, int i2) {
        super(context, list, i, strArr, iArr);
        this.textSize = context.getResources().getDimension(i2) / context.getResources().getDisplayMetrics().density;
    }

    @Override // android.widget.SimpleAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View view2 = super.getView(i, view, viewGroup);
        TextView textView = (TextView) view2.findViewById(android.R.id.text1);
        TextView textView2 = (TextView) view2.findViewById(android.R.id.text2);
        textView.setTextSize(this.textSize);
        if (textView2 != null) {
            textView2.setTextSize(this.textSize);
        }
        return view2;
    }
}
