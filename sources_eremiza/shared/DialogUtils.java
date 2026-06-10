package pl.net.abakus.eremiza.shared;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.ContextThemeWrapper;
import android.widget.EditText;

import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Utils;

/**
 * Shared dialog utilities.
 *
 * Consolidates duplicated dialog patterns from:
 * - LoginActivity.changeApiPath()
 * - RegisterActivity.changeApiPath()
 * - AlarmsFragment/NotificationsFragment location accuracy warning dialogs
 * - Multiple fragments' "Ładowanie" progress dialogs
 * - Multiple fragments' dialog dismiss pattern
 */
public class DialogUtils {

    /**
     * Safely dismiss a dialog if it's showing.
     * Replaces repeated pattern:
     *   AlertDialog alertDialog = this.dialog;
     *   if (alertDialog != null && alertDialog.isShowing()) { this.dialog.dismiss(); }
     */
    public static void dismissSafely(AlertDialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    /**
     * Create and show the "change API path" dialog.
     * Consolidates identical code from LoginActivity and RegisterActivity.
     *
     * @param context the activity context
     * @param prefs   SharedPreferences instance
     * @param apiPathSettingKey the preference key for API path
     * @param defaultApiPath   the default API path value
     * @return the created dialog
     */
    public static AlertDialog showChangeApiPathDialog(
            Context context,
            final SharedPreferences prefs,
            final String apiPathSettingKey,
            String defaultApiPath) {

        ContextThemeWrapper themeWrapper = new ContextThemeWrapper(context, R.style.AppTheme_Dialog);
        final EditText editText = new EditText(themeWrapper);

        AlertDialog dialog = new AlertDialog.Builder(themeWrapper)
                .setTitle(R.string.change_api_path)
                .setView(editText)
                .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        prefs.edit().putString(apiPathSettingKey, editText.getText().toString()).commit();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .create();

        editText.setText(prefs.getString(apiPathSettingKey, defaultApiPath));
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(4);
        }
        dialog.show();
        return dialog;
    }

    /**
     * Create a standard "loading" progress dialog.
     * Consolidates repeated pattern in AlarmsFragment, NotificationsFragment, NotesFragment.
     *
     * @param context the context
     * @param title   dialog title (e.g., "Ładowanie")
     * @param message dialog message
     * @return the progress dialog
     */
    public static ProgressDialog showLoadingDialog(Context context, String title, String message) {
        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setCancelable(false);
        progressDialog.setTitle(title);
        progressDialog.setMessage(message);
        progressDialog.show();
        return progressDialog;
    }

    /**
     * Show a location accuracy warning dialog before navigating.
     * Consolidates duplicated code from AlarmsFragment and NotificationsFragment.
     *
     * @param context           the context
     * @param accuracyText      the accuracy description
     * @param onConfirmAction   action to run when user confirms
     * @return the created dialog
     */
    public static AlertDialog showLocationAccuracyWarning(
            Context context,
            String accuracyText,
            final Runnable onConfirmAction) {

        return new AlertDialog.Builder(context)
                .setTitle(R.string.location_warning)
                .setMessage("Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: " + accuracyText)
                .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        onConfirmAction.run();
                    }
                })
                .show();
    }
}
