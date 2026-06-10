package pl.net.abakus.eremiza.framework;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;
import pl.net.abakus.eremiza.R;

/* JADX INFO: loaded from: classes2.dex */
public class FontSizeAdapter<T> extends ArrayAdapter<T> {
    private float textSize;

    public FontSizeAdapter(Context context, int i, List<T> list) {
        this(context, i, list, R.dimen.text_size);
    }

    public FontSizeAdapter(Context context, int i, List<T> list, int i2) {
        this(context, i, 0, list, i2);
    }

    public FontSizeAdapter(Context context, int i, int i2, List<T> list) {
        this(context, i, i2, list, R.dimen.text_size);
    }

    public FontSizeAdapter(Context context, int i, int i2, List<T> list, int i3) {
        super(context, i, i2, list);
        this.textSize = context.getResources().getDimension(i3) / context.getResources().getDisplayMetrics().density;
    }

    public FontSizeAdapter(Context context, int i, T[] tArr) {
        this(context, i, tArr, R.dimen.text_size);
    }

    public FontSizeAdapter(Context context, int i, T[] tArr, int i2) {
        this(context, i, 0, tArr, i2);
    }

    public FontSizeAdapter(Context context, int i, int i2, T[] tArr) {
        this(context, i, i2, tArr, R.dimen.text_size);
    }

    public FontSizeAdapter(Context context, int i, int i2, T[] tArr, int i3) {
        super(context, i, i2, tArr);
        this.textSize = context.getResources().getDimension(i3) / context.getResources().getDisplayMetrics().density;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        TextView textView = (TextView) super.getView(i, view, viewGroup);
        textView.setTextSize(this.textSize);
        return textView;
    }

    @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int i, View view, ViewGroup viewGroup) {
        TextView textView = (TextView) super.getDropDownView(i, view, viewGroup);
        textView.setTextSize(this.textSize);
        return textView;
    }
}
