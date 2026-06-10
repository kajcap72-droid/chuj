package pl.net.abakus.eremiza.shared;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ListFragment;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;

import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.framework.Operations;

/**
 * Base class for list fragments that share common lifecycle patterns.
 *
 * Consolidates duplicated code from:
 * - AlarmsFragment
 * - NotificationsFragment
 * - ChatMessagesFragment
 * - NotesFragment
 *
 * Common patterns extracted:
 * - static 'showing' flag with isShowing()
 * - Handler initialization in onCreate()
 * - Sync message listener registration/unregistration
 * - Dialog dismiss in onDestroyView()
 * - buttonMore reference
 * - loadFromArguments() hook
 */
public abstract class BaseListFragment extends ListFragment {

    private static boolean showing;
    protected Handler handler;
    protected Button buttonMore;
    protected AlertDialog dialog;
    private ISyncMessageReceivedListener syncMessageReceivedListener;

    protected BaseListFragment() {
        showing = false;
        setArguments(new Bundle());
    }

    @Override
    public void onCreate(Bundle bundle) {
        showing = false;
        super.onCreate(bundle);
        this.handler = new Handler();
        syncMessageReceivedListener = createSyncMessageListener();
    }

    @Override
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        loadInitialData();
        reloadList(0);
        Operations.getInstance().addSyncMessageReceivedListener(syncMessageReceivedListener);
    }

    @Override
    public void onStart() {
        super.onStart();
        loadFromArguments(getArguments());
    }

    @Override
    public void onDestroyView() {
        showing = false;
        Operations.getInstance().removeSyncMessageReceivedListener(syncMessageReceivedListener);
        dismissDialog();
        super.onDestroyView();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        clearCallbacks();
    }

    public static boolean isShowing() {
        return showing;
    }

    protected void setShowing(boolean value) {
        showing = value;
    }

    protected void dismissDialog() {
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
    }

    /**
     * Create the sync message listener specific to this fragment's data type.
     */
    protected abstract ISyncMessageReceivedListener createSyncMessageListener();

    /**
     * Load the initial data set from the database.
     * Called during onActivityCreated().
     */
    protected abstract void loadInitialData();

    /**
     * Reload the list UI at the given scroll position.
     */
    protected abstract void reloadList(int scrollPosition);

    /**
     * Load state from fragment arguments (e.g., highlight a specific item).
     */
    protected abstract void loadFromArguments(Bundle bundle);

    /**
     * Clear activity callbacks to avoid leaks.
     */
    protected abstract void clearCallbacks();
}
