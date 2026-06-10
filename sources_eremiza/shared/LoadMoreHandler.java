package pl.net.abakus.eremiza.shared;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.List;

import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Operations;

/**
 * Shared "Load More" button handler.
 *
 * Consolidates duplicated ButtonMoreOnClickListener patterns from:
 * - AlarmsFragment.ButtonMoreOnClickListener
 * - NotificationsFragment.ButtonMoreOnClickListener
 * - NotesFragment.ButtonMoreOnClickListener
 * - ChatMessagesFragment.ButtonMoreOnClickListener
 *
 * All four follow the same pattern:
 * 1. Check if current user is null → return
 * 2. Check connectivity
 *    a. If connected: show progress dialog, execute async task
 *    b. If offline: load from local database, append, check if page is full
 * 3. Disable buttonMore if no more items available
 *
 * @param <T> the item type in the list
 */
public class LoadMoreHandler<T> implements View.OnClickListener {

    private final Context context;
    private final Button buttonMore;
    private final int pageSize;
    private final LoadMoreCallback<T> callback;

    public interface LoadMoreCallback<T> {
        /**
         * Get the current list size (used as offset).
         */
        int getCurrentListSize();

        /**
         * Load a page of items from local database.
         * @param pageSize number of items to load
         * @param offset   offset to start from
         * @return the loaded items
         */
        List<T> loadFromDatabase(int pageSize, int offset);

        /**
         * Execute the online async task for loading more items.
         * @param dialog the progress dialog to dismiss on completion
         * @param pageSize page size
         * @param offset current list size (offset)
         */
        void executeOnlineLoad(AlertDialog dialog, int pageSize, int offset);

        /**
         * Append items to the current list and reload UI.
         * @param newItems items loaded from database
         */
        void appendItems(List<T> newItems);

        /**
         * Get the "no more items" message to show.
         */
        String getNoMoreItemsMessage();
    }

    public LoadMoreHandler(Context context, Button buttonMore, int pageSize, LoadMoreCallback<T> callback) {
        this.context = context;
        this.buttonMore = buttonMore;
        this.pageSize = pageSize;
        this.callback = callback;
    }

    @Override
    public void onClick(View view) {
        if (Operations.getInstance().getCurrentUser() == null) {
            return;
        }

        int offset = callback.getCurrentListSize();

        if (Connectivity.isConnected(context)) {
            AlertDialog dialog = DialogUtils.showLoadingDialog(context, "Ładowanie", "Trwa ładowanie...");
            callback.executeOnlineLoad(dialog, pageSize, offset);
        } else {
            List<T> items = callback.loadFromDatabase(pageSize, offset);
            if (items.size() > 0) {
                callback.appendItems(items);
                if (items.size() < pageSize) {
                    buttonMore.setEnabled(false);
                }
            } else {
                Toast.makeText(context, callback.getNoMoreItemsMessage(), 1).show();
                buttonMore.setEnabled(false);
            }
        }
    }
}
