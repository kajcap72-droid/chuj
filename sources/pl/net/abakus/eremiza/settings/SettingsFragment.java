package pl.net.abakus.eremiza.settings;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.widget.Toast;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.model.DisplayModel;
import org.mapsforge.map.rendertheme.XmlRenderThemeMenuCallback;
import org.mapsforge.map.rendertheme.XmlRenderThemeStyleLayer;
import org.mapsforge.map.rendertheme.XmlRenderThemeStyleMenu;
import org.mapsforge.map.rendertheme.rule.RenderThemeHandler;
import pl.net.abakus.eremiza.MapFragment;
import pl.net.abakus.eremiza.NavigationDrawerFragment;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsFragment extends PreferenceFragment implements SharedPreferences.OnSharedPreferenceChangeListener, XmlRenderThemeMenuCallback {
    private static final Intent[] POWERMANAGER_INTENTS = {new Intent().setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")), new Intent().setComponent(new ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity")), new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity")), new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity")), new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")), new Intent().setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")), new Intent().setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")), new Intent().setComponent(new ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity")), new Intent().setComponent(new ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity")), new Intent().setComponent(new ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")), new Intent().setComponent(new ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")), new Intent().setComponent(new ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity")), new Intent().setComponent(new ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")), new Intent().setComponent(new ComponentName("com.htc.pitroad", "com.htc.pitroad.landingpage.activity.LandingPageActivity")), new Intent().setComponent(new ComponentName("com.asus.mobilemanager", "com.asus.mobilemanager.MainActivity")), new Intent().setComponent(new ComponentName("com.transsion.phonemanager", "com.itel.autobootmanager.activity.AutoBootMgrActivity"))};
    private NavigationDrawerFragment.NavigationDrawerCallbacks activityCallbacks;
    private SharedPreferences prefs;
    private PreferenceCategory renderthemeMenu;
    private XmlRenderThemeStyleMenu renderthemeOptions;
    private boolean setupNeeded;

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onCreate(Bundle bundle) throws Throwable {
        super.onCreate(bundle);
        this.prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        addPreferencesFromResource(R.xml.settings);
        try {
            RenderThemeHandler.getRenderTheme(AndroidGraphicFactory.INSTANCE, new DisplayModel(), MapFragment.getMapRenderTheme(getActivity(), this));
        } catch (Exception e) {
            Utils.log(e);
        }
        this.renderthemeMenu = (PreferenceCategory) findPreference(getString(R.string.RENDERTHEME_MENU));
        User currentUser = Operations.getInstance().getCurrentUser();
        if (currentUser != null) {
            PreferenceCategory preferenceCategory = (PreferenceCategory) findPreference(getString(R.string.ALARMS_MENU));
            PreferenceCategory preferenceCategory2 = (PreferenceCategory) findPreference(getString(R.string.LOCATION_MENU));
            PreferenceCategory preferenceCategory3 = (PreferenceCategory) findPreference(getString(R.string.ADVANCED_MENU));
            PreferenceCategory preferenceCategory4 = (PreferenceCategory) findPreference(getString(R.string.NOTIFICATIONS_MENU));
            if (currentUser.getBsisKind() == BsisKind.VEHICLE) {
                getPreferenceScreen().removePreference(preferenceCategory);
                getPreferenceScreen().removePreference(preferenceCategory4);
                preferenceCategory3.removePreference(findPreference(getString(R.string.ALARM_PHONE_AUTO_START_SETTING)));
                preferenceCategory2.removePreference(findPreference(getString(R.string.AUTO_POSITION_REPORTING_SETTING)));
            } else {
                preferenceCategory3.removePreference(findPreference(getString(R.string.CAR_AUTO_NAVIGATE_SETTING)));
                if (currentUser.getCcOrgId() == null) {
                    preferenceCategory.removePreference(findPreference(getString(R.string.CC_ALARM_NOTIFICATION_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_CC_ALARM_NOTIFICATIONS_SETTING)));
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    preferenceCategory.removePreference(findPreference(getString(R.string.ALARM_NOTIFICATION_SETTING)));
                    preferenceCategory.removePreference(findPreference(getString(R.string.ALARM_STATUS_NOTIFICATION_SETTING)));
                    preferenceCategory.removePreference(findPreference(getString(R.string.COMBAT_TEST_NOTIFICATION_SETTING)));
                    preferenceCategory.removePreference(findPreference(getString(R.string.CHAT_MESSAGE_NOTIFICATION_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_ALARM_NOTIFICATIONS_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_PARTICIPATION_NOTIFICATIONS_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_ADMINISTRATION_NOTIFICATIONS_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_CHAT_NOTIFICATIONS_SETTING)));
                    preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_NOTE_NOTIFICATIONS_SETTING)));
                    if (currentUser.getCcOrgId() != null) {
                        preferenceCategory.removePreference(findPreference(getString(R.string.CC_ALARM_NOTIFICATION_SETTING)));
                        preferenceCategory4.removePreference(findPreference(getString(R.string.SHOW_CC_ALARM_NOTIFICATIONS_SETTING)));
                    }
                    Intent intent = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
                    intent.putExtra("android.provider.extra.APP_PACKAGE", getActivity().getPackageName());
                    findPreference(getString(R.string.CONFIGURE_NOTIFICATIONS_SETTING)).setIntent(intent);
                } else {
                    preferenceCategory4.removePreference(findPreference(getString(R.string.CONFIGURE_NOTIFICATIONS_SETTING)));
                }
            }
        }
        findPreference(getString(R.string.MAP_SHOW_SIS_POSITIONS_SETTING)).setEnabled(currentUser != null && (currentUser.hasPermission(Permission.MAP_FIREMAN_POSITION) || currentUser.hasPermission(Permission.MAP_VEHICLE_POSITION)));
        IntEditTextPreference intEditTextPreference = (IntEditTextPreference) findPreference(getString(R.string.LOCALIZE_INTERVAL_SETTING));
        intEditTextPreference.setMinValue(1);
        intEditTextPreference.setDialogMessage("Minimalny odstęp: 1 minut");
        IntEditTextPreference intEditTextPreference2 = (IntEditTextPreference) findPreference(getString(R.string.MAP_SIS_REFRESH_INTERVAL_SETTING));
        intEditTextPreference2.setMinValue(1);
        intEditTextPreference2.setDialogMessage("Minimalny odstęp: 1 minut");
        findPreference(getString(R.string.BATTERY_MENU)).setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: pl.net.abakus.eremiza.settings.SettingsFragment.1
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                SettingsFragment.this.showBatteryMenu();
                return true;
            }
        });
        createRenderthemeMenu();
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NavigationDrawerFragment.NavigationDrawerCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NavigationDrawerCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x001c  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0059 A[LOOP:0: B:19:0x0053->B:21:0x0059, LOOP_END] */
    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void onSharedPreferenceChanged(android.content.SharedPreferences r6, java.lang.String r7) {
        /*
            Method dump skipped, instruction units count: 315
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.settings.SettingsFragment.onSharedPreferenceChanged(android.content.SharedPreferences, java.lang.String):void");
    }

    @Override // org.mapsforge.map.rendertheme.XmlRenderThemeMenuCallback
    public Set<String> getCategories(XmlRenderThemeStyleMenu xmlRenderThemeStyleMenu) {
        this.renderthemeOptions = xmlRenderThemeStyleMenu;
        return MapFragment.getMapCategories(xmlRenderThemeStyleMenu, this.prefs);
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        this.prefs.registerOnSharedPreferenceChangeListener(this);
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onDestroyView() {
        this.prefs.unregisterOnSharedPreferenceChangeListener(this);
        User currentUser = Operations.getInstance().getCurrentUser();
        if (this.setupNeeded && currentUser != null) {
            Operations.getInstance().setUp(Utils.createConfig(this.prefs, getResources(), currentUser.getLogin(), currentUser.getPasswordHash(), currentUser.getCcOrgId(), Long.valueOf(currentUser.getBsisId()), Long.valueOf(currentUser.getBsisOuId()), currentUser.getBsisKind() == BsisKind.VEHICLE, currentUser.hasPermission(Permission.SHOW_DESCRIPTION)), false);
        }
        super.onDestroyView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBatteryMenu() {
        PackageManager packageManager = getActivity().getPackageManager();
        for (Intent intent : POWERMANAGER_INTENTS) {
            try {
                if (packageManager.resolveActivity(intent, 65536) != null) {
                    startActivity(intent);
                    return;
                }
                continue;
            } catch (Exception e) {
                Utils.log(e, "Błąd ustawiania preferencji: ");
            }
        }
        try {
            startActivity(new Intent("android.settings.BATTERY_SAVER_SETTINGS"));
        } catch (Exception unused) {
            Toast.makeText(getActivity(), "Nie znaleziono aplikacji do zarządzania zasilaniem.", 1).show();
        }
    }

    private void createRenderthemeMenu() {
        this.renderthemeMenu.removeAll();
        ListPreference listPreference = new ListPreference(getActivity());
        listPreference.setKey(this.renderthemeOptions.getId());
        listPreference.setTitle("Styl mapy");
        String language = Locale.getDefault().getLanguage();
        Map<String, XmlRenderThemeStyleLayer> layers = this.renderthemeOptions.getLayers();
        Iterator<XmlRenderThemeStyleLayer> it = layers.values().iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            if (it.next().isVisible()) {
                i2++;
            }
        }
        CharSequence[] charSequenceArr = new CharSequence[i2];
        CharSequence[] charSequenceArr2 = new CharSequence[i2];
        for (XmlRenderThemeStyleLayer xmlRenderThemeStyleLayer : layers.values()) {
            if (xmlRenderThemeStyleLayer.isVisible()) {
                charSequenceArr[i] = xmlRenderThemeStyleLayer.getTitle(language);
                charSequenceArr2[i] = xmlRenderThemeStyleLayer.getId();
                i++;
            }
        }
        listPreference.setEntries(charSequenceArr);
        listPreference.setEntryValues(charSequenceArr2);
        listPreference.setEnabled(true);
        listPreference.setPersistent(true);
        listPreference.setDefaultValue(this.renderthemeOptions.getDefaultValue());
        this.renderthemeMenu.addPreference(listPreference);
        String value = listPreference.getValue();
        if (value == null || !this.renderthemeOptions.getLayers().containsKey(value)) {
            XmlRenderThemeStyleMenu xmlRenderThemeStyleMenu = this.renderthemeOptions;
            value = xmlRenderThemeStyleMenu.getLayer(xmlRenderThemeStyleMenu.getDefaultValue()).getId();
        }
        listPreference.setSummary(this.renderthemeOptions.getLayer(value).getTitle(language));
        for (XmlRenderThemeStyleLayer xmlRenderThemeStyleLayer2 : this.renderthemeOptions.getLayer(value).getOverlays()) {
            CheckBoxPreference checkBoxPreference = new CheckBoxPreference(getActivity());
            checkBoxPreference.setKey(xmlRenderThemeStyleLayer2.getId());
            checkBoxPreference.setPersistent(true);
            checkBoxPreference.setTitle(xmlRenderThemeStyleLayer2.getTitle(language));
            if (findPreference(xmlRenderThemeStyleLayer2.getId()) == null) {
                checkBoxPreference.setChecked(xmlRenderThemeStyleLayer2.isEnabled());
            }
            this.renderthemeMenu.addPreference(checkBoxPreference);
        }
    }
}
