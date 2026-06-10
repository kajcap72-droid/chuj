package pl.net.abakus.eremiza.shared;

import android.os.Handler;

import java.util.List;

import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/**
 * Factory for creating sync message listeners with standardized update logic.
 *
 * Consolidates duplicated listener patterns from:
 * - AlarmsFragment (SyncKind.ALARM, ALARM_STATUS, ALARM_DELIVERY)
 * - NotificationsFragment (SyncKind.ALARM)
 * - NotesFragment (SyncKind.NOTE)
 * - ChatMessagesFragment (SyncKind.CHAT_MESSAGE)
 *
 * All four listeners follow the same algorithm:
 * 1. Check if sync message matches the expected SyncKind(s)
 * 2. Post a Runnable to the handler
 * 3. If the incoming item is non-null:
 *    a. Find its index in the list
 *    b. Remove old entry if found
 *    c. Add updated entry if not deleted
 * 4. If incoming item is null: reload from database
 * 5. Call reloadList() to update UI
 */
public class SyncMessageListenerFactory {

    /**
     * Callback interface for the fragment to handle sync events.
     */
    public interface SyncListCallback<T> {
        /**
         * Extract the domain object from the sync message (e.g., getAlarm(), getNote()).
         */
        T extractItem(SyncMessageEventObject event);

        /**
         * Check if the item should be considered deleted.
         */
        boolean isDeleted(T item);

        /**
         * Get the current list being managed.
         */
        List<T> getList();

        /**
         * Set the list (for full-reload scenarios).
         */
        void setList(List<T> list);

        /**
         * Find the index of item in the current list. Use ListItemIndexFinder.
         */
        int findIndex(T item);

        /**
         * Reload the full list from the database (fallback when item is null).
         */
        void reloadFromDatabase();

        /**
         * Update the UI list at the given scroll position.
         */
        void reloadList(int scrollPosition);

        /**
         * Determine the default scroll position for a full reload.
         */
        int getDefaultScrollPosition();
    }

    /**
     * Create a sync message listener that handles add/update/delete of items.
     *
     * @param handler    the Handler to post UI updates on
     * @param syncKinds  the SyncKind value(s) to filter on
     * @param callback   the fragment-specific callback
     * @param <T>        domain object type
     * @return the listener instance
     */
    public static <T> ISyncMessageReceivedListener create(
            final Handler handler,
            final SyncKind[] syncKinds,
            final SyncListCallback<T> callback) {

        return new ISyncMessageReceivedListener() {
            @Override
            public void onNewSyncMessageReceived(final SyncMessageEventObject event) {
                boolean matches = false;
                for (SyncKind kind : syncKinds) {
                    if (event.getSyncMessage().getSyncKind() == kind) {
                        matches = true;
                        break;
                    }
                }
                if (!matches) return;

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        int scrollPosition = callback.getDefaultScrollPosition();
                        T item = callback.extractItem(event);

                        if (item != null) {
                            int index = callback.findIndex(item);
                            if (index >= 0) {
                                callback.getList().remove(index);
                                if (!callback.isDeleted(item)) {
                                    callback.getList().add(index, item);
                                }
                            } else if (!callback.isDeleted(item)) {
                                callback.getList().add(0, item);
                            }
                            scrollPosition = index;
                        } else {
                            callback.reloadFromDatabase();
                        }

                        callback.reloadList(scrollPosition);
                    }
                });
            }
        };
    }
}
