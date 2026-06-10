package pl.net.abakus.eremiza.shared;

import android.content.Context;
import android.view.View;
import android.widget.BaseAdapter;

import java.util.List;

/**
 * Base adapter that consolidates null-safe getCount/getItem/getItemId boilerplate.
 *
 * Consolidates duplicated code from:
 * - MapNearestHydrantsActivity.HydrantPositionsAdapter
 * - MapSisPositionActivity.SisPositionsAdapter
 *
 * Both adapters had identical:
 *   getItemId(int i) { return i; }
 *   getCount() { return list == null ? 0 : list.size(); }
 *   getItem(int i) { return list == null ? null : list.get(i); }
 *   onClick(View view) { /* empty * / }
 *
 * @param <T> the type of items in the list
 */
public abstract class BaseItemListAdapter<T> extends BaseAdapter implements View.OnClickListener {

    protected final Context context;
    private final List<T> items;

    public BaseItemListAdapter(Context context, List<T> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getCount() {
        return items == null ? 0 : items.size();
    }

    @Override
    public T getItem(int position) {
        return items == null ? null : items.get(position);
    }

    @Override
    public void onClick(View view) {
        // Default no-op; subclasses override if needed
    }

    protected List<T> getItems() {
        return items;
    }
}
